/*
 * Projet : AI Calorie Tracker
 * Fichier : JournalActivity.java
 * Description : Journal du jour choisi.
 * Responsable : Maha Elhouta
 */
package com.example.ai_tracker.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.PopupMenu;

import com.example.ai_tracker.R;
import com.example.ai_tracker.adapters.EntryAdapter;
import com.example.ai_tracker.managers.JournalManager;
import com.example.ai_tracker.models.DayTotals;
import com.example.ai_tracker.models.FoodEntry;
import com.example.ai_tracker.models.UserProfile;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

/** Journal : liste des aliments mangés pendant le jour choisi. */
public class JournalActivity extends BaseActivity {

    private JournalManager journal;
    private EntryAdapter adapter;
    private LocalDate date = LocalDate.now();   // jour affiché

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_journal);
        selectTab(R.id.tab_journal);

        journal = new JournalManager(this);
        adapter = new EntryAdapter(this, new ArrayList<>());
        ListView list = findViewById(R.id.list_entries);
        list.setAdapter(adapter);
        list.setEmptyView(findViewById(R.id.text_empty));
        list.setOnItemClickListener((parent, view, position, id) -> showEntryMenu(view, adapter.getItem(position)));

        findViewById(R.id.button_previous).setOnClickListener(v -> changeDate(date.minusDays(1)));
        findViewById(R.id.button_next).setOnClickListener(v -> changeDate(date.plusDays(1)));
        findViewById(R.id.text_date).setOnClickListener(v -> pickDate());
        findViewById(R.id.button_add).setOnClickListener(v -> addFood());
    }

    @Override
    protected void onResume() {
        super.onResume();
        showDay();
    }

    private void changeDate(LocalDate newDate) {
        date = newDate;
        showDay();
    }

    /** Calendrier. Attention : Android compte les mois de 0 à 11, LocalDate de 1 à 12. */
    private void pickDate() {
        new DatePickerDialog(this,
                (picker, year, month, day) -> changeDate(LocalDate.of(year, month + 1, day)),
                date.getYear(), date.getMonthValue() - 1, date.getDayOfMonth()).show();
    }

    /** Affiche la date, le total et la liste du jour. */
    private void showDay() {
        TextView textDate = findViewById(R.id.text_date);
        TextView textTotal = findViewById(R.id.text_total);
        TextView textMacros = findViewById(R.id.text_macros);
        DayTotals totals = journal.getTotals(date.toString());
        int goal = new UserProfile(this).calorieGoal;

        textDate.setText(date.format(DateTimeFormatter.ofPattern("EEE d MMMM yyyy", Locale.ENGLISH)));
        textTotal.setText(getString(R.string.kcal_of_goal, totals.calories, goal));
        textMacros.setText(getString(R.string.macros, totals.protein, totals.carbs, totals.fat));

        adapter.clear();
        adapter.addAll(journal.getEntries(date.toString()));
    }

    /** Ouvre Add Food pour le jour affiché. */
    private void addFood() {
        Intent intent = new Intent(this, AddFoodActivity.class);
        intent.putExtra(FoodDetailActivity.EXTRA_DATE, date.toString());
        startActivity(intent);
        finish();
    }

    /** Petit menu affiché quand on touche un aliment. */
    private void showEntryMenu(View row, FoodEntry entry) {
        PopupMenu popup = new PopupMenu(this, row, Gravity.END);
        popup.inflate(R.menu.popup_entry);
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_edit) editEntry(entry);
            else confirmDelete(entry);
            return true;
        });
        popup.show();
    }

    private void editEntry(FoodEntry entry) {
        Intent intent = new Intent(this, FoodDetailActivity.class);
        intent.putExtra(FoodDetailActivity.EXTRA_FOOD_ID, entry.getFood().getId());
        intent.putExtra(FoodDetailActivity.EXTRA_ENTRY_ID, entry.getId());
        startActivity(intent);
    }

    private void confirmDelete(FoodEntry entry) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(entry.getFood().getName())
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    journal.delete(entry.getId());
                    showDay();
                })
                .show();
    }
}
