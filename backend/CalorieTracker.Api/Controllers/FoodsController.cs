// Responsable : Sassi Soundous
using CalorieTracker.Api.Data;
using CalorieTracker.Api.Dtos;
using CalorieTracker.Api.Models;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;

namespace CalorieTracker.Api.Controllers;

/// <summary>Liste des aliments (écran Add Food).</summary>
[ApiController]
[Route("api/foods")]
public class FoodsController(AppDbContext db) : ControllerBase
{
    /// <summary>Tous les aliments, avec filtres facultatifs : texte et catégorie.</summary>
    [HttpGet]
    public async Task<ActionResult<List<FoodResponse>>> GetFoods(string? search, string? category)
    {
        IQueryable<Food> query = db.Foods.Include(f => f.Category);
        if (!string.IsNullOrWhiteSpace(search))
        {
            string text = search.Trim();
            query = query.Where(f => f.Name.Contains(text));
        }
        if (!string.IsNullOrWhiteSpace(category))
        {
            query = query.Where(f => f.Category.Name == category);
        }

        List<Food> foods = await query.OrderBy(f => f.Id).ToListAsync();
        return foods.Select(FoodResponse.From).ToList();
    }

    /// <summary>Un aliment.</summary>
    [HttpGet("{id}")]
    [ProducesResponseType(StatusCodes.Status404NotFound)]
    public async Task<ActionResult<FoodResponse>> GetFood(int id)
    {
        Food? food = await db.Foods.Include(f => f.Category).FirstOrDefaultAsync(f => f.Id == id);
        return food == null ? NotFound() : FoodResponse.From(food);
    }
}
