/*
 * Projet : AI Calorie Tracker
 * Fichier : FoodDetailActivity.java
 * Description : Détails nutritionnels, saisie de quantité/portion/repas, ajout ou modification d'une entrée.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.activities;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;

import com.example.ai_tracker.R;
import com.example.ai_tracker.managers.FoodDatabase;
import com.example.ai_tracker.models.EntrySource;
import com.example.ai_tracker.models.Food;
import com.example.ai_tracker.models.FoodEntry;
import com.example.ai_tracker.models.MealType;
import com.example.ai_tracker.models.NutritionTotals;
import com.example.ai_tracker.utils.Constants;
import com.example.ai_tracker.utils.DateUtils;
import com.example.ai_tracker.utils.FormatUtils;

import java.util.Calendar;

/**
 * Écran secondaire à deux modes :
 *  - ajout   : reçoit EXTRA_FOOD_ID, EXTRA_MEAL_TYPE et EXTRA_DATE ;
 *  - édition : reçoit EXTRA_ENTRY_ID (entrée existante du journal).
 * Les calories et macronutriments sont recalculés à chaque frappe.
 */
public class FoodDetailActivity extends BaseActivity {

    private static final String STATE_UNIT = "state_unit";

    /** Unités proposées dans le Spinner (index). */
    private static final int UNIT_GRAMS = 0;
    private static final int UNIT_SERVING = 1;
    private static final int UNIT_OUNCE = 2;
    private static final double OUNCE_GRAMS = 28.0;
    private static final double MIN_GRAMS = 1;
    private static final double MAX_GRAMS = 2000;

    private Food food;
    private FoodEntry editedEntry;   // null en mode ajout
    private String dateKey;

