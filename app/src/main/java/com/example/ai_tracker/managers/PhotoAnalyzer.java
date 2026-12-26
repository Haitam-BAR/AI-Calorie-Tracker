/*
 * Projet : AI Calorie Tracker
 * Fichier : PhotoAnalyzer.java
 * Description : Analyse des couleurs d'une photo (simulation).
 * Responsable : Sassi Soundous
 */
package com.example.ai_tracker.managers;

import android.graphics.Bitmap;
import android.graphics.Color;

import com.example.ai_tracker.models.Food;

/**
 * SIMULATION : ce n'est pas une vraie intelligence artificielle.
 * On calcule la couleur moyenne de la photo et on propose un aliment de cette couleur.
 * Pour utiliser une vraie IA plus tard, il suffira de changer la méthode findFood().
 */
public class PhotoAnalyzer {

    private static final int SIZE = 40;

    public static Food findFood(Bitmap photo) {
        // 1. On réduit la photo à 40 x 40 pixels pour aller vite
        Bitmap small = Bitmap.createScaledBitmap(photo, SIZE, SIZE, true);
        long red = 0, green = 0, blue = 0;
        int count = 0;
        float[] hsv = new float[3];   // teinte (0 à 360), saturation (0 à 1), luminosité (0 à 1)

        // 2. On additionne les pixels colorés (on ignore l'assiette blanche et les ombres)
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                int pixel = small.getPixel(x, y);
                Color.colorToHSV(pixel, hsv);
                if (hsv[1] > 0.25f && hsv[2] > 0.2f) {
                    red += Color.red(pixel);
                    green += Color.green(pixel);
                    blue += Color.blue(pixel);
                    count++;
                }
            }
        }

        // 3. Presque aucun pixel coloré : aliment blanc
        if (count < SIZE * SIZE / 10) {
            return FoodDatabase.getById(9);   // riz blanc
        }

        // 4. Couleur moyenne -> teinte -> aliment
        Color.RGBToHSV((int) (red / count), (int) (green / count), (int) (blue / count), hsv);
        return FoodDatabase.getById(foodIdForHue(hsv[0]));
    }

    /** La teinte est un angle sur le cercle des couleurs. */
    static int foodIdForHue(float hue) {
        if (hue < 18 || hue >= 330) return 19;   // rouge : pomme
        if (hue < 40) return 20;                 // orange : orange
        if (hue < 68) return 18;                 // jaune : banane
        if (hue < 170) return 26;                // vert : salade
        return 22;                               // bleu ou violet : myrtilles
    }
}
