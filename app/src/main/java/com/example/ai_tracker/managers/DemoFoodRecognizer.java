/*
 * Projet : AI Calorie Tracker
 * Fichier : DemoFoodRecognizer.java
 * Description : Simulation déterministe de reconnaissance d'aliments basée sur les couleurs de la photo.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.managers;

import android.graphics.Bitmap;
import android.graphics.Color;

import com.example.ai_tracker.models.Food;
import com.example.ai_tracker.models.ScanResult;

/**
 * IMPORTANT : ce n'est PAS une vraie intelligence artificielle.
 *
 * Aucun modèle de reconnaissance n'est embarqué. Cette classe produit un résultat
 * de démonstration cohérent et reproductible :
 *  1. elle calcule la couleur moyenne des pixels colorés de la photo (en ignorant
 *     l'assiette et le fond neutres) : teinte, saturation, luminosité ;
 *  2. elle choisit une famille d'aliments ayant cette couleur dominante
 *     (vert → salade/brocoli, jaune → banane/pâtes, etc.) ;
 *  3. elle choisit un aliment de cette famille grâce à une empreinte des pixels,
 *     si bien que la même photo donne toujours le même résultat ;
 *  4. la portion estimée est la portion de référence de l'aliment, et les
 *     nutriments sont calculés depuis la base de données (jamais aléatoires).
 */
public class DemoFoodRecognizer implements FoodRecognizer {

    // Familles d'aliments (ids de FoodDatabase) par couleur dominante
    static final int[] GREEN = {26, 25, 23, 38, 29};      // salade, brocoli, avocat...
    static final int[] YELLOW = {18, 12, 2, 17, 11};      // banane, pâtes, œufs...
    static final int[] ORANGE = {3, 20, 16, 35, 28, 44};  // saumon, orange, patate douce...
    static final int[] RED = {19, 21, 34, 27, 5};         // pomme, fraises, pizza...
    static final int[] BLUE_PURPLE = {22, 30, 47};        // myrtilles, yaourt, smoothie
    static final int[] WHITE = {9, 30, 33, 31, 37};       // riz, yaourt, fromage blanc...
    static final int[] DARK = {5, 41, 45, 7};             // steak, chocolat, café...
    static final int[] BROWN = {1, 11, 13, 36, 10, 39};   // poulet, avoine, pain...

    /** Durée simulée du calcul (ms). */
    private static final long SIMULATED_DELAY_MS = 1600;

    @Override
    public ScanResult recognize(Bitmap image) {
        // Réduction de l'image : analyse rapide et indépendante de la résolution
        Bitmap small = Bitmap.createScaledBitmap(image, 48, 48, true);
        // On distingue les pixels "colorés" (l'aliment) des pixels neutres
        // (assiette blanche, table grise, ombres) qui fausseraient la moyenne.
        long r = 0, g = 0, b = 0;
        long cr = 0, cg = 0, cb = 0;
        int colorful = 0;
        long fingerprint = 17;
        int count = small.getWidth() * small.getHeight();
        float[] px = new float[3];
        for (int y = 0; y < small.getHeight(); y++) {
            for (int x = 0; x < small.getWidth(); x++) {
                int c = small.getPixel(x, y);
                r += Color.red(c);
                g += Color.green(c);
                b += Color.blue(c);
                Color.colorToHSV(c, px);
                if (px[1] >= 0.22f && px[2] >= 0.18f) {
                    cr += Color.red(c);
                    cg += Color.green(c);
                    cb += Color.blue(c);
                    colorful++;
                }
                fingerprint = fingerprint * 31 + (c & 0xF0F0F0);
            }
        }
        if (small != image) small.recycle();

        float[] hsv = new float[3];
        if (colorful >= count * 0.15f) {
            // Assez de pixels colorés : la couleur dominante est celle de l'aliment
            Color.RGBToHSV((int) (cr / colorful), (int) (cg / colorful), (int) (cb / colorful), hsv);
        } else {
            // Photo très neutre (riz, yaourt, café...) : moyenne globale
            Color.RGBToHSV((int) (r / count), (int) (g / count), (int) (b / count), hsv);
        }
        int[] family = familyFor(hsv[0], hsv[1], hsv[2]);

        int index = (int) Math.floorMod(fingerprint, (long) family.length);
        Food food = FoodDatabase.getById(family[index]);
        if (food == null) food = FoodDatabase.getAll().get(0);

        // Indice de "confiance" de démonstration : couleur nette (saturée) = plus élevé
        int confidence = 62 + Math.round(Math.min(1f, hsv[1] * 1.4f) * 30)
                - (int) Math.floorMod(fingerprint >> 8, 5L);
        confidence = Math.max(55, Math.min(94, confidence));

        // Simulation du temps de calcul d'un modèle
        try {
            Thread.sleep(SIMULATED_DELAY_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return new ScanResult(food, food.getServingGrams(), confidence, true);
    }

    /** Famille d'aliments selon la teinte (0-360), la saturation et la luminosité (0-1). */
    static int[] familyFor(float hue, float saturation, float value) {
        if (value < 0.22f) return DARK;
        if (saturation < 0.16f) return value > 0.62f ? WHITE : DARK;
        if (saturation < 0.38f && value < 0.65f && hue < 50) return BROWN;
        if (hue < 18 || hue >= 330) return RED;
        if (hue < 40) return ORANGE;
        if (hue < 68) return YELLOW;
        if (hue < 170) return GREEN;
        return BLUE_PURPLE;
    }

    @Override
    public boolean isSimulation() {
        return true;
    }
}