    private EditText editQuantity;
    private Spinner spinnerUnit;
    private RadioGroup radioMeal;
    private Button buttonSubmit;
    private TextView resultFor, resultKcal, resultProtein, resultCarbs, resultFat;
    private int currentUnit = UNIT_SERVING;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_detail);

        // Lecture des données transmises par Intent
        long entryId = getIntent().getLongExtra(Constants.EXTRA_ENTRY_ID, -1);
        MealType meal;
        double initialGrams;
        setupScreen(entryId >= 0 ? R.string.title_edit_entry : R.string.title_food_detail, true);

        if (entryId >= 0) {
            editedEntry = nutrition.getEntry(entryId);
            if (editedEntry == null) {   // entrée supprimée entre-temps
                finish();
                return;
            }
            food = editedEntry.getFood();
            dateKey = editedEntry.getDateKey();
            meal = editedEntry.getMealType();
            initialGrams = editedEntry.getGrams();
            currentUnit = UNIT_GRAMS;
        } else {
            food = FoodDatabase.getById(getIntent().getIntExtra(Constants.EXTRA_FOOD_ID, -1));
            if (food == null) {
                finish();
                return;
            }
            dateKey = getIntent().getStringExtra(Constants.EXTRA_DATE);
            if (dateKey == null) dateKey = DateUtils.todayKey();
            meal = MealType.fromName(getIntent().getStringExtra(Constants.EXTRA_MEAL_TYPE),
                    MealType.suggestForHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)));
            initialGrams = food.getServingGrams();
            currentUnit = UNIT_SERVING;
        }
        ActionBar bar = getSupportActionBar();
        if (bar != null) bar.setTitle(editedEntry != null ? R.string.title_edit_entry : R.string.title_food_detail);

        bindViews();
        bindFoodInfo();
        setupUnitSpinner();

        if (savedInstanceState == null) {
            // Premier affichage : valeurs initiales
            spinnerUnit.setSelection(currentUnit, false);
            editQuantity.setText(FormatUtils.plain(initialGrams / unitGrams(currentUnit)));
            radioMeal.check(radioIdFor(meal));
        } else {
            // Rotation : EditText, Spinner et RadioGroup restaurent eux-mêmes leur état
            currentUnit = savedInstanceState.getInt(STATE_UNIT, currentUnit);
        }

        setupListeners();
        recalculate();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_UNIT, currentUnit);
    }

    @Override
    protected int getSelectedNavId() {
        return 0; // écran secondaire : pas de barre de navigation
    }

    @Override
    protected View getFixedBottomBar() {
        return (View) findViewById(R.id.button_submit).getParent();
    }

    private void bindViews() {
        editQuantity = findViewById(R.id.edit_quantity);
        spinnerUnit = findViewById(R.id.spinner_unit);
        radioMeal = findViewById(R.id.radio_meal);
        buttonSubmit = findViewById(R.id.button_submit);
        resultFor = findViewById(R.id.result_for);
        resultKcal = findViewById(R.id.result_kcal);
        resultProtein = findViewById(R.id.result_protein);
        resultCarbs = findViewById(R.id.result_carbs);
        resultFat = findViewById(R.id.result_fat);
        buttonSubmit.setText(editedEntry != null ? R.string.save_changes : R.string.add_to_journal);
    }

    /** En-tête et TableLayout des valeurs pour 100 g. */
    private void bindFoodInfo() {
        ((TextView) findViewById(R.id.detail_emoji)).setText(food.getEmoji());
        ((TextView) findViewById(R.id.detail_name)).setText(food.getName());
        ((TextView) findViewById(R.id.detail_category)).setText(
                food.getCategory().getEmoji() + "  " + getString(food.getCategory().getLabelRes()));
        ((TextView) findViewById(R.id.detail_per100)).setText(
                getString(R.string.per_100g, FormatUtils.kcal(food.getCaloriesPer100g())));
        ((TextView) findViewById(R.id.table_kcal)).setText(
                getString(R.string.kcal_unit_value, FormatUtils.kcal(food.getCaloriesPer100g())));
        ((TextView) findViewById(R.id.table_protein)).setText(FormatUtils.grams(food.getProteinPer100g()));
        ((TextView) findViewById(R.id.table_carbs)).setText(FormatUtils.grams(food.getCarbsPer100g()));
        ((TextView) findViewById(R.id.table_fat)).setText(FormatUtils.grams(food.getFatPer100g()));
        ((TextView) findViewById(R.id.text_entry_date)).setText(DateUtils.formatLong(dateKey));
    }

    /** Spinner des portions : grammes, portion de référence, once. */
    private void setupUnitSpinner() {
        String[] units = {
                getString(R.string.unit_grams),
                getString(R.string.unit_serving, food.getServingLabel(), FormatUtils.number(food.getServingGrams())),
                getString(R.string.unit_ounce)
        };
        ArrayAdapter<String> unitAdapter = new ArrayAdapter<>(this, R.layout.item_spinner, units);
        unitAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinnerUnit.setAdapter(unitAdapter);
    }

    private void setupListeners() {
        editQuantity.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                recalculate();
            }
        });

        spinnerUnit.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == currentUnit) return;
                // Conversion : la quantité réelle (en grammes) reste identique
                double grams = currentGrams();
                currentUnit = position;
                editQuantity.setText(FormatUtils.plain(grams / unitGrams(position)));
                editQuantity.setSelection(editQuantity.getText().length());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        findViewById(R.id.button_minus).setOnClickListener(v -> stepQuantity(-1));
        findViewById(R.id.button_plus).setOnClickListener(v -> stepQuantity(1));
        buttonSubmit.setOnClickListener(v -> submit());
    }

    // =====================================================================
    //  Calculs
    // =====================================================================

    private double unitGrams(int unit) {
        if (unit == UNIT_SERVING) return food.getServingGrams();
        if (unit == UNIT_OUNCE) return OUNCE_GRAMS;
        return 1;
    }

    private double stepFor(int unit) {
        if (unit == UNIT_SERVING) return 0.5;
        if (unit == UNIT_OUNCE) return 1;
        return 10;
    }

    /** Quantité saisie convertie en grammes (0 si invalide). */
    private double currentGrams() {
        double amount = FormatUtils.parse(editQuantity.getText().toString(), 0);
        return amount * unitGrams(currentUnit);
    }

    private void stepQuantity(int direction) {
        double amount = FormatUtils.parse(editQuantity.getText().toString(), 0);
        double step = stepFor(currentUnit);
        double next = Math.max(step, Math.round((amount + direction * step) / step) * step);
        editQuantity.setText(FormatUtils.plain(next));
        editQuantity.setSelection(editQuantity.getText().length());
    }

    /** Calcul automatique des calories et macronutriments pour la quantité saisie. */
    private void recalculate() {
        double grams = currentGrams();
        boolean valid = grams >= MIN_GRAMS && grams <= MAX_GRAMS;
        NutritionTotals n = food.nutritionFor(valid ? grams : 0);

        resultFor.setText(getString(R.string.total_for_portion, FormatUtils.grams(grams)));
        resultKcal.setText(FormatUtils.kcal(n.getCalories()));
        resultProtein.setText(FormatUtils.grams(n.getProtein()));
        resultCarbs.setText(FormatUtils.grams(n.getCarbs()));
        resultFat.setText(FormatUtils.grams(n.getFat()));

        buttonSubmit.setEnabled(valid);
        editQuantity.setError(valid || editQuantity.getText().length() == 0
                ? null : getString(R.string.error_quantity));
    }

    private int radioIdFor(MealType meal) {
        switch (meal) {
            case BREAKFAST: return R.id.radio_breakfast;
            case LUNCH: return R.id.radio_lunch;
            case DINNER: return R.id.radio_dinner;
            default: return R.id.radio_snacks;
        }
    }

    private MealType selectedMeal() {
        int id = radioMeal.getCheckedRadioButtonId();
        if (id == R.id.radio_breakfast) return MealType.BREAKFAST;
        if (id == R.id.radio_lunch) return MealType.LUNCH;
        if (id == R.id.radio_dinner) return MealType.DINNER;
        return MealType.SNACKS;
    }

    // =====================================================================
    //  Enregistrement
    // =====================================================================

    private void submit() {
        double grams = currentGrams();
        if (grams < MIN_GRAMS || grams > MAX_GRAMS) {
            editQuantity.setError(getString(R.string.error_quantity));
            return;
        }
        MealType meal = selectedMeal();
        if (editedEntry != null) {
            nutrition.updateEntry(editedEntry.getId(), grams, meal);
            Toast.makeText(this, R.string.toast_updated, Toast.LENGTH_SHORT).show();
            finish(); // le journal se rafraîchit dans onResume()
        } else {
            FoodEntry entry = nutrition.addEntry(food, grams, meal, dateKey, EntrySource.MANUAL);
            Toast.makeText(this, getString(R.string.toast_added, food.getName(),
                    getString(meal.getLabelRes())), Toast.LENGTH_SHORT).show();
            openJournalAfterAdd(dateKey, entry.getId());
        }
    }

    // =====================================================================
    //  Menu : suppression (mode édition uniquement)
    // =====================================================================

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (editedEntry != null) {
            getMenuInflater().inflate(R.menu.menu_food_detail, menu);
        }
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_delete_entry && editedEntry != null) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_delete_title)
                    .setMessage(getString(R.string.dialog_delete_message,
                            food.getName(), FormatUtils.grams(editedEntry.getGrams())))
                    .setNegativeButton(R.string.dialog_cancel, null)
                    .setPositiveButton(R.string.dialog_delete_confirm, (d, w) -> {
                        nutrition.deleteEntry(editedEntry.getId());
                        Toast.makeText(this, getString(R.string.entry_deleted, food.getName()),
                                Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDataReset() {
        finish(); // l'entrée éditée n'existe plus après une réinitialisation
    }
}
