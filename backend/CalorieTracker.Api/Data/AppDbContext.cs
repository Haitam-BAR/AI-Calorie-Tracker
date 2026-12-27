// Responsable : Sassi Soundous
using CalorieTracker.Api.Models;
using Microsoft.EntityFrameworkCore;

namespace CalorieTracker.Api.Data;

/// <summary>Lien entre les classes C# et les tables SQL Server (créées par les scripts du dossier sql).</summary>
public class AppDbContext(DbContextOptions<AppDbContext> options) : DbContext(options)
{
    public DbSet<Food> Foods => Set<Food>();
    public DbSet<FoodCategory> FoodCategories => Set<FoodCategory>();
    public DbSet<Meal> Meals => Set<Meal>();
    public DbSet<ActivityLevel> ActivityLevels => Set<ActivityLevel>();
    public DbSet<Goal> Goals => Set<Goal>();
    public DbSet<UserProfile> UserProfiles => Set<UserProfile>();
    public DbSet<FoodEntry> FoodEntries => Set<FoodEntry>();

    protected override void OnModelCreating(ModelBuilder model)
    {
        // Même précision que dans la base
        model.Entity<ActivityLevel>().Property(a => a.Factor).HasPrecision(4, 3);
        model.Entity<Food>(food =>
        {
            food.Property(f => f.Calories).HasPrecision(6, 2);
            food.Property(f => f.Protein).HasPrecision(6, 2);
            food.Property(f => f.Carbs).HasPrecision(6, 2);
            food.Property(f => f.Fat).HasPrecision(6, 2);
        });
    }
}
