/*
 * Projet : AI Calorie Tracker
 * Fichier : FoodDatabase.java
 * Description : Base de données fictive de 47 aliments (valeurs nutritionnelles pour 100 g).
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.managers;

import com.example.ai_tracker.models.Food;
import com.example.ai_tracker.models.FoodCategory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Base d'aliments initialisée en Java.
 * Valeurs moyennes pour 100 g (tables nutritionnelles usuelles type USDA / CIQUAL),
 * arrondies. Chaque aliment possède une portion de référence.
 */
public final class FoodDatabase {

    private static final ArrayList<Food> FOODS = new ArrayList<>();

    static {
        // id, nom, emoji, catégorie, kcal, protéines, glucides, lipides (pour 100 g), portion, grammes
        // ---- Protéines ----
        add(1, "Chicken breast (grilled)", "🍗", FoodCategory.PROTEIN, 165, 31, 0, 3.6, "1 fillet", 120);
        add(2, "Eggs (boiled)", "🥚", FoodCategory.PROTEIN, 155, 13, 1.1, 11, "1 large egg", 50);
        add(3, "Salmon (baked)", "🐟", FoodCategory.PROTEIN, 208, 20, 0, 13, "1 fillet", 140);
        add(4, "Tuna (canned in water)", "🥫", FoodCategory.PROTEIN, 116, 26, 0, 1, "1 can", 120);
        add(5, "Beef steak (lean)", "🥩", FoodCategory.PROTEIN, 217, 26, 0, 12, "1 steak", 150);
        add(6, "Turkey breast", "🦃", FoodCategory.PROTEIN, 135, 30, 0, 1, "1 portion", 100);
        add(7, "Lentils (cooked)", "🫘", FoodCategory.PROTEIN, 116, 9, 20, 0.4, "1 cup", 198);
        add(8, "Shrimp (cooked)", "🍤", FoodCategory.PROTEIN, 99, 24, 0.2, 0.3, "1 portion", 100);
        // ---- Féculents & céréales ----
        add(9, "White rice (cooked)", "🍚", FoodCategory.GRAINS, 130, 2.7, 28, 0.3, "1 cup", 158);
        add(10, "Brown rice (cooked)", "🍙", FoodCategory.GRAINS, 123, 2.7, 26, 1, "1 cup", 195);
        add(11, "Oatmeal (rolled oats)", "🥣", FoodCategory.GRAINS, 389, 17, 66, 7, "1/2 cup", 40);
        add(12, "Pasta (cooked)", "🍝", FoodCategory.GRAINS, 158, 5.8, 31, 0.9, "1 cup", 140);
        add(13, "Whole wheat bread", "🍞", FoodCategory.GRAINS, 247, 13, 41, 3.4, "1 slice", 32);
        add(14, "Quinoa (cooked)", "🌾", FoodCategory.GRAINS, 120, 4.4, 21, 1.9, "1 cup", 185);
        add(15, "Potato (boiled)", "🥔", FoodCategory.GRAINS, 87, 1.9, 20, 0.1, "1 medium", 170);
        add(16, "Sweet potato (baked)", "🍠", FoodCategory.GRAINS, 90, 2, 21, 0.2, "1 medium", 150);
        add(17, "Couscous (cooked)", "🥘", FoodCategory.GRAINS, 112, 3.8, 23, 0.2, "1 cup", 157);
        // ---- Fruits ----
        add(18, "Banana", "🍌", FoodCategory.FRUITS, 89, 1.1, 23, 0.3, "1 medium", 118);
        add(19, "Apple", "🍎", FoodCategory.FRUITS, 52, 0.3, 14, 0.2, "1 medium", 182);
        add(20, "Orange", "🍊", FoodCategory.FRUITS, 47, 0.9, 12, 0.1, "1 medium", 131);
        add(21, "Strawberries", "🍓", FoodCategory.FRUITS, 32, 0.7, 7.7, 0.3, "1 cup", 152);
        add(22, "Blueberries", "🫐", FoodCategory.FRUITS, 57, 0.7, 14, 0.3, "1 cup", 148);
        add(23, "Avocado", "🥑", FoodCategory.FRUITS, 160, 2, 8.5, 14.7, "1/2 avocado", 100);
        add(24, "Dates", "🌴", FoodCategory.FRUITS, 282, 2.5, 75, 0.4, "3 dates", 24);
        // ---- Légumes ----
        add(25, "Broccoli (steamed)", "🥦", FoodCategory.VEGETABLES, 35, 2.4, 7.2, 0.4, "1 cup", 156);
        add(26, "Mixed salad", "🥗", FoodCategory.VEGETABLES, 20, 1.5, 3.5, 0.2, "1 bowl", 150);
        add(27, "Tomato", "🍅", FoodCategory.VEGETABLES, 18, 0.9, 3.9, 0.2, "1 medium", 123);
        add(28, "Carrot", "🥕", FoodCategory.VEGETABLES, 41, 0.9, 10, 0.2, "1 medium", 61);
        add(29, "Spinach", "🥬", FoodCategory.VEGETABLES, 23, 2.9, 3.6, 0.4, "1 cup", 30);
        // ---- Produits laitiers ----
        add(30, "Greek yogurt (2%)", "🍶", FoodCategory.DAIRY, 73, 10, 3.9, 1.9, "1 cup", 170);
        add(31, "Milk (semi-skimmed)", "🥛", FoodCategory.DAIRY, 46, 3.4, 4.8, 1.6, "1 glass", 250);
        add(32, "Cheddar cheese", "🧀", FoodCategory.DAIRY, 403, 25, 1.3, 33, "1 slice", 28);
        add(33, "Cottage cheese", "🥄", FoodCategory.DAIRY, 98, 11, 3.4, 4.3, "1/2 cup", 113);
        // ---- Plats ----
        add(34, "Pizza margherita", "🍕", FoodCategory.MEALS, 266, 11, 33, 10, "1 slice", 107);
        add(35, "Chicken tagine", "🍲", FoodCategory.MEALS, 120, 11, 6, 6, "1 plate", 300);
        add(36, "Beef burger", "🍔", FoodCategory.MEALS, 254, 13, 30, 9, "1 burger", 220);
        add(37, "Sushi (salmon maki)", "🍣", FoodCategory.MEALS, 150, 6, 28, 1.5, "6 pieces", 180);
        add(38, "Caesar salad", "🥙", FoodCategory.MEALS, 127, 8, 6, 8, "1 bowl", 250);
        // ---- Snacks ----
        add(39, "Almonds", "🌰", FoodCategory.SNACKS, 579, 21, 22, 50, "1 handful", 28);
        add(40, "Peanut butter", "🥜", FoodCategory.SNACKS, 588, 25, 20, 50, "1 tbsp", 16);
        add(41, "Dark chocolate (70%)", "🍫", FoodCategory.SNACKS, 598, 7.8, 46, 43, "2 squares", 20);
        add(42, "Protein bar", "🍬", FoodCategory.SNACKS, 350, 30, 35, 10, "1 bar", 60);
        add(43, "Hummus", "🧆", FoodCategory.SNACKS, 166, 7.9, 14, 9.6, "2 tbsp", 30);
        // ---- Boissons ----
        add(44, "Orange juice", "🧃", FoodCategory.DRINKS, 45, 0.7, 10, 0.2, "1 glass", 250);
        add(45, "Café latte", "☕", FoodCategory.DRINKS, 45, 2.9, 4.6, 1.6, "1 cup", 240);
        add(46, "Mint tea (sweetened)", "🍵", FoodCategory.DRINKS, 30, 0, 7.5, 0, "1 glass", 200);
        add(47, "Fruit smoothie", "🥤", FoodCategory.DRINKS, 60, 1, 14, 0.3, "1 bottle", 300);
    }

