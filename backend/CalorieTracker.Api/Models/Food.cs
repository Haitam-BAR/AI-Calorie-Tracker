// Responsable : Sassi Soundous
namespace CalorieTracker.Api.Models;

/// <summary>Un aliment. Les valeurs nutritionnelles sont pour 100 g.</summary>
public class Food
{
    public int Id { get; set; }
    public string Name { get; set; } = "";
    public string Emoji { get; set; } = "";
    public int CategoryId { get; set; }
    public decimal Calories { get; set; }
    public decimal Protein { get; set; }
    public decimal Carbs { get; set; }
    public decimal Fat { get; set; }
    public int ServingGrams { get; set; }

    public FoodCategory Category { get; set; } = null!;
}
