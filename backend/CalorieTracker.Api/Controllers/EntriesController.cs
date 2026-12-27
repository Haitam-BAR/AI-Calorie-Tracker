// Responsable : Sassi Soundous
using CalorieTracker.Api.Data;
using CalorieTracker.Api.Dtos;
using CalorieTracker.Api.Models;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;

namespace CalorieTracker.Api.Controllers;

/// <summary>Journal alimentaire (écrans Journal, Food details et Scanner).</summary>
[ApiController]
[Route("api/profiles/{profileId}/entries")]
public class EntriesController(AppDbContext db) : ControllerBase
{
    /// <summary>Le journal d'un jour (ou tout le journal, sans date), rangé par repas.</summary>
    [HttpGet]
    [ProducesResponseType(StatusCodes.Status400BadRequest)]
    [ProducesResponseType(StatusCodes.Status404NotFound)]
    public async Task<ActionResult<List<EntryResponse>>> GetEntries(int profileId, [FromQuery] DateOnly? date)
    {
        if (!await ProfileExists(profileId)) return NotFound();

        List<FoodEntry> entries = await EntriesOf(profileId)
            .Where(e => date == null || e.EntryDate == date)
            .OrderBy(e => e.EntryDate).ThenBy(e => e.MealId).ThenBy(e => e.Id)
            .ToListAsync();
        return entries.Select(EntryResponse.From).ToList();
    }

    /// <summary>Une ligne du journal.</summary>
    [HttpGet("{id}")]
    [ProducesResponseType(StatusCodes.Status404NotFound)]
    public async Task<ActionResult<EntryResponse>> GetEntry(int profileId, int id)
    {
        FoodEntry? entry = await EntriesOf(profileId).FirstOrDefaultAsync(e => e.Id == id);
        return entry == null ? NotFound() : EntryResponse.From(entry);
    }

    /// <summary>Ajoute un aliment au journal.</summary>
    [HttpPost]
    [ProducesResponseType(StatusCodes.Status201Created)]
    [ProducesResponseType(StatusCodes.Status400BadRequest)]
    [ProducesResponseType(StatusCodes.Status404NotFound)]
    public async Task<ActionResult<EntryResponse>> AddEntry(int profileId, AddEntryRequest request)
    {
        if (!await ProfileExists(profileId)) return NotFound();
        if (!await db.Foods.AnyAsync(f => f.Id == request.FoodId))
        {
            return Problem($"L'aliment {request.FoodId} n'existe pas.", statusCode: 400);
        }

        FoodEntry entry = new()
        {
            ProfileId = profileId,
            FoodId = request.FoodId,
            EntryDate = request.Date,
            MealId = request.MealId,
            Grams = request.Grams
        };
        db.FoodEntries.Add(entry);
        await db.SaveChangesAsync();

        FoodEntry created = await EntriesOf(profileId).FirstAsync(e => e.Id == entry.Id);
        return CreatedAtAction(nameof(GetEntry), new { profileId, id = entry.Id }, EntryResponse.From(created));
    }

    /// <summary>Remplace tout le journal (synchronisation avec l'application).</summary>
    [HttpPut]
    [ProducesResponseType(StatusCodes.Status204NoContent)]
    [ProducesResponseType(StatusCodes.Status400BadRequest)]
    [ProducesResponseType(StatusCodes.Status404NotFound)]
    public async Task<IActionResult> ReplaceEntries(int profileId, List<AddEntryRequest> requests)
    {
        if (!await ProfileExists(profileId)) return NotFound();

        List<int> knownFoods = await db.Foods.Select(f => f.Id).ToListAsync();
        if (requests.Any(r => !knownFoods.Contains(r.FoodId)))
        {
            return Problem("Un des aliments n'existe pas.", statusCode: 400);
        }

        // Transaction : si l'ajout échoue, l'ancien journal n'est pas perdu
        await using var transaction = await db.Database.BeginTransactionAsync();
        await db.FoodEntries.Where(e => e.ProfileId == profileId).ExecuteDeleteAsync();
        db.FoodEntries.AddRange(requests.Select(r => new FoodEntry
        {
            ProfileId = profileId,
            FoodId = r.FoodId,
            EntryDate = r.Date,
            MealId = r.MealId,
            Grams = r.Grams
        }));
        await db.SaveChangesAsync();
        await transaction.CommitAsync();
        return NoContent();
    }

    /// <summary>Modifie le repas et la quantité.</summary>
    [HttpPut("{id}")]
    [ProducesResponseType(StatusCodes.Status400BadRequest)]
    [ProducesResponseType(StatusCodes.Status404NotFound)]
    public async Task<ActionResult<EntryResponse>> UpdateEntry(int profileId, int id, UpdateEntryRequest request)
    {
        FoodEntry? entry = await db.FoodEntries.FirstOrDefaultAsync(e => e.Id == id && e.ProfileId == profileId);
        if (entry == null) return NotFound();

        entry.MealId = request.MealId;
        entry.Grams = request.Grams;
        await db.SaveChangesAsync();

        FoodEntry updated = await EntriesOf(profileId).FirstAsync(e => e.Id == id);
        return EntryResponse.From(updated);
    }

    /// <summary>Supprime une ligne du journal.</summary>
    [HttpDelete("{id}")]
    [ProducesResponseType(StatusCodes.Status204NoContent)]
    [ProducesResponseType(StatusCodes.Status404NotFound)]
    public async Task<IActionResult> DeleteEntry(int profileId, int id)
    {
        int deleted = await db.FoodEntries.Where(e => e.Id == id && e.ProfileId == profileId).ExecuteDeleteAsync();
        return deleted == 0 ? NotFound() : NoContent();
    }

    /// <summary>Vide tout le journal du profil (menu Reset).</summary>
    [HttpDelete]
    [ProducesResponseType(StatusCodes.Status204NoContent)]
    [ProducesResponseType(StatusCodes.Status404NotFound)]
    public async Task<IActionResult> DeleteAllEntries(int profileId)
    {
        if (!await ProfileExists(profileId)) return NotFound();
        await db.FoodEntries.Where(e => e.ProfileId == profileId).ExecuteDeleteAsync();
        return NoContent();
    }

    private Task<bool> ProfileExists(int profileId) => db.UserProfiles.AnyAsync(p => p.Id == profileId);

    /// <summary>Lignes du profil avec l'aliment et le repas (jointures SQL).</summary>
    private IQueryable<FoodEntry> EntriesOf(int profileId)
    {
        return db.FoodEntries.AsNoTracking().Include(e => e.Food).Include(e => e.Meal)
            .Where(e => e.ProfileId == profileId);
    }
}
