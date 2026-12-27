-- Responsable : Sassi Soundous
/*
  AI Calorie Tracker - Étape 3 : requêtes pour consulter la base dans SSMS.
  Sélectionner une requête puis appuyer sur F5. Aucune requête ne modifie les données.
*/
USE AICalorieTracker;
GO

-- 1. Nombre de lignes de chaque table
SELECT t.name AS TableName, SUM(p.rows) AS NumberOfRows
FROM sys.tables t
JOIN sys.partitions p ON p.object_id = t.object_id AND p.index_id IN (0, 1)
GROUP BY t.name
ORDER BY t.name;

-- 2. Relations (clés étrangères)
SELECT fk.name AS ForeignKey,
       OBJECT_NAME(fk.parent_object_id) AS FromTable,
       OBJECT_NAME(fk.referenced_object_id) AS ToTable,
       fk.delete_referential_action_desc AS OnDelete
FROM sys.foreign_keys fk
ORDER BY FromTable, ToTable;

-- 3. Aliments avec leur catégorie
SELECT f.Id, f.Name, c.Name AS Category, f.Calories, f.Protein, f.Carbs, f.Fat, f.ServingGrams
FROM dbo.Foods f
JOIN dbo.FoodCategories c ON c.Id = f.CategoryId
ORDER BY f.Id;

-- 4. Profils
SELECT p.Id, p.Name, p.Age, p.IsFemale, p.HeightCm, p.WeightKg,
       a.Name AS Activity, g.Name AS Goal, p.ReminderOn, p.ReminderTime
FROM dbo.UserProfiles p
JOIN dbo.ActivityLevels a ON a.Id = p.ActivityLevelId
JOIN dbo.Goals g ON g.Id = p.GoalId;

-- 5. Journal complet (calories = valeur pour 100 g x grammes / 100)
SELECT e.Id, p.Name AS Profile, e.EntryDate, m.Name AS Meal, f.Name AS Food, e.Grams,
       ROUND(f.Calories * e.Grams / 100, 0) AS Calories
FROM dbo.FoodEntries e
JOIN dbo.UserProfiles p ON p.Id = e.ProfileId
JOIN dbo.Foods f ON f.Id = e.FoodId
JOIN dbo.Meals m ON m.Id = e.MealId
ORDER BY e.EntryDate DESC, e.MealId, e.Id;

-- 6. Total des calories par profil et par jour
SELECT p.Name AS Profile, e.EntryDate, SUM(ROUND(f.Calories * e.Grams / 100, 0)) AS TotalCalories
FROM dbo.FoodEntries e
JOIN dbo.UserProfiles p ON p.Id = e.ProfileId
JOIN dbo.Foods f ON f.Id = e.FoodId
GROUP BY p.Id, p.Name, e.EntryDate
ORDER BY e.EntryDate DESC;
GO
