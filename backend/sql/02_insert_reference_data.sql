-- Responsable : Sassi Soundous
/*
  AI Calorie Tracker - Étape 2 : listes de référence.
  Ce sont les vraies listes de l'application Android (47 aliments de FoodDatabase.java).
  Aucun profil ni repas fictif n'est ajouté. Peut être relancé sans danger.
*/
USE AICalorieTracker;
GO

IF NOT EXISTS (SELECT 1 FROM dbo.FoodCategories)
INSERT INTO dbo.FoodCategories (Id, Name) VALUES
    (1, N'Protein'),
    (2, N'Grains'),
    (3, N'Fruits'),
    (4, N'Vegetables'),
    (5, N'Dairy'),
    (6, N'Meals'),
    (7, N'Snacks'),
    (8, N'Drinks');

IF NOT EXISTS (SELECT 1 FROM dbo.Meals)
INSERT INTO dbo.Meals (Id, Name) VALUES
    (0, N'Breakfast'), (1, N'Lunch'), (2, N'Dinner'), (3, N'Snacks');

IF NOT EXISTS (SELECT 1 FROM dbo.ActivityLevels)
INSERT INTO dbo.ActivityLevels (Id, Name, Factor) VALUES
    (0, N'Not active', 1.2), (1, N'Lightly active', 1.375), (2, N'Active', 1.55), (3, N'Very active', 1.725);

IF NOT EXISTS (SELECT 1 FROM dbo.Goals)
INSERT INTO dbo.Goals (Id, Name, CalorieAdjustment) VALUES
    (0, N'Lose weight', -500), (1, N'Maintain weight', 0), (2, N'Gain weight', 300);

IF NOT EXISTS (SELECT 1 FROM dbo.Foods)
INSERT INTO dbo.Foods (Id, Name, Emoji, CategoryId, Calories, Protein, Carbs, Fat, ServingGrams) VALUES
    (1, N'Chicken breast (grilled)', N'🍗', 1, 165, 31, 0, 3.6, 120),
    (2, N'Eggs (boiled)', N'🥚', 1, 155, 13, 1.1, 11, 50),
    (3, N'Salmon (baked)', N'🐟', 1, 208, 20, 0, 13, 140),
    (4, N'Tuna (canned in water)', N'🥫', 1, 116, 26, 0, 1, 120),
    (5, N'Beef steak (lean)', N'🥩', 1, 217, 26, 0, 12, 150),
    (6, N'Turkey breast', N'🦃', 1, 135, 30, 0, 1, 100),
    (7, N'Lentils (cooked)', N'🫘', 1, 116, 9, 20, 0.4, 198),
    (8, N'Shrimp (cooked)', N'🍤', 1, 99, 24, 0.2, 0.3, 100),
    (9, N'White rice (cooked)', N'🍚', 2, 130, 2.7, 28, 0.3, 158),
    (10, N'Brown rice (cooked)', N'🍙', 2, 123, 2.7, 26, 1, 195),
    (11, N'Oatmeal (rolled oats)', N'🥣', 2, 389, 17, 66, 7, 40),
    (12, N'Pasta (cooked)', N'🍝', 2, 158, 5.8, 31, 0.9, 140),
    (13, N'Whole wheat bread', N'🍞', 2, 247, 13, 41, 3.4, 32),
    (14, N'Quinoa (cooked)', N'🌾', 2, 120, 4.4, 21, 1.9, 185),
    (15, N'Potato (boiled)', N'🥔', 2, 87, 1.9, 20, 0.1, 170),
    (16, N'Sweet potato (baked)', N'🍠', 2, 90, 2, 21, 0.2, 150),
    (17, N'Couscous (cooked)', N'🥘', 2, 112, 3.8, 23, 0.2, 157),
    (18, N'Banana', N'🍌', 3, 89, 1.1, 23, 0.3, 118),
    (19, N'Apple', N'🍎', 3, 52, 0.3, 14, 0.2, 182),
    (20, N'Orange', N'🍊', 3, 47, 0.9, 12, 0.1, 131),
    (21, N'Strawberries', N'🍓', 3, 32, 0.7, 7.7, 0.3, 152),
    (22, N'Blueberries', N'🫐', 3, 57, 0.7, 14, 0.3, 148),
    (23, N'Avocado', N'🥑', 3, 160, 2, 8.5, 14.7, 100),
    (24, N'Dates', N'🌴', 3, 282, 2.5, 75, 0.4, 24),
    (25, N'Broccoli (steamed)', N'🥦', 4, 35, 2.4, 7.2, 0.4, 156),
    (26, N'Mixed salad', N'🥗', 4, 20, 1.5, 3.5, 0.2, 150),
    (27, N'Tomato', N'🍅', 4, 18, 0.9, 3.9, 0.2, 123),
    (28, N'Carrot', N'🥕', 4, 41, 0.9, 10, 0.2, 61),
    (29, N'Spinach', N'🥬', 4, 23, 2.9, 3.6, 0.4, 30),
    (30, N'Greek yogurt (2%)', N'🍶', 5, 73, 10, 3.9, 1.9, 170),
    (31, N'Milk (semi-skimmed)', N'🥛', 5, 46, 3.4, 4.8, 1.6, 250),
    (32, N'Cheddar cheese', N'🧀', 5, 403, 25, 1.3, 33, 28),
    (33, N'Cottage cheese', N'🥄', 5, 98, 11, 3.4, 4.3, 113),
    (34, N'Pizza margherita', N'🍕', 6, 266, 11, 33, 10, 107),
    (35, N'Chicken tagine', N'🍲', 6, 120, 11, 6, 6, 300),
    (36, N'Beef burger', N'🍔', 6, 254, 13, 30, 9, 220),
    (37, N'Sushi (salmon maki)', N'🍣', 6, 150, 6, 28, 1.5, 180),
    (38, N'Caesar salad', N'🥙', 6, 127, 8, 6, 8, 250),
    (39, N'Almonds', N'🌰', 7, 579, 21, 22, 50, 28),
    (40, N'Peanut butter', N'🥜', 7, 588, 25, 20, 50, 16),
    (41, N'Dark chocolate (70%)', N'🍫', 7, 598, 7.8, 46, 43, 20),
    (42, N'Protein bar', N'🍬', 7, 350, 30, 35, 10, 60),
    (43, N'Hummus', N'🧆', 7, 166, 7.9, 14, 9.6, 30),
    (44, N'Orange juice', N'🧃', 8, 45, 0.7, 10, 0.2, 250),
    (45, N'Café latte', N'☕', 8, 45, 2.9, 4.6, 1.6, 240),
    (46, N'Mint tea (sweetened)', N'🍵', 8, 30, 0, 7.5, 0, 200),
    (47, N'Fruit smoothie', N'🥤', 8, 60, 1, 14, 0.3, 300);
GO
