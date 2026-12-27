// Responsable : Sassi Soundous
using CalorieTracker.Api.Data;
using CalorieTracker.Api.Dtos;
using CalorieTracker.Api.Models;
using CalorieTracker.Api.Services;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;

namespace CalorieTracker.Api.Controllers;

/// <summary>Résumé du jour (écran Home) et statistiques (écran Statistics).</summary>
[ApiController]
[Route("api/profiles/{profileId}")]
public class StatisticsController(AppDbContext db) : ControllerBase
{
    /// <summary>Total mangé, objectif et calories restantes. Sans date : aujourd'hui.</summary>
    [HttpGet("summary")]
    [ProducesResponseType(StatusCodes.Status404NotFound)]
    public async Task<ActionResult<DaySummaryResponse>> GetSummary(int profileId, [FromQuery] DateOnly? date)
    {
        UserProfile? profile = await FindProfile(profileId);
        if (profile == null) return NotFound();

        DateOnly day = date ?? DateOnly.FromDateTime(DateTime.Now);
        NutritionTotals eaten = NutritionCalculator.Total(await GetEntries(profileId, day, day));
        NutritionTotals goal = ProfileResponse.GoalOf(profile);
        return new DaySummaryResponse(day, eaten, goal, goal.Calories - eaten.Calories);
    }

    /// <summary>Les 7 jours qui finissent à endDate. Sans date : aujourd'hui.</summary>
    [HttpGet("statistics")]
    [ProducesResponseType(StatusCodes.Status400BadRequest)]
    [ProducesResponseType(StatusCodes.Status404NotFound)]
    public async Task<ActionResult<StatisticsResponse>> GetStatistics(int profileId, [FromQuery] DateOnly? endDate)
    {
        UserProfile? profile = await FindProfile(profileId);
        if (profile == null) return NotFound();

        DateOnly end = endDate ?? DateOnly.FromDateTime(DateTime.Now);
        if (end < DateOnly.MinValue.AddDays(6)) return Problem("endDate est trop ancienne.", statusCode: 400);
        DateOnly start = end.AddDays(-6);
        List<FoodEntry> entries = await GetEntries(profileId, start, end);
        int goal = NutritionCalculator.CalorieGoal(profile);

        List<DayStatistic> days = [];
        for (int i = 0; i < 7; i++)
        {
            DateOnly day = start.AddDays(i);
            int calories = NutritionCalculator.Total(entries.Where(e => e.EntryDate == day)).Calories;
            days.Add(new DayStatistic(day, calories, NutritionCalculator.IsGoalReached(calories, goal)));
        }

        // La moyenne ne compte que les jours remplis
        int daysLogged = days.Count(d => d.Calories > 0);
        int average = daysLogged == 0 ? 0 : days.Sum(d => d.Calories) / daysLogged;
        return new StatisticsResponse(goal, average, days.Count(d => d.GoalReached), days);
    }

    private Task<UserProfile?> FindProfile(int id)
    {
        return db.UserProfiles.Include(p => p.ActivityLevel).Include(p => p.Goal)
            .FirstOrDefaultAsync(p => p.Id == id);
    }

    private Task<List<FoodEntry>> GetEntries(int profileId, DateOnly start, DateOnly end)
    {
        return db.FoodEntries.AsNoTracking().Include(e => e.Food)
            .Where(e => e.ProfileId == profileId && e.EntryDate >= start && e.EntryDate <= end)
            .ToListAsync();
    }
}
