// Responsable : Sassi Soundous
using CalorieTracker.Api.Data;
using CalorieTracker.Api.Dtos;
using CalorieTracker.Api.Models;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;

namespace CalorieTracker.Api.Controllers;

/// <summary>Profil et objectif calorique (écran Profile).</summary>
[ApiController]
[Route("api/profiles")]
public class ProfilesController(AppDbContext db) : ControllerBase
{
    /// <summary>Un profil, avec son IMC et son objectif calculés.</summary>
    [HttpGet("{id}")]
    [ProducesResponseType(StatusCodes.Status404NotFound)]
    public async Task<ActionResult<ProfileResponse>> GetProfile(int id)
    {
        UserProfile? profile = await FindProfile(id);
        return profile == null ? NotFound() : ProfileResponse.From(profile);
    }

    /// <summary>Crée un profil. La réponse contient son id, à garder dans l'application.</summary>
    [HttpPost]
    [ProducesResponseType(StatusCodes.Status201Created)]
    [ProducesResponseType(StatusCodes.Status400BadRequest)]
    public async Task<ActionResult<ProfileResponse>> CreateProfile(ProfileRequest request)
    {
        UserProfile profile = new();
        CopyRequest(request, profile);
        db.UserProfiles.Add(profile);
        await db.SaveChangesAsync();

        UserProfile? created = await FindProfile(profile.Id);
        return CreatedAtAction(nameof(GetProfile), new { id = profile.Id }, ProfileResponse.From(created!));
    }

    /// <summary>Modifie un profil. L'objectif est recalculé.</summary>
    [HttpPut("{id}")]
    [ProducesResponseType(StatusCodes.Status400BadRequest)]
    [ProducesResponseType(StatusCodes.Status404NotFound)]
    public async Task<ActionResult<ProfileResponse>> UpdateProfile(int id, ProfileRequest request)
    {
        UserProfile? profile = await db.UserProfiles.FindAsync(id);
        if (profile == null) return NotFound();

        CopyRequest(request, profile);
        await db.SaveChangesAsync();

        UserProfile? updated = await FindProfile(id);
        return ProfileResponse.From(updated!);
    }

    /// <summary>Lit le profil avec son activité et son objectif, nécessaires au calcul.</summary>
    private Task<UserProfile?> FindProfile(int id)
    {
        return db.UserProfiles.Include(p => p.ActivityLevel).Include(p => p.Goal)
            .FirstOrDefaultAsync(p => p.Id == id);
    }

    private static void CopyRequest(ProfileRequest request, UserProfile profile)
    {
        profile.Name = request.Name.Trim();
        profile.Age = request.Age;
        profile.IsFemale = request.IsFemale;
        profile.HeightCm = request.HeightCm;
        profile.WeightKg = request.WeightKg;
        profile.ActivityLevelId = request.ActivityLevelId;
        profile.GoalId = request.GoalId;
        profile.ReminderOn = request.ReminderOn;
        profile.ReminderTime = new TimeOnly(request.ReminderHour, request.ReminderMinute);
    }
}
