// Responsable : Sassi Soundous
using System.ComponentModel.DataAnnotations;

namespace CalorieTracker.Api.Dtos;

// Données envoyées par l'application.
// "required" : le champ est obligatoire dans le JSON. [Range] : valeurs acceptées.

/// <summary>Formulaire du profil.</summary>
public class ProfileRequest
{
    [Required, StringLength(100)]
    public required string Name { get; set; }

    [Range(13, 100)]
    public required int Age { get; set; }

    public required bool IsFemale { get; set; }

    [Range(100, 250)]
    public required int HeightCm { get; set; }

    [Range(30, 300)]
    public required int WeightKg { get; set; }

    /// <summary>0 = pas actif, 1 = légèrement actif, 2 = actif, 3 = très actif</summary>
    [Range(0, 3)]
    public required int ActivityLevelId { get; set; }

    /// <summary>0 = perdre, 1 = garder, 2 = prendre du poids</summary>
    [Range(0, 2)]
    public required int GoalId { get; set; }

    public required bool ReminderOn { get; set; }

    [Range(0, 23)]
    public required int ReminderHour { get; set; }

    [Range(0, 59)]
    public required int ReminderMinute { get; set; }
}

/// <summary>Ajout d'un aliment au journal.</summary>
public class AddEntryRequest
{
    public required int FoodId { get; set; }

    /// <summary>Format AAAA-MM-JJ</summary>
    public required DateOnly Date { get; set; }

    /// <summary>0 = petit-déjeuner, 1 = déjeuner, 2 = dîner, 3 = snacks</summary>
    [Range(0, 3)]
    public required int MealId { get; set; }

    [Range(1, 2000)]
    public required int Grams { get; set; }
}

/// <summary>Modification d'une ligne du journal (repas et quantité, comme dans l'application).</summary>
public class UpdateEntryRequest
{
    [Range(0, 3)]
    public required int MealId { get; set; }

    [Range(1, 2000)]
    public required int Grams { get; set; }
}
