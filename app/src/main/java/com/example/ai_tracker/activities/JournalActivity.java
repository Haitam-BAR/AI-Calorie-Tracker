/*
 * Projet : AI Calorie Tracker
 * Fichier : JournalActivity.java
 * Description : Journal alimentaire : sélection de date, repas, modification et suppression d'aliments.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.PopupMenu;

import com.example.ai_tracker.R;
import com.example.ai_tracker.adapters.JournalAdapter;
import com.example.ai_tracker.models.FoodEntry;
import com.example.ai_tracker.models.MealType;
import com.example.ai_tracker.models.NutritionGoal;
import com.example.ai_tracker.models.NutritionTotals;
import com.example.ai_tracker.utils.Constants;
import com.example.ai_tracker.utils.DateUtils;
import com.example.ai_tracker.utils.FormatUtils;
import com.example.ai_tracker.utils.NutritionCalculator;
import com.example.ai_tracker.views.CircularProgressView;

import java.util.ArrayList;
import java.util.Calendar;

/**
 * Journal d'une journée : une ListView (JournalAdapter) affiche les quatre repas.
 * La date est reçue par Intent (getStringExtra) et conservée lors d'une rotation.
 */
public class JournalActivity extends BaseActivity implements JournalAdapter.Listener {

    private static final String STATE_DATE = "state_date";

    private String dateKey;
    private long highlightEntryId = -1;

    private ListView list;
    private JournalAdapter adapter;
    private final ArrayList<JournalAdapter.Row> rows = new ArrayList<>();

