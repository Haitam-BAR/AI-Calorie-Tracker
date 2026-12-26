/*
 * Projet : AI Calorie Tracker
 * Fichier : ScannerActivity.java
 * Description : Photo, analyse simulée et ajout au journal.
 * Responsable : Sassi Soundous
 */
package com.example.ai_tracker.activities;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.example.ai_tracker.R;
import com.example.ai_tracker.managers.JournalManager;
import com.example.ai_tracker.managers.PhotoAnalyzer;
import com.example.ai_tracker.models.Food;
import com.example.ai_tracker.models.FoodEntry;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;

/** Scanner : photo de la galerie -> analyse simulée -> ajout au journal. */
public class ScannerActivity extends BaseActivity {

    // Ouvre la galerie et appelle showPhoto() avec l'adresse (Uri) de la photo choisie
    private final ActivityResultLauncher<String> gallery =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::showPhoto);

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Bitmap photo;
    private Food result;   // aliment trouvé, null si pas encore d'analyse
    private Button buttonAnalyze;
    private View progress;
    private Spinner spinnerMeal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scanner);
        selectTab(R.id.tab_scan);

        buttonAnalyze = findViewById(R.id.button_analyze);
        progress = findViewById(R.id.progress_analyze);
        spinnerMeal = findViewById(R.id.spinner_meal);
        spinnerMeal.setSelection(FoodEntry.getMealForNow());

        findViewById(R.id.button_gallery).setOnClickListener(v -> gallery.launch("image/*"));
        buttonAnalyze.setOnClickListener(v -> analyze());
        findViewById(R.id.button_save).setOnClickListener(v -> addToJournal());
    }

    // ----- Étape 1 : la photo -----

    private void showPhoto(Uri uri) {
        if (uri == null) return;   // l'utilisateur a fermé la galerie sans choisir
        try {
            photo = loadPhoto(uri);
        } catch (IOException | SecurityException e) {
            photo = null;
        }
        if (photo == null) {
            Toast.makeText(this, R.string.error_photo, Toast.LENGTH_SHORT).show();
            return;
        }
        handler.removeCallbacksAndMessages(null);   // annule l'analyse d'une photo précédente
        progress.setVisibility(View.GONE);
        result = null;
        ImageView image = findViewById(R.id.image_photo);
        image.setImageBitmap(photo);
        findViewById(R.id.text_hint).setVisibility(View.GONE);
        findViewById(R.id.card_result).setVisibility(View.GONE);
        buttonAnalyze.setEnabled(true);
    }

    /** Lit la photo en deux fois : d'abord sa taille, puis l'image réduite (économise la mémoire). */
    private Bitmap loadPhoto(Uri uri) throws IOException {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        try (InputStream stream = getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(stream, null, options);
        }
        options.inJustDecodeBounds = false;
        options.inSampleSize = Math.max(1, Math.max(options.outWidth, options.outHeight) / 1000);
        try (InputStream stream = getContentResolver().openInputStream(uri)) {
            return BitmapFactory.decodeStream(stream, null, options);
        }
    }

    // ----- Étape 2 : l'analyse -----

    /** Affiche le chargement, puis le résultat après 1,5 seconde. */
    private void analyze() {
        buttonAnalyze.setEnabled(false);
        progress.setVisibility(View.VISIBLE);
        handler.postDelayed(() -> showResult(PhotoAnalyzer.findFood(photo)), 1500);
    }

    private void showResult(Food food) {
        result = food;
        int grams = food.getServingGrams();
        TextView name = findViewById(R.id.text_name);
        TextView calories = findViewById(R.id.text_calories);
        TextView macros = findViewById(R.id.text_macros);
        name.setText(getString(R.string.scan_result, food.getEmoji(), food.getName(), grams));
        calories.setText(getString(R.string.kcal, food.getCalories(grams)));
        macros.setText(getString(R.string.macros,
                food.getProtein(grams), food.getCarbs(grams), food.getFat(grams)));

        progress.setVisibility(View.GONE);
        buttonAnalyze.setEnabled(true);
        findViewById(R.id.card_result).setVisibility(View.VISIBLE);
    }

    // ----- Étape 3 : l'ajout au journal -----

    private void addToJournal() {
        new JournalManager(this).add(result.getId(), LocalDate.now().toString(),
                spinnerMeal.getSelectedItemPosition(), result.getServingGrams());
        Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show();
        openScreen(JournalActivity.class);
    }

    /** L'écran est fermé : on annule l'analyse en attente. */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
