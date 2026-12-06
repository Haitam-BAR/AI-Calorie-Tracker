/*
 * Projet : AI Calorie Tracker
 * Fichier : FoodRecognizer.java
 * Description : Interface de reconnaissance d'aliments, prévue pour brancher plus tard une vraie IA.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.managers;

import android.graphics.Bitmap;

import com.example.ai_tracker.models.ScanResult;

/**
 * Contrat d'un moteur de reconnaissance d'aliments.
 *
 * L'écran Scanner ne dépend que de cette interface. Pour intégrer une vraie IA
 * (TensorFlow Lite embarqué, ML Kit, API distante...), il suffit de créer une
 * nouvelle implémentation et de la retourner dans {@link #create()} :
 * aucune autre partie de l'application n'est à modifier.
 */
public interface FoodRecognizer {

    /**
     * Analyse une image. Méthode potentiellement longue : elle est appelée
     * sur un thread d'arrière-plan par ScannerActivity.
     */
    ScanResult recognize(Bitmap image);

    /** true si les résultats sont simulés (affiche la mention "Demo"). */
    boolean isSimulation();

    /** Point unique de création du moteur utilisé par l'application. */
    static FoodRecognizer create() {
        return new DemoFoodRecognizer();
    }
}