    private TextView textDayTitle, textDayDate;
    private TextView textTotalKcal, textTotalGoal, textTotalStatus, textRingPercent;
    private CircularProgressView ringJournal;
    private TextView cellProteinEaten, cellProteinGoal, cellProteinLeft;
    private TextView cellCarbsEaten, cellCarbsGoal, cellCarbsLeft;
    private TextView cellFatEaten, cellFatGoal, cellFatLeft;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_journal);
        setupScreen(R.string.title_journal, false);

        // Date : état sauvegardé (rotation) > Intent > aujourd'hui
        if (savedInstanceState != null) {
            dateKey = savedInstanceState.getString(STATE_DATE);
        } else {
            dateKey = getIntent().getStringExtra(Constants.EXTRA_DATE);
            highlightEntryId = getIntent().getLongExtra(Constants.EXTRA_HIGHLIGHT_ENTRY, -1);
        }
        if (dateKey == null) dateKey = DateUtils.todayKey();

        list = findViewById(R.id.list_journal);
        textDayTitle = findViewById(R.id.text_day_title);
        textDayDate = findViewById(R.id.text_day_date);

        // En-tête de la liste : résumé du jour + TableLayout des macros
        View header = LayoutInflater.from(this).inflate(R.layout.header_journal_summary, list, false);
        bindHeader(header);
        list.addHeaderView(header, null, false);

        adapter = new JournalAdapter(this, rows, this);
        list.setAdapter(adapter);

        findViewById(R.id.button_prev_day).setOnClickListener(v -> changeDate(DateUtils.shift(dateKey, -1)));
        findViewById(R.id.button_next_day).setOnClickListener(v -> changeDate(DateUtils.shift(dateKey, 1)));
        findViewById(R.id.date_selector).setOnClickListener(v -> showDatePicker());
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_DATE, dateKey);
    }

    @Override
    protected int getSelectedNavId() {
        return R.id.nav_journal;
    }

    private void bindHeader(View h) {
        textTotalKcal = h.findViewById(R.id.text_total_kcal);
        textTotalGoal = h.findViewById(R.id.text_total_goal);
        textTotalStatus = h.findViewById(R.id.text_total_status);
        textRingPercent = h.findViewById(R.id.text_ring_percent);
        ringJournal = h.findViewById(R.id.ring_journal);
        cellProteinEaten = h.findViewById(R.id.cell_protein_eaten);
        cellProteinGoal = h.findViewById(R.id.cell_protein_goal);
        cellProteinLeft = h.findViewById(R.id.cell_protein_left);
        cellCarbsEaten = h.findViewById(R.id.cell_carbs_eaten);
        cellCarbsGoal = h.findViewById(R.id.cell_carbs_goal);
        cellCarbsLeft = h.findViewById(R.id.cell_carbs_left);
        cellFatEaten = h.findViewById(R.id.cell_fat_eaten);
        cellFatGoal = h.findViewById(R.id.cell_fat_goal);
        cellFatLeft = h.findViewById(R.id.cell_fat_left);
    }

    // =====================================================================
    //  Rafraîchissement (après chaque ajout / modification / suppression)
    // =====================================================================

    private void refresh() {
        // Barre de date
        if (DateUtils.isToday(dateKey)) textDayTitle.setText(R.string.today);
        else if (dateKey.equals(DateUtils.offsetFromToday(-1))) textDayTitle.setText(R.string.yesterday);
        else if (dateKey.equals(DateUtils.offsetFromToday(1))) textDayTitle.setText(R.string.tomorrow);
        else textDayTitle.setText(DateUtils.formatShort(dateKey));
        textDayDate.setText(DateUtils.formatLong(dateKey));

        // Totaux du jour
        NutritionGoal goal = profiles.getProfile().getNutritionGoal();
        NutritionTotals t = nutrition.getTotals(dateKey);
        double remaining = goal.getCalories() - t.getCalories();
        float fraction = NutritionCalculator.progress(t.getCalories(), goal.getCalories());

        textTotalKcal.setText(FormatUtils.kcal(t.getCalories()));
        textTotalGoal.setText(getString(R.string.journal_of_goal, FormatUtils.kcal(goal.getCalories())));
        textRingPercent.setText(getString(R.string.percent_format, Math.round(fraction * 100)));
        ringJournal.setProgress(fraction, true);
        boolean over = remaining < 0;
        textTotalStatus.setText(over
                ? getString(R.string.journal_over, FormatUtils.kcal(-remaining))
                : getString(R.string.journal_remaining, FormatUtils.kcal(remaining)));
        textTotalStatus.setTextColor(getColor(over ? R.color.danger : R.color.primary_dark));
        textTotalStatus.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                getColor(over ? R.color.danger_soft : R.color.primary_soft)));

        bindCells(cellProteinEaten, cellProteinGoal, cellProteinLeft, t.getProtein(), goal.getProteinGrams());
        bindCells(cellCarbsEaten, cellCarbsGoal, cellCarbsLeft, t.getCarbs(), goal.getCarbsGrams());
        bindCells(cellFatEaten, cellFatGoal, cellFatLeft, t.getFat(), goal.getFatGrams());

        // Liste des repas (ArrayAdapter)
        adapter.clear();
        adapter.addAll(JournalAdapter.buildRows(nutrition.getMeals(dateKey)));
        adapter.notifyDataSetChanged();

        scrollToHighlight();
    }

    private void bindCells(TextView eaten, TextView goal, TextView left, double value, int target) {
        eaten.setText(FormatUtils.grams(value));
        goal.setText(FormatUtils.grams(target));
        double rest = target - value;
        left.setText(rest >= 0 ? FormatUtils.grams(rest) : "+" + FormatUtils.grams(-rest));
        left.setTextColor(getColor(rest >= 0 ? R.color.text_primary : R.color.danger));
    }

    /** Fait défiler la liste jusqu'à l'aliment qui vient d'être ajouté. */
    private void scrollToHighlight() {
        if (highlightEntryId < 0) return;
        for (int i = 0; i < adapter.getCount(); i++) {
            JournalAdapter.Row row = adapter.getItem(i);
            if (row != null && row.getEntry() != null && row.getEntry().getId() == highlightEntryId) {
                final int position = i + list.getHeaderViewsCount();
                list.post(() -> list.smoothScrollToPositionFromTop(position, 200));
                break;
            }
        }
        highlightEntryId = -1;
    }

    private void changeDate(String newKey) {
        dateKey = newKey;
        list.scheduleLayoutAnimation();
        refresh();
    }

    /** DatePickerDialog : sélection de la date du journal. */
    private void showDatePicker() {
        Calendar c = DateUtils.toCalendar(dateKey);
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, day) -> changeDate(DateUtils.keyOf(year, month, day)),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    // =====================================================================
    //  Actions de la liste (JournalAdapter.Listener)
    // =====================================================================

    @Override
    public void onAddToMeal(MealType mealType) {
        Intent intent = new Intent(this, AddFoodActivity.class);
        MealType meal = mealType != null ? mealType
                : MealType.suggestForHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY));
        intent.putExtra(Constants.EXTRA_MEAL_TYPE, meal.name());
        intent.putExtra(Constants.EXTRA_DATE, dateKey);
        startActivity(intent);
    }

    @Override
    public void onEntryClick(FoodEntry entry) {
        openEditor(entry);
    }

    private void openEditor(FoodEntry entry) {
        Intent intent = new Intent(this, FoodDetailActivity.class);
        intent.putExtra(Constants.EXTRA_ENTRY_ID, entry.getId());
        startActivity(intent);
    }

    /** PopupMenu associé au bouton "⋮" d'un aliment. */
    @Override
    public void onEntryMore(View anchor, FoodEntry entry) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenuInflater().inflate(R.menu.popup_entry, popup.getMenu());
        final boolean isToday = DateUtils.isToday(dateKey);
        popup.getMenu().findItem(R.id.popup_duplicate).setTitle(
                isToday ? R.string.popup_duplicate_tomorrow : R.string.popup_duplicate_today);
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.popup_edit) {
                openEditor(entry);
            } else if (id == R.id.popup_duplicate) {
                String target = isToday ? DateUtils.offsetFromToday(1) : DateUtils.todayKey();
                nutrition.duplicateEntry(entry.getId(), target);
                Toast.makeText(this, getString(R.string.entry_copied,
                        DateUtils.formatLong(target)), Toast.LENGTH_SHORT).show();
                refresh();
            } else if (id == R.id.popup_delete) {
                confirmDelete(entry);
            }
            return true;
        });
        popup.show();
    }

    /** AlertDialog de confirmation avant la suppression. */
    private void confirmDelete(FoodEntry entry) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message,
                        entry.getFood().getName(), FormatUtils.grams(entry.getGrams())))
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.dialog_delete_confirm, (d, w) -> {
                    nutrition.deleteEntry(entry.getId());
                    Toast.makeText(this, getString(R.string.entry_deleted,
                            entry.getFood().getName()), Toast.LENGTH_SHORT).show();
                    refresh();
                })
                .show();
    }

    // =====================================================================
    //  Options Menu spécifique : calendrier et "aujourd'hui"
    // =====================================================================

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_journal, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_calendar) {
            showDatePicker();
            return true;
        } else if (item.getItemId() == R.id.action_today) {
            changeDate(DateUtils.todayKey());
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDataReset() {
        refresh();
    }
}
