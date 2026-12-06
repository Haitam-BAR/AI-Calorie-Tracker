/*
 * Projet : AI Calorie Tracker
 * Fichier : ScannerActivity.java
 * Description : AI Food Scanner : choix d'une photo, analyse (simulée), résultat et ajout au journal.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.activities;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AnimationUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;

import com.example.ai_tracker.R;
import com.example.ai_tracker.managers.FoodDatabase;
import com.example.ai_tracker.managers.FoodRecognizer;
import com.example.ai_tracker.models.EntrySource;
import com.example.ai_tracker.models.Food;
import com.example.ai_tracker.models.FoodEntry;
import com.example.ai_tracker.models.MealType;
import com.example.ai_tracker.models.NutritionTotals;
import com.example.ai_tracker.models.ScanResult;
import com.example.ai_tracker.utils.Constants;
import com.example.ai_tracker.utils.DateUtils;
import com.example.ai_tracker.utils.FormatUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Calendar;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Écran du scanner. Il ne dépend que de l'interface {@link FoodRecognizer} :
 * remplacer la simulation par un vrai modèle ne demande aucune modification ici.
 *
 * L'analyse s'exécute sur un thread d'arrière-plan ; le résultat est publié
 * sur le thread principal via un Handler.
 */
public class ScannerActivity extends BaseActivity {

    private static final String STATE_URI = "state_uri";
    private static final String STATE_FOOD = "state_food";
    private static final String STATE_GRAMS = "state_grams";
    private static final String STATE_CONFIDENCE = "state_confidence";
    private static final String STATE_ANALYZING = "state_analyzing";
    private static final int MAX_IMAGE_SIZE = 1024;
    private static final long STEP_DELAY_MS = 650;

    private final FoodRecognizer recognizer = FoodRecognizer.create();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private Uri imageUri;
    private Bitmap image;
    private ScanResult result;
    private boolean analyzing;
    private int stepIndex;

    private ScrollView scroll;
    private View scanFrame, placeholder, overlay, scanLine, scanGlow, cardResult;
    private ImageView imagePreview, scanCorners;
    private TextView textStep;
    private Button buttonAnalyze;
    private Spinner spinnerMeal;
    private ObjectAnimator lineAnimator, glowAnimator, cornersAnimator;

