// Responsable : Sassi Soundous
namespace CalorieTracker.Api.Models;

/// <summary>Le profil d'un utilisateur. L'objectif de calories n'est pas stocké : il est calculé.</summary>
public class UserProfile
{
    public int Id { get; set; }
    public string Name { get; set; } = "";
    public int Age { get; set; }
    public bool IsFemale { get; set; }
    public int HeightCm { get; set; }
    public int WeightKg { get; set; }
    public int ActivityLevelId { get; set; }
    public int GoalId { get; set; }
    public bool ReminderOn { get; set; }
    public TimeOnly ReminderTime { get; set; }

    public ActivityLevel ActivityLevel { get; set; } = null!;
    public Goal Goal { get; set; } = null!;
}
