/*
 * Projet : AI Calorie Tracker
 * Fichier : NutritionCalculationsTest.java
 * Description : Tests automatiques des calculs.
 * Responsable : Nour Labriki
 */
package com.example.ai_tracker;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.example.ai_tracker.managers.FoodDatabase;
import com.example.ai_tracker.models.DayTotals;
import com.example.ai_tracker.models.Food;
import com.example.ai_tracker.models.FoodEntry;
import com.example.ai_tracker.models.UserProfile;

import org.junit.Test;

/** Tests automatiques des calculs. */
public class NutritionCalculationsTest {

    @Test
    public void foodList_hasMoreThan30Foods() {
        assertTrue(FoodDatabase.getAll().size() >= 30);
        for (Food food : FoodDatabase.getAll()) {
            assertEquals(food, FoodDatabase.getById(food.getId()));   // identifiants uniques
        }
    }

    @Test
    public void calories_dependOnQuantity() {
        Food chicken = FoodDatabase.getById(1);
        assertNotNull(chicken);
        assertEquals(165, chicken.getCalories(100));
        assertEquals(330, chicken.getCalories(200));
        assertEquals(62, chicken.getProtein(200));
        assertEquals(0, chicken.getCalories(0));
    }

    @Test
    public void dayTotals_addEntries() {
        DayTotals totals = new DayTotals();
        totals.add(new FoodEntry(1, 1, "2026-12-26", 1, 100));    // poulet : 165 kcal
        totals.add(new FoodEntry(2, 19, "2026-12-26", 3, 100));   // pomme : 52 kcal
        assertEquals(217, totals.calories);
        assertEquals(31, totals.protein);
    }

    @Test
    public void goal_isReachedBetween85And105Percent() {
        DayTotals totals = new DayTotals();
        totals.calories = 1900;
        assertTrue(totals.isGoalReached(2000));
        totals.calories = 1600;
        assertFalse(totals.isGoalReached(2000));
        totals.calories = 2200;
        assertFalse(totals.isGoalReached(2000));
    }

    @Test
    public void recommendedCalories_followTheFormula() {
        // (10 x 68 + 6,25 x 165 - 5 x 22 - 161) x 1,55 - 500 = 1732 -> 1730
        assertEquals(1730, UserProfile.calculateCalories(true, 68, 165, 22, 2, 0));
        // Jamais moins de 1200 kcal
        assertEquals(1200, UserProfile.calculateCalories(true, 40, 150, 70, 0, 0));
    }
}
