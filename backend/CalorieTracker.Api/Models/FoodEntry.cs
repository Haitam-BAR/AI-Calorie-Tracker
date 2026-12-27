// Responsable : Sassi Soundous
namespace CalorieTracker.Api.Models;

/// <summary>Une ligne du journal : un aliment mangé un jour, à un repas, dans une quantité.</summary>
public class FoodEntry
{
    public int Id { get; set; }
    public int ProfileId { get; set; }
    public int FoodId { get; set; }
    public int MealId { get; set; }
    public DateOnly EntryDate { get; set; }
    public int Grams { get; set; }

    public Food Food { get; set; } = null!;
    public Meal Meal { get; set; } = null!;
}
