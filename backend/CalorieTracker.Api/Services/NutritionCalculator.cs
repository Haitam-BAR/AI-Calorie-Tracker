// Responsable : Sassi Soundous
using CalorieTracker.Api.Dtos;
using CalorieTracker.Api.Models;

namespace CalorieTracker.Api.Services;

/// <summary>Tous les calculs. Ils donnent les mêmes résultats que l'application Android.</summary>
public static class NutritionCalculator
{
    /// <summary>Règle de trois : valeur pour 100 g x quantité / 100.</summary>
    public static int ForGrams(decimal valuePer100Grams, int grams)
    {
        return Round((double)valuePer100Grams * grams / 100);
    }

    /// <summary>Objectif par jour : formule de Mifflin-St Jeor x activité + ajustement de l'objectif.</summary>
    public static int CalorieGoal(UserProfile profile)
    {
        double baseCalories = 10 * profile.WeightKg + 6.25 * profile.HeightCm - 5 * profile.Age
                              + (profile.IsFemale ? -161 : 5);
        double calories = baseCalories * (double)profile.ActivityLevel.Factor + profile.Goal.CalorieAdjustment;
        return Math.Max(1200, Round(calories / 10) * 10);   // arrondi à la dizaine, minimum 1200 kcal
    }

    // 30 % protéines, 45 % glucides, 25 % lipides (4, 4 et 9 kcal par gramme)
    public static int ProteinGoal(int calorieGoal) => Round(calorieGoal * 0.30 / 4);
    public static int CarbsGoal(int calorieGoal) => Round(calorieGoal * 0.45 / 4);
    public static int FatGoal(int calorieGoal) => Round(calorieGoal * 0.25 / 9);

    /// <summary>Additionne les aliments d'une journée.</summary>
    public static NutritionTotals Total(IEnumerable<FoodEntry> entries)
    {
        int calories = 0, protein = 0, carbs = 0, fat = 0;
        foreach (FoodEntry entry in entries)
        {
            calories += ForGrams(entry.Food.Calories, entry.Grams);
            protein += ForGrams(entry.Food.Protein, entry.Grams);
            carbs += ForGrams(entry.Food.Carbs, entry.Grams);
            fat += ForGrams(entry.Food.Fat, entry.Grams);
        }
        return new NutritionTotals(calories, protein, carbs, fat);
    }

    /// <summary>Objectif atteint entre 85 % et 105 % des calories prévues.</summary>
    public static bool IsGoalReached(int calories, int goal)
    {
        return calories >= goal * 0.85 && calories <= goal * 1.05;
    }

    /// <summary>Même arrondi que Math.round en Java (0,5 est arrondi au-dessus).</summary>
    private static int Round(double value) => (int)Math.Floor(value + 0.5);
}
