/*
 * Projet : AI Calorie Tracker
 * Fichier : MainActivity.java
 * Description : Interface principale — Dashboard : calories, macronutriments, repas du jour et conseils.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import com.example.ai_tracker.R;
import com.example.ai_tracker.managers.FoodDatabase;
import com.example.ai_tracker.models.Meal;
import com.example.ai_tracker.models.MealType;
import com.example.ai_tracker.models.NutritionGoal;
import com.example.ai_tracker.models.NutritionTotals;
import com.example.ai_tracker.models.UserProfile;
import com.example.ai_tracker.utils.Constants;
import com.example.ai_tracker.utils.DateUtils;
import com.example.ai_tracker.utils.FormatUtils;
import com.example.ai_tracker.utils.NutritionCalculator;
import com.example.ai_tracker.utils.UiUtils;
import com.example.ai_tracker.views.CircularProgressView;

import java.util.List;

/**
 * Dashboard. Toutes les valeurs sont recalculées dans onResume() à partir du
 * NutritionManager : après un ajout, une modification ou une suppression,
 * le retour sur cet écran affiche donc des données à jour.
 */
public class MainActivity extends BaseActivity {

    private static final String TAG = "MainActivity";
    private static final String STATE_SCROLL_Y = "state_scroll_y";

    private ScrollView scroll;
    private TextView textDate, textGreeting, avatar, textGoalBadge;
    private View heroCard;
    private CircularProgressView ringCalories;
    private TextView textRingValue, textRingLabel, textEaten, textGoal, textProgress;
    private ProgressBar progressDay;
    private TextView textProtein, textCarbs, textFat, textProteinGoal, textCarbsGoal, textFatGoal;
    private ProgressBar progressProtein, progressCarbs, progressFat;
    private View cardInsight;
    private TextView textInsight;
    private final View[] mealRows = new View[4];

    /** Dernière progression affichée : évite de relancer l'animation inutilement. */
    private float lastRingProgress = -1f;

    // =====================================================================
    //  Cycle de vie
    // =====================================================================

