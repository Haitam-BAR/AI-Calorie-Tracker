// Responsable : Sassi Soundous
namespace CalorieTracker.Api.Models;

// Listes fixes de l'application (tables de référence)

public class FoodCategory
{
    public int Id { get; set; }
    public string Name { get; set; } = "";
}

public class Meal
{
    public int Id { get; set; }
    public string Name { get; set; } = "";
}

public class ActivityLevel
{
    public int Id { get; set; }
    public string Name { get; set; } = "";
    public decimal Factor { get; set; }
}

public class Goal
{
    public int Id { get; set; }
    public string Name { get; set; } = "";
    public int CalorieAdjustment { get; set; }
}
