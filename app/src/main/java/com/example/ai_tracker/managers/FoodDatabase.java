/*
 * Projet : AI Calorie Tracker
 * Fichier : FoodDatabase.java
 * Description : Liste des 47 aliments.
 * Responsable : Haitam Barchichou
 */
package com.example.ai_tracker.managers;

import com.example.ai_tracker.models.Food;

import java.util.ArrayList;

/** La liste des aliments de l'application, écrite directement en Java. */
public class FoodDatabase {

    private static final ArrayList<Food> FOODS = new ArrayList<>();

    // Ce bloc est exécuté une seule fois, au premier usage de la classe.
    // Ordre : id, nom, emoji, catégorie, kcal, protéines, glucides, lipides (pour 100 g), portion (g)
    static {
        FOODS.add(new Food(1, "Chicken breast (grilled)", "🍗", "Protein", 165, 31, 0, 3.6, 120));
        FOODS.add(new Food(2, "Eggs (boiled)", "🥚", "Protein", 155, 13, 1.1, 11, 50));
        FOODS.add(new Food(3, "Salmon (baked)", "🐟", "Protein", 208, 20, 0, 13, 140));
        FOODS.add(new Food(4, "Tuna (canned in water)", "🥫", "Protein", 116, 26, 0, 1, 120));
        FOODS.add(new Food(5, "Beef steak (lean)", "🥩", "Protein", 217, 26, 0, 12, 150));
        FOODS.add(new Food(6, "Turkey breast", "🦃", "Protein", 135, 30, 0, 1, 100));
        FOODS.add(new Food(7, "Lentils (cooked)", "🫘", "Protein", 116, 9, 20, 0.4, 198));
        FOODS.add(new Food(8, "Shrimp (cooked)", "🍤", "Protein", 99, 24, 0.2, 0.3, 100));
        FOODS.add(new Food(9, "White rice (cooked)", "🍚", "Grains", 130, 2.7, 28, 0.3, 158));
        FOODS.add(new Food(10, "Brown rice (cooked)", "🍙", "Grains", 123, 2.7, 26, 1, 195));
        FOODS.add(new Food(11, "Oatmeal (rolled oats)", "🥣", "Grains", 389, 17, 66, 7, 40));
        FOODS.add(new Food(12, "Pasta (cooked)", "🍝", "Grains", 158, 5.8, 31, 0.9, 140));
        FOODS.add(new Food(13, "Whole wheat bread", "🍞", "Grains", 247, 13, 41, 3.4, 32));
        FOODS.add(new Food(14, "Quinoa (cooked)", "🌾", "Grains", 120, 4.4, 21, 1.9, 185));
        FOODS.add(new Food(15, "Potato (boiled)", "🥔", "Grains", 87, 1.9, 20, 0.1, 170));
        FOODS.add(new Food(16, "Sweet potato (baked)", "🍠", "Grains", 90, 2, 21, 0.2, 150));
        FOODS.add(new Food(17, "Couscous (cooked)", "🥘", "Grains", 112, 3.8, 23, 0.2, 157));
        FOODS.add(new Food(18, "Banana", "🍌", "Fruits", 89, 1.1, 23, 0.3, 118));
        FOODS.add(new Food(19, "Apple", "🍎", "Fruits", 52, 0.3, 14, 0.2, 182));
        FOODS.add(new Food(20, "Orange", "🍊", "Fruits", 47, 0.9, 12, 0.1, 131));
        FOODS.add(new Food(21, "Strawberries", "🍓", "Fruits", 32, 0.7, 7.7, 0.3, 152));
        FOODS.add(new Food(22, "Blueberries", "🫐", "Fruits", 57, 0.7, 14, 0.3, 148));
        FOODS.add(new Food(23, "Avocado", "🥑", "Fruits", 160, 2, 8.5, 14.7, 100));
        FOODS.add(new Food(24, "Dates", "🌴", "Fruits", 282, 2.5, 75, 0.4, 24));
        FOODS.add(new Food(25, "Broccoli (steamed)", "🥦", "Vegetables", 35, 2.4, 7.2, 0.4, 156));
        FOODS.add(new Food(26, "Mixed salad", "🥗", "Vegetables", 20, 1.5, 3.5, 0.2, 150));
        FOODS.add(new Food(27, "Tomato", "🍅", "Vegetables", 18, 0.9, 3.9, 0.2, 123));
        FOODS.add(new Food(28, "Carrot", "🥕", "Vegetables", 41, 0.9, 10, 0.2, 61));
        FOODS.add(new Food(29, "Spinach", "🥬", "Vegetables", 23, 2.9, 3.6, 0.4, 30));
        FOODS.add(new Food(30, "Greek yogurt (2%)", "🍶", "Dairy", 73, 10, 3.9, 1.9, 170));
        FOODS.add(new Food(31, "Milk (semi-skimmed)", "🥛", "Dairy", 46, 3.4, 4.8, 1.6, 250));
        FOODS.add(new Food(32, "Cheddar cheese", "🧀", "Dairy", 403, 25, 1.3, 33, 28));
        FOODS.add(new Food(33, "Cottage cheese", "🥄", "Dairy", 98, 11, 3.4, 4.3, 113));
        FOODS.add(new Food(34, "Pizza margherita", "🍕", "Meals", 266, 11, 33, 10, 107));
        FOODS.add(new Food(35, "Chicken tagine", "🍲", "Meals", 120, 11, 6, 6, 300));
        FOODS.add(new Food(36, "Beef burger", "🍔", "Meals", 254, 13, 30, 9, 220));
        FOODS.add(new Food(37, "Sushi (salmon maki)", "🍣", "Meals", 150, 6, 28, 1.5, 180));
        FOODS.add(new Food(38, "Caesar salad", "🥙", "Meals", 127, 8, 6, 8, 250));
        FOODS.add(new Food(39, "Almonds", "🌰", "Snacks", 579, 21, 22, 50, 28));
        FOODS.add(new Food(40, "Peanut butter", "🥜", "Snacks", 588, 25, 20, 50, 16));
        FOODS.add(new Food(41, "Dark chocolate (70%)", "🍫", "Snacks", 598, 7.8, 46, 43, 20));
        FOODS.add(new Food(42, "Protein bar", "🍬", "Snacks", 350, 30, 35, 10, 60));
        FOODS.add(new Food(43, "Hummus", "🧆", "Snacks", 166, 7.9, 14, 9.6, 30));
        FOODS.add(new Food(44, "Orange juice", "🧃", "Drinks", 45, 0.7, 10, 0.2, 250));
        FOODS.add(new Food(45, "Café latte", "☕", "Drinks", 45, 2.9, 4.6, 1.6, 240));
        FOODS.add(new Food(46, "Mint tea (sweetened)", "🍵", "Drinks", 30, 0, 7.5, 0, 200));
        FOODS.add(new Food(47, "Fruit smoothie", "🥤", "Drinks", 60, 1, 14, 0.3, 300));
    }

    public static ArrayList<Food> getAll() {
        return FOODS;
    }

    /** Cherche un aliment avec son identifiant. */
    public static Food getById(int id) {
        for (Food food : FOODS) {
            if (food.getId() == id) {
                return food;
            }
        }
        return null;
    }
}