    /**
     * onCreate : création de l'activité. On charge le layout XML, on récupère
     * les vues et on installe les écouteurs. Appelé une seule fois par instance
     * (et de nouveau après une rotation, l'activité étant recréée).
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setupScreen(R.string.title_home, false);
        Log.d(TAG, "onCreate");

        bindViews();
        setupListeners();

        if (savedInstanceState != null) {
            // Rotation : on restaure la position de défilement sauvegardée
            final int y = savedInstanceState.getInt(STATE_SCROLL_Y, 0);
            scroll.post(() -> scroll.scrollTo(0, y));
        } else {
            // Premier lancement de l'instance : traite une éventuelle redirection
            handleRedirect(getIntent());
        }
    }

    /** onStart : l'activité devient visible (mais pas encore interactive). */
    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart — dashboard visible");
    }

    /**
     * onResume : l'activité est au premier plan et interactive.
     * C'est ici que l'on recalcule le dashboard, car on y revient après chaque
     * ajout / modification / suppression effectué dans un autre écran.
     */
    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume — refreshing dashboard");
        refreshDashboard();
    }

    /**
     * onPause : une autre activité passe au premier plan. Il faut libérer
     * rapidement les ressources (animations...). Les données du journal sont
     * déjà persistées par NutritionManager à chaque modification.
     */
    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause");
    }

    /** onStop : l'activité n'est plus visible (autre écran ou application en arrière-plan). */
    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop");
    }

    /**
     * onDestroy : destruction de l'instance (fermeture définitive ou recréation
     * lors d'un changement de configuration comme la rotation de l'écran).
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy — isChangingConfigurations=" + isChangingConfigurations());
    }

    /**
     * Sauvegarde de l'état de l'interface avant une recréation (rotation) :
     * ici la position de défilement. Les données métier, elles, vivent dans
     * NutritionManager / ProfileManager et ne sont jamais perdues.
     */
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_SCROLL_Y, scroll.getScrollY());
    }

    /** Le Dashboard est en mode singleTop : un nouvel Intent arrive ici. */
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleRedirect(intent);
    }

    // =====================================================================
    //  Initialisation
    // =====================================================================

    @Override
    protected int getSelectedNavId() {
        return R.id.nav_home;
    }

    private void bindViews() {
        scroll = findViewById(R.id.scroll);
        textDate = findViewById(R.id.text_date);
        textGreeting = findViewById(R.id.text_greeting);
        avatar = findViewById(R.id.avatar);
        textGoalBadge = findViewById(R.id.text_goal_badge);
        heroCard = findViewById(R.id.hero_card);
        ringCalories = findViewById(R.id.ring_calories);
        textRingValue = findViewById(R.id.text_ring_value);
        textRingLabel = findViewById(R.id.text_ring_label);
        textEaten = findViewById(R.id.text_eaten);
        textGoal = findViewById(R.id.text_goal);
        textProgress = findViewById(R.id.text_progress);
        progressDay = findViewById(R.id.progress_day);
        textProtein = findViewById(R.id.text_protein);
        textCarbs = findViewById(R.id.text_carbs);
        textFat = findViewById(R.id.text_fat);
        textProteinGoal = findViewById(R.id.text_protein_goal);
        textCarbsGoal = findViewById(R.id.text_carbs_goal);
        textFatGoal = findViewById(R.id.text_fat_goal);
        progressProtein = findViewById(R.id.progress_protein);
        progressCarbs = findViewById(R.id.progress_carbs);
        progressFat = findViewById(R.id.progress_fat);
        cardInsight = findViewById(R.id.card_insight);
        textInsight = findViewById(R.id.text_insight);
        mealRows[0] = findViewById(R.id.row_breakfast);
        mealRows[1] = findViewById(R.id.row_lunch);
        mealRows[2] = findViewById(R.id.row_dinner);
        mealRows[3] = findViewById(R.id.row_snacks);

        TextView quickAddSub = findViewById(R.id.text_quick_add_sub);
        quickAddSub.setText(getString(R.string.quick_add_subtitle, FoodDatabase.size()));
    }

    private void setupListeners() {
        avatar.setOnClickListener(v -> navigateTo(ProfileActivity.class));
        findViewById(R.id.card_quick_add).setOnClickListener(v -> navigateTo(AddFoodActivity.class));
        findViewById(R.id.card_quick_scan).setOnClickListener(v -> navigateTo(ScannerActivity.class));
        findViewById(R.id.link_journal).setOnClickListener(v -> openJournal(DateUtils.todayKey()));

        // Chaque ligne de repas ouvre l'écran Add Food pré-réglé sur ce repas
        MealType[] types = MealType.values();
        for (int i = 0; i < mealRows.length; i++) {
            final MealType type = types[i];
            mealRows[i].setOnClickListener(v -> {
                Intent intent = new Intent(this, AddFoodActivity.class);
                intent.putExtra(Constants.EXTRA_MEAL_TYPE, type.name());
                intent.putExtra(Constants.EXTRA_DATE, DateUtils.todayKey());
                startActivity(intent);
            });
        }
    }

    /** Ouvre le journal sur une date (transmise via putExtra / getStringExtra). */
    private void openJournal(String dateKey) {
        Intent intent = new Intent(this, JournalActivity.class);
        intent.putExtra(Constants.EXTRA_DATE, dateKey);
        startActivity(intent);
    }

    /** Redirection demandée par un autre écran (ex : après un ajout → journal). */
    private void handleRedirect(Intent intent) {
        if (intent == null) return;
        if (Constants.SCREEN_JOURNAL.equals(intent.getStringExtra(Constants.EXTRA_OPEN_SCREEN))) {
            Intent journal = new Intent(this, JournalActivity.class);
            journal.putExtra(Constants.EXTRA_DATE, intent.getStringExtra(Constants.EXTRA_DATE));
            journal.putExtra(Constants.EXTRA_HIGHLIGHT_ENTRY,
                    intent.getLongExtra(Constants.EXTRA_HIGHLIGHT_ENTRY, -1));
            intent.removeExtra(Constants.EXTRA_OPEN_SCREEN);
            startActivity(journal);
        }
    }

    // =====================================================================
    //  Calcul et affichage du dashboard
    // =====================================================================

    private void refreshDashboard() {
        UserProfile profile = profiles.getProfile();
        NutritionGoal goal = profile.getNutritionGoal();
        String today = DateUtils.todayKey();
        NutritionTotals totals = nutrition.getTotals(today);

        // En-tête
        textDate.setText(DateUtils.formatLong(today));
        textGreeting.setText(getString(R.string.greeting_format,
                getString(DateUtils.greetingRes()), profile.getFirstName()));
        avatar.setText(profile.getInitials());

        // Carte principale : calories
        double eaten = totals.getCalories();
        int target = goal.getCalories();
        double remaining = target - eaten;
        float fraction = NutritionCalculator.progress(eaten, target);
        boolean over = remaining < 0;

        // Badge d'état calculé à partir des vraies données (tolérance 85 % – 105 %)
        int statusRes;
        if (eaten <= 0) statusRes = R.string.hero_status_start;
        else if (NutritionCalculator.isOverGoal(eaten, target)) statusRes = R.string.hero_status_over;
        else if (NutritionCalculator.isGoalAchieved(eaten, target)) statusRes = R.string.hero_status_reached;
        else statusRes = R.string.hero_status_on_track;
        textGoalBadge.setText(statusRes);
        textRingValue.setText(FormatUtils.kcal(Math.abs(remaining)));
        textRingLabel.setText(over ? R.string.kcal_over : R.string.kcal_left);
        heroCard.setBackgroundResource(over ? R.drawable.bg_card_hero_over : R.drawable.bg_card_hero);
        textEaten.setText(getString(R.string.kcal_unit_value, FormatUtils.kcal(eaten)));
        textGoal.setText(getString(R.string.kcal_unit_value, FormatUtils.kcal(target)));
        textProgress.setText(getString(R.string.percent_format, Math.round(fraction * 100)));
        progressDay.setProgress((int) Math.min(1000, fraction * 1000));

        if (Math.abs(fraction - lastRingProgress) > 0.0001f) {
            ringCalories.setProgress(fraction, true);
            lastRingProgress = fraction;
        }

        // Macronutriments
        bindMacro(textProtein, textProteinGoal, progressProtein, totals.getProtein(),
                goal.getProteinGrams(), R.color.macro_protein);
        bindMacro(textCarbs, textCarbsGoal, progressCarbs, totals.getCarbs(),
                goal.getCarbsGrams(), R.color.macro_carbs);
        bindMacro(textFat, textFatGoal, progressFat, totals.getFat(),
                goal.getFatGrams(), R.color.macro_fat);

        // Résumé des repas
        List<Meal> meals = nutrition.getMeals(today);
        for (int i = 0; i < meals.size(); i++) {
            bindMealRow(mealRows[i], meals.get(i));
        }

        // Conseil du jour
        cardInsight.setVisibility(profile.isShowTips() ? View.VISIBLE : View.GONE);
        textInsight.setText(buildInsight(totals, goal, meals));
    }

    private void bindMacro(TextView value, TextView goalText, ProgressBar bar,
                           double consumed, int goal, int colorRes) {
        value.setText(FormatUtils.grams(consumed));
        goalText.setText(getString(R.string.macro_of_goal, String.valueOf(goal)));
        UiUtils.setMacroProgress(bar, consumed, goal, colorRes);
    }

    private void bindMealRow(View row, Meal meal) {
        MealType type = meal.getType();
        View iconBg = row.findViewById(R.id.meal_icon_bg);
        ImageView icon = row.findViewById(R.id.meal_icon);
        TextView name = row.findViewById(R.id.meal_name);
        TextView preview = row.findViewById(R.id.meal_preview);
        TextView kcal = row.findViewById(R.id.meal_kcal);

        UiUtils.tintBackground(iconBg, type.getSoftColorRes());
        icon.setImageResource(type.getIconRes());
        name.setText(type.getLabelRes());
        if (meal.isEmpty()) {
            preview.setText(R.string.meal_empty_hint);
            kcal.setText(getString(R.string.kcal_unit_value, "0"));
            kcal.setTextColor(getColor(R.color.text_tertiary));
        } else {
            preview.setText(meal.getFoodNamesPreview(2));
            kcal.setText(getString(R.string.kcal_unit_value, FormatUtils.kcal(meal.getTotals().getCalories())));
            kcal.setTextColor(getColor(R.color.text_primary));
        }
    }

    /**
     * Conseil contextuel calculé à partir des données réelles du jour
     * (aucune valeur aléatoire).
     */
    private String buildInsight(NutritionTotals totals, NutritionGoal goal, List<Meal> meals) {
        double eaten = totals.getCalories();
        double remaining = goal.getCalories() - eaten;
        double proteinLeft = goal.getProteinGrams() - totals.getProtein();

        if (totals.isEmpty()) {
            return getString(R.string.insight_empty);
        }
        if (NutritionCalculator.isOverGoal(eaten, goal.getCalories())) {
            return getString(R.string.insight_over, FormatUtils.kcal(-remaining));
        }
        if (NutritionCalculator.isGoalAchieved(eaten, goal.getCalories())) {
            return remaining > 0
                    ? getString(R.string.insight_close, FormatUtils.kcal(remaining))
                    : getString(R.string.insight_done);
        }
        if (proteinLeft > goal.getProteinGrams() * 0.4) {
            return getString(R.string.insight_protein, FormatUtils.number(proteinLeft));
        }
        return getString(R.string.insight_dinner, FormatUtils.kcal(remaining));
    }

    @Override
    protected void onDataReset() {
        lastRingProgress = -1f;
        refreshDashboard();
    }
}