    /** Sélection d'une image dans la galerie (aucune permission nécessaire). */
    private final ActivityResultLauncher<String> pickImage =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) loadImage(uri, true);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scanner);
        setupScreen(R.string.title_scanner, false);

        scroll = findViewById(R.id.scroll);
        scanFrame = findViewById(R.id.scan_frame);
        placeholder = findViewById(R.id.scan_placeholder);
        overlay = findViewById(R.id.scan_overlay);
        scanLine = findViewById(R.id.scan_line);
        scanGlow = findViewById(R.id.scan_glow);
        cardResult = findViewById(R.id.card_result);
        imagePreview = findViewById(R.id.image_preview);
        scanCorners = findViewById(R.id.scan_corners);
        textStep = findViewById(R.id.text_scan_step);
        buttonAnalyze = findViewById(R.id.button_analyze);
        spinnerMeal = findViewById(R.id.spinner_meal);

        scanFrame.setClipToOutline(true); // la photo suit les coins arrondis du cadre
        setupMealSpinner();

        scanFrame.setOnClickListener(v -> { if (!analyzing) pickImage.launch("image/*"); });
        findViewById(R.id.button_gallery).setOnClickListener(v -> { if (!analyzing) pickImage.launch("image/*"); });
        buttonAnalyze.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.pulse));
            startAnalysis();
        });
        findViewById(R.id.button_add_result).setOnClickListener(v -> addResultToJournal());
        findViewById(R.id.link_search_manually).setOnClickListener(v -> {
            Intent intent = new Intent(this, AddFoodActivity.class);
            intent.putExtra(Constants.EXTRA_MEAL_TYPE, selectedMeal().name());
            startActivity(intent);
        });

        startCornersPulse();
        if (savedInstanceState != null) restoreState(savedInstanceState);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (imageUri != null) outState.putString(STATE_URI, imageUri.toString());
        if (result != null) {
            outState.putInt(STATE_FOOD, result.getFood().getId());
            outState.putDouble(STATE_GRAMS, result.getEstimatedGrams());
            outState.putInt(STATE_CONFIDENCE, result.getConfidence());
        }
        outState.putBoolean(STATE_ANALYZING, analyzing);
    }

    /** Après une rotation : photo, résultat ou analyse en cours sont rétablis. */
    private void restoreState(Bundle state) {
        String uri = state.getString(STATE_URI);
        if (uri != null) loadImage(Uri.parse(uri), false);
        Food food = FoodDatabase.getById(state.getInt(STATE_FOOD, -1));
        if (food != null) {
            showResult(new ScanResult(food, state.getDouble(STATE_GRAMS, food.getServingGrams()),
                    state.getInt(STATE_CONFIDENCE, 70), recognizer.isSimulation()), false);
        } else if (state.getBoolean(STATE_ANALYZING, false) && image != null) {
            startAnalysis(); // l'analyse interrompue par la rotation est relancée
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mainHandler.removeCallbacksAndMessages(null);
        executor.shutdownNow();
        stopScanAnimation();
        if (cornersAnimator != null) cornersAnimator.cancel();
    }

    @Override
    protected int getSelectedNavId() {
        return R.id.nav_scanner;
    }

    private void setupMealSpinner() {
        MealType[] types = MealType.values();
        String[] labels = new String[types.length];
        for (int i = 0; i < types.length; i++) labels[i] = getString(types[i].getLabelRes());
        ArrayAdapter<String> mealAdapter = new ArrayAdapter<>(this, R.layout.item_spinner, labels);
        mealAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinnerMeal.setAdapter(mealAdapter);
        spinnerMeal.setSelection(MealType.suggestForHour(
                Calendar.getInstance().get(Calendar.HOUR_OF_DAY)).ordinal());
    }

    private MealType selectedMeal() {
        return MealType.values()[spinnerMeal.getSelectedItemPosition()];
    }

    // =====================================================================
    //  Photo
    // =====================================================================

    /** Décodage de la photo en taille réduite (évite les erreurs mémoire). */
    private void loadImage(Uri uri, boolean resetResult) {
        try {
            Bitmap bitmap = decodeSampled(uri);
            if (bitmap == null) throw new IOException("decode failed");
            imageUri = uri;
            image = bitmap;
            imagePreview.setImageBitmap(bitmap);
            imagePreview.setVisibility(View.VISIBLE);
            imagePreview.setAlpha(0f);
            imagePreview.animate().alpha(1f).setDuration(300).start();
            placeholder.setVisibility(View.GONE);
            buttonAnalyze.setEnabled(true);
            if (resetResult) {
                result = null;
                cardResult.setVisibility(View.GONE);
                buttonAnalyze.setText(R.string.scanner_analyze);
            }
        } catch (IOException | SecurityException e) {
            Toast.makeText(this, R.string.scanner_image_error, Toast.LENGTH_LONG).show();
        }
    }

    private Bitmap decodeSampled(Uri uri) throws IOException {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(in, null, bounds);
        }
        int sample = 1;
        while (bounds.outWidth / sample > MAX_IMAGE_SIZE || bounds.outHeight / sample > MAX_IMAGE_SIZE) {
            sample *= 2;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            return BitmapFactory.decodeStream(in, null, options);
        }
    }

    // =====================================================================
    //  Analyse
    // =====================================================================

    private void startAnalysis() {
        if (image == null) {
            Toast.makeText(this, R.string.scanner_pick_first, Toast.LENGTH_SHORT).show();
            return;
        }
        if (analyzing) return;
        analyzing = true;
        result = null;
        cardResult.setVisibility(View.GONE);
        buttonAnalyze.setEnabled(false);
        overlay.setVisibility(View.VISIBLE);
        overlay.setAlpha(0f);
        overlay.animate().alpha(1f).setDuration(200).start();
        startScanAnimation();

        // Étapes affichées pendant l'analyse
        stepIndex = 0;
        showNextStep();

        final Bitmap input = image;
        executor.execute(() -> {
            ScanResult r = recognizer.recognize(input);           // thread d'arrière-plan
            mainHandler.post(() -> {                                // retour au thread UI
                if (isFinishing() || isDestroyed()) return;
                analyzing = false;
                showResult(r, true);
            });
        });
    }

    private final int[] steps = {R.string.scanner_step_1, R.string.scanner_step_2, R.string.scanner_step_3};

    private void showNextStep() {
        if (!analyzing) return;
        textStep.setText(steps[Math.min(stepIndex, steps.length - 1)]);
        stepIndex++;
        if (stepIndex < steps.length) mainHandler.postDelayed(this::showNextStep, STEP_DELAY_MS);
    }

    private void showResult(ScanResult r, boolean animate) {
        result = r;
        stopScanAnimation();
        overlay.setVisibility(View.GONE);
        buttonAnalyze.setEnabled(image != null);
        buttonAnalyze.setText(R.string.scanner_analyze_again);

        Food food = r.getFood();
        NutritionTotals n = r.getNutrition();
        ((TextView) findViewById(R.id.result_emoji)).setText(food.getEmoji());
        ((TextView) findViewById(R.id.result_name)).setText(food.getName());
        ((TextView) findViewById(R.id.result_portion)).setText(getString(R.string.scanner_estimated_portion,
                food.getServingLabel(), FormatUtils.number(r.getEstimatedGrams())));
        ((TextView) findViewById(R.id.result_confidence)).setText(
                getString(R.string.scanner_confidence, r.getConfidence()));
        ((TextView) findViewById(R.id.result_kcal)).setText(FormatUtils.kcal(n.getCalories()));
        ((TextView) findViewById(R.id.result_protein)).setText(FormatUtils.grams(n.getProtein()));
        ((TextView) findViewById(R.id.result_carbs)).setText(FormatUtils.grams(n.getCarbs()));
        ((TextView) findViewById(R.id.result_fat)).setText(FormatUtils.grams(n.getFat()));

        cardResult.setVisibility(View.VISIBLE);
        if (animate) {
            cardResult.startAnimation(AnimationUtils.loadAnimation(this, R.anim.slide_up));
            scroll.postDelayed(() -> scroll.smoothScrollTo(0, cardResult.getTop() - 40), 150);
        }
    }

    private void addResultToJournal() {
        if (result == null) return;
        MealType meal = selectedMeal();
        String today = DateUtils.todayKey();
        FoodEntry entry = nutrition.addEntry(result.getFood(), result.getEstimatedGrams(),
                meal, today, EntrySource.SCANNER);
        Toast.makeText(this, getString(R.string.toast_added, result.getFood().getName(),
                getString(meal.getLabelRes())), Toast.LENGTH_SHORT).show();
        openJournalAfterAdd(today, entry.getId());
    }

    // =====================================================================
    //  Animations du viseur
    // =====================================================================

    /** Légère pulsation des coins du viseur. */
    private void startCornersPulse() {
        cornersAnimator = ObjectAnimator.ofFloat(scanCorners, View.ALPHA, 1f, 0.45f);
        cornersAnimator.setDuration(1300);
        cornersAnimator.setRepeatMode(ValueAnimator.REVERSE);
        cornersAnimator.setRepeatCount(ValueAnimator.INFINITE);
        cornersAnimator.start();
    }

    /** Ligne lumineuse qui balaie la photo de haut en bas pendant l'analyse. */
    private void startScanAnimation() {
        scanFrame.post(() -> {
            if (!analyzing) return;
            float travel = scanFrame.getHeight() - scanLine.getHeight() - 40f;
            scanLine.setVisibility(View.VISIBLE);
            scanGlow.setVisibility(View.VISIBLE);
            lineAnimator = ObjectAnimator.ofFloat(scanLine, View.TRANSLATION_Y, 20f, travel);
            glowAnimator = ObjectAnimator.ofFloat(scanGlow, View.TRANSLATION_Y,
                    20f - scanGlow.getHeight(), travel - scanGlow.getHeight());
            for (ObjectAnimator a : new ObjectAnimator[]{lineAnimator, glowAnimator}) {
                a.setDuration(1100);
                a.setInterpolator(new AccelerateDecelerateInterpolator());
                a.setRepeatMode(ValueAnimator.REVERSE);
                a.setRepeatCount(ValueAnimator.INFINITE);
                a.start();
            }
        });
    }

    private void stopScanAnimation() {
        if (lineAnimator != null) lineAnimator.cancel();
        if (glowAnimator != null) glowAnimator.cancel();
        scanLine.setVisibility(View.INVISIBLE);
        scanGlow.setVisibility(View.INVISIBLE);
    }
}
