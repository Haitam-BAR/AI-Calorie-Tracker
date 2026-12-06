/*
 * Projet : AI Calorie Tracker
 * Fichier : NutritionCalculationsTest.java
 * Description : Tests unitaires JUnit des calculs nutritionnels et de la base d'aliments.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.example.ai_tracker.managers.FoodDatabase;
import com.example.ai_tracker.models.ActivityLevel;
import com.example.ai_tracker.models.Food;
import com.example.ai_tracker.models.FoodCategory;
import com.example.ai_tracker.models.Gender;
import com.example.ai_tracker.models.GoalType;
import com.example.ai_tracker.models.Meal;
import com.example.ai_tracker.models.MealType;
import com.example.ai_tracker.models.EntrySource;
import com.example.ai_tracker.models.FoodEntry;
import com.example.ai_tracker.models.NutritionGoal;
import com.example.ai_tracker.models.NutritionTotals;
import com.example.ai_tracker.utils.FormatUtils;
import com.example.ai_tracker.utils.NutritionCalculator;

import org.junit.Test;

import java.util.HashSet;
import java.util.List;

public class NutritionCalculationsTest {

    private static final double EPS = 0.01;

    @Test
    public void database_hasAtLeast30UniqueFoods() {
        List<Food> all = FoodDatabase.getAll();
        assertTrue(all.size() >= 30);
        HashSet<Integer> ids = new HashSet<>();
        for (Food f : all) {
            assertTrue("duplicate id " + f.getId(), ids.add(f.getId()));
            assertTrue(f.getServingGrams() > 0);
            // Cohérence énergétique : 4/4/9 kcal par gramme, tolérance ±25 % (fibres, alcools de sucre, arrondis)
            double macroKcal = f.getProteinPer100g() * 4 + f.getCarbsPer100g() * 4 + f.getFatPer100g() * 9;
            assertTrue(f.getName() + " energy mismatch",
                    Math.abs(macroKcal - f.getCaloriesPer100g()) <= Math.max(12, f.getCaloriesPer100g() * 0.25));
        }
    }

    @Test
    public void food_scalesLinearlyWithQuantity() {
        Food chicken = FoodDatabase.getById(1);
        assertNotNull(chicken);
        assertEquals(165.0, chicken.caloriesFor(100), EPS);
        assertEquals(247.5, chicken.caloriesFor(150), EPS);
        assertEquals(46.5, chicken.proteinFor(150), EPS);
        assertEquals(5.4, chicken.fatFor(150), EPS);
        assertEquals(0.0, chicken.carbsFor(150), EPS);
    }

    @Test
    public void meal_sumsItsEntries() {
        Meal meal = new Meal(MealType.BREAKFAST);
        meal.addEntry(new FoodEntry(1, FoodDatabase.getById(11), "2026-12-06", MealType.BREAKFAST, 50, EntrySource.MANUAL, 0));
        meal.addEntry(new FoodEntry(2, FoodDatabase.getById(18), "2026-12-06", MealType.BREAKFAST, 118, EntrySource.MANUAL, 0));
        NutritionTotals t = meal.getTotals();
        assertEquals(389 * 0.5 + 89 * 1.18, t.getCalories(), EPS);
        assertEquals(17 * 0.5 + 1.1 * 1.18, t.getProtein(), EPS);
        assertEquals("Oatmeal (rolled oats), Banana", meal.getFoodNamesPreview(2));
    }

    @Test
    public void mifflinStJeor_matchesReference() {
        // Femme, 68 kg, 165 cm, 22 ans : 10*68 + 6.25*165 - 5*22 - 161 = 1440.25
        assertEquals(1440.25, NutritionCalculator.bmr(Gender.FEMALE, 68, 165, 22), EPS);
        // Homme, 80 kg, 180 cm, 30 ans : 800 + 1125 - 150 + 5 = 1780
        assertEquals(1780.0, NutritionCalculator.bmr(Gender.MALE, 80, 180, 30), EPS);
        // TDEE modérément actif : 1440.25 * 1.55 = 2232.39 ; perte de poids -500 → 1730 (arrondi)
        assertEquals(1730, NutritionCalculator.recommendedCalories(Gender.FEMALE, 68, 165, 22,
                ActivityLevel.MODERATE, GoalType.WEIGHT_LOSS));
    }

    @Test
    public void recommendedCalories_neverBelowMinimum() {
        int cal = NutritionCalculator.recommendedCalories(Gender.FEMALE, 40, 150, 70,
                ActivityLevel.SEDENTARY, GoalType.WEIGHT_LOSS);
        assertEquals(NutritionCalculator.MIN_CALORIES, cal);
    }

    @Test
    public void macros_addUpToCalorieTarget() {
        NutritionGoal g = NutritionCalculator.macrosFor(1730, 68, GoalType.WEIGHT_LOSS);
        int energy = g.getProteinGrams() * 4 + g.getCarbsGrams() * 4 + g.getFatGrams() * 9;
        assertTrue(Math.abs(energy - 1730) <= 10);
        assertEquals(136, g.getProteinGrams());   // 68 kg * 2.0 g/kg
        assertEquals(52, g.getFatGrams());        // 27 % de 1730 / 9
    }

    @Test
    public void goalAchievement_usesTolerance() {
        assertTrue(NutritionCalculator.isGoalAchieved(1700, 1730));
        assertTrue(NutritionCalculator.isGoalAchieved(1500, 1730));   // 86.7 %
        assertFalse(NutritionCalculator.isGoalAchieved(1400, 1730));  // 80.9 %
        assertFalse(NutritionCalculator.isGoalAchieved(1900, 1730));  // 109.8 %
        assertTrue(NutritionCalculator.isOverGoal(1900, 1730));
        assertFalse(NutritionCalculator.isGoalAchieved(0, 1730));
    }

    @Test
    public void macroSplit_sumsTo100() {
        int[] split = NutritionCalculator.macroEnergySplit(new NutritionTotals(0, 100, 200, 50));
        assertEquals(100, split[0] + split[1] + split[2]);
        // 400 / 1650 kcal ≈ 24 %
        assertEquals(24, split[0]);
        int[] empty = NutritionCalculator.macroEnergySplit(new NutritionTotals());
        assertEquals(0, empty[0] + empty[1] + empty[2]);
    }

    @Test
    public void bmi_isComputedCorrectly() {
        assertEquals(24.98, NutritionCalculator.bmi(68, 165), EPS);
    }

    @Test
    public void weightProgress_isMeasuredFromStartWeight() {
        // Perte : 71 → 62 kg, actuellement 68 kg → 3 / 9 = 33 %
        assertEquals(1f / 3f, NutritionCalculator.weightProgress(71, 68, 62), 0.001);
        // Prise : 60 → 66 kg, actuellement 63 kg → 50 %
        assertEquals(0.5f, NutritionCalculator.weightProgress(60, 63, 66), 0.001);
        // Pas encore commencé, ou dépassé : borné entre 0 et 1
        assertEquals(0f, NutritionCalculator.weightProgress(68, 69, 62), 0.001);
        assertEquals(1f, NutritionCalculator.weightProgress(71, 61, 62), 0.001);
    }

    @Test
    public void search_filtersByNameAndCategory() {
        assertEquals(2, FoodDatabase.search("rice", null).size());
        for (Food f : FoodDatabase.search("", FoodCategory.FRUITS)) {
            assertEquals(FoodCategory.FRUITS, f.getCategory());
        }
        assertTrue(FoodDatabase.search("zzz", null).isEmpty());
    }

    @Test
    public void formatting_isConsistent() {
        assertEquals("1,246", FormatUtils.kcal(1245.6));
        assertEquals("46 g", FormatUtils.grams(46.0));
        assertEquals("4.3", FormatUtils.number(4.25));
        assertEquals(1.5, FormatUtils.parse("1,5", 0), EPS);
        assertEquals(-1, FormatUtils.parse("abc", -1), EPS);
    }
}
