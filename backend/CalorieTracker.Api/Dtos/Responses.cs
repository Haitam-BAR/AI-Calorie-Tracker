// Responsable : Sassi Soundous
using CalorieTracker.Api.Models;
using CalorieTracker.Api.Services;

namespace CalorieTracker.Api.Dtos;

// Données renvoyées à l'application (converties automatiquement en JSON)

public record NutritionTotals(int Calories, int Protein, int Carbs, int Fat);

public record FoodResponse(int Id, string Name, string Emoji, string Category,
    decimal Calories, decimal Protein, decimal Carbs, decimal Fat, int ServingGrams)
{
    public static FoodResponse From(Food food) => new(food.Id, food.Name, food.Emoji, food.Category.Name,
        food.Calories, food.Protein, food.Carbs, food.Fat, food.ServingGrams);
}

public record ProfileResponse(int Id, string Name, int Age, bool IsFemale, int HeightCm, int WeightKg,
    int ActivityLevelId, int GoalId, bool ReminderOn, int ReminderHour, int ReminderMinute,
    double Bmi, NutritionTotals DailyGoal)
{
    public static ProfileResponse From(UserProfile profile)
    {
        double meters = profile.HeightCm / 100.0;
        double bmi = Math.Round(profile.WeightKg / (meters * meters), 1);
        return new ProfileResponse(profile.Id, profile.Name, profile.Age, profile.IsFemale,
            profile.HeightCm, profile.WeightKg, profile.ActivityLevelId, profile.GoalId,
            profile.ReminderOn, profile.ReminderTime.Hour, profile.ReminderTime.Minute,
            bmi, GoalOf(profile));
    }

    /// <summary>Objectif du jour : calories et grammes de chaque nutriment.</summary>
    public static NutritionTotals GoalOf(UserProfile profile)
    {
        int calories = NutritionCalculator.CalorieGoal(profile);
        return new NutritionTotals(calories, NutritionCalculator.ProteinGoal(calories),
            NutritionCalculator.CarbsGoal(calories), NutritionCalculator.FatGoal(calories));
    }
}

public record EntryResponse(int Id, int FoodId, string FoodName, string Emoji, DateOnly Date,
    int MealId, string Meal, int Grams, NutritionTotals Nutrition)
{
    public static EntryResponse From(FoodEntry entry) => new(entry.Id, entry.FoodId, entry.Food.Name,
        entry.Food.Emoji, entry.EntryDate, entry.MealId, entry.Meal.Name, entry.Grams,
        NutritionCalculator.Total([entry]));
}

/// <summary>Écran d'accueil : mangé, objectif et calories restantes (négatif si dépassé).</summary>
public record DaySummaryResponse(DateOnly Date, NutritionTotals Eaten, NutritionTotals Goal, int CaloriesLeft);

public record DayStatistic(DateOnly Date, int Calories, bool GoalReached);

public record StatisticsResponse(int CalorieGoal, int AverageCalories, int GoalsReached, List<DayStatistic> Days);
