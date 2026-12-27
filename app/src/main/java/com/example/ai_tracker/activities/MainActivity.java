/*
 * Projet : AI Calorie Tracker
 * Fichier : MainActivity.java
 * Description : Écran d'accueil et cycle de vie.
 * Responsable : Haitam Barchichou
 */
package com.example.ai_tracker.activities;

import android.os.Bundle;
import android.util.Log;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.example.ai_tracker.R;
import com.example.ai_tracker.managers.JournalManager;
import com.example.ai_tracker.managers.ServerSync;
import com.example.ai_tracker.models.DayTotals;
import com.example.ai_tracker.models.UserProfile;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Écran d'accueil : résumé des calories d'aujourd'hui. */
public class MainActivity extends BaseActivity {

    private static final String TAG = "MainActivity";

    // ----- Cycle de vie de l'activité -----

    /** 1. L'écran est créé : on charge le layout et on prépare les boutons. */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        selectTab(R.id.tab_home);
        findViewById(R.id.button_add).setOnClickListener(v -> openScreen(AddFoodActivity.class));
        findViewById(R.id.button_scan).setOnClickListener(v -> openScreen(ScannerActivity.class));
    }

    /** 2. L'écran devient visible. */
    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart");
    }

    /** 3. L'utilisateur peut toucher l'écran : on relit les données pour être toujours à jour. */
    @Override
    protected void onResume() {
        super.onResume();
        showData();
        new ServerSync(this).refresh(this, this::showData);   // partie de Soundous : données du serveur
    }

    /** Lit le profil et le journal du téléphone, puis remplit l'écran. */
    private void showData() {
        UserProfile profile = new UserProfile(this);
        DayTotals totals = new JournalManager(this).getTotals(LocalDate.now().toString());

        showHeader(profile);
        showCalories(totals, profile);
        showNutrients(totals, profile);
    }

    /** 4. Un autre écran passe devant. */
    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause");
    }

    /** 5. L'écran n'est plus visible. */
    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop");
    }

    /** 6. L'écran est détruit (fermeture ou rotation). */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
    }

    // ----- Affichage -----

    private void showHeader(UserProfile profile) {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.ENGLISH);
        setText(R.id.text_date, LocalDate.now().format(format));
        setText(R.id.text_hello, getString(R.string.hello, profile.name));
    }

    private void showCalories(DayTotals totals, UserProfile profile) {
        int left = profile.calorieGoal - totals.calories;
        setText(R.id.text_left, String.format(Locale.ENGLISH, "%,d", Math.abs(left)));
        setText(R.id.text_left_label, getString(left >= 0 ? R.string.kcal_left : R.string.kcal_over));
        setText(R.id.text_eaten, getString(R.string.kcal, totals.calories));
        setText(R.id.text_goal, getString(R.string.kcal, profile.calorieGoal));

        showProgress(R.id.progress_calories, totals.calories, profile.calorieGoal);
    }

    private void showNutrients(DayTotals totals, UserProfile profile) {
        showProgress(R.id.progress_protein, totals.protein, profile.getProteinGoal());
        showProgress(R.id.progress_carbs, totals.carbs, profile.getCarbsGoal());
        showProgress(R.id.progress_fat, totals.fat, profile.getFatGoal());

        setText(R.id.text_protein, getString(R.string.grams_of_goal, totals.protein, profile.getProteinGoal()));
        setText(R.id.text_carbs, getString(R.string.grams_of_goal, totals.carbs, profile.getCarbsGoal()));
        setText(R.id.text_fat, getString(R.string.grams_of_goal, totals.fat, profile.getFatGoal()));
    }

    // ----- Petites méthodes pour éviter les répétitions -----

    private void setText(int viewId, String text) {
        TextView view = findViewById(viewId);
        view.setText(text);
    }

    private void showProgress(int viewId, int value, int goal) {
        ProgressBar bar = findViewById(viewId);
        bar.setMax(goal);
        bar.setProgress(value);
    }
}