    private FoodDatabase() { }

    private static void add(int id, String name, String emoji, FoodCategory category,
                            double kcal, double protein, double carbs, double fat,
                            String serving, double servingGrams) {
        FOODS.add(new Food(id, name, emoji, category, kcal, protein, carbs, fat, serving, servingGrams));
    }

    /** Vue non modifiable de tous les aliments. */
    public static List<Food> getAll() {
        return Collections.unmodifiableList(FOODS);
    }

    public static Food getById(int id) {
        for (Food food : FOODS) {
            if (food.getId() == id) return food;
        }
        return null;
    }

    public static int size() {
        return FOODS.size();
    }

    /**
     * Recherche par nom (insensible à la casse) et filtre par catégorie.
     *
     * @param query    texte saisi (peut être vide)
     * @param category catégorie sélectionnée, ou null pour "All"
     */
    public static ArrayList<Food> search(String query, FoodCategory category) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        ArrayList<Food> result = new ArrayList<>();
        for (Food food : FOODS) {
            boolean matchCategory = category == null || food.getCategory() == category;
            boolean matchQuery = q.isEmpty()
                    || food.getName().toLowerCase(Locale.ROOT).contains(q)
                    || food.getCategory().name().toLowerCase(Locale.ROOT).contains(q);
            if (matchCategory && matchQuery) result.add(food);
        }
        return result;
    }
}
