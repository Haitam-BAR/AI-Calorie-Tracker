/*
 * Projet : AI Calorie Tracker
 * Fichier : StatisticsActivity.java
 * Description : Statistiques des 7 derniers jours.
 * Responsable : Nour Labriki
 */
package com.example.ai_tracker.activities;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TableLayout;
import android.widget.TextView;

import com.example.ai_tracker.R;
import com.example.ai_tracker.managers.JournalManager;
import com.example.ai_tracker.models.DayTotals;
import com.example.ai_tracker.models.UserProfile;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Statistiques des 7 derniers jours, calculées à partir du journal. */
public class StatisticsActivity extends BaseActivity {

    private TableLayout tableDays;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);
        selectTab(R.id.tab_stats);
        tableDays = findViewById(R.id.table_days);
        showStatistics();
    }

    /** Parcourt les 7 derniers jours et additionne les totaux. */
    private void showStatistics() {
        JournalManager journal = new JournalManager(this);
        int goal = new UserProfile(this).calorieGoal;
        int calories = 0, daysLogged = 0, daysReached = 0;

        for (int i = 6; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            DayTotals totals = journal.getTotals(day.toString());
            addDayRow(day, totals, goal);

            if (totals.calories > 0) daysLogged++;
            if (totals.isGoalReached(goal)) daysReached++;
            calories += totals.calories;
        }

        int average = daysLogged == 0 ? 0 : calories / daysLogged;   // évite la division par zéro
        TextView textAverage = findViewById(R.id.text_average);
        TextView textReached = findViewById(R.id.text_reached);
        textAverage.setText(getString(R.string.kcal, average));
        textReached.setText(getString(R.string.days_reached, daysReached));
    }

    /** Ajoute une ligne au tableau : jour, barre, calories. */
    private void addDayRow(LocalDate day, DayTotals totals, int goal) {
        View row = getLayoutInflater().inflate(R.layout.item_day, tableDays, false);
        TextView textDay = row.findViewById(R.id.text_day);
        TextView textCalories = row.findViewById(R.id.text_calories);
        ProgressBar bar = row.findViewById(R.id.progress_day);

        textDay.setText(day.format(DateTimeFormatter.ofPattern("EEE d", Locale.ENGLISH)));
        textCalories.setText(getString(R.string.kcal, totals.calories));
        bar.setMax(goal);
        bar.setProgress(totals.calories);

        // Vert si l'objectif est atteint, orange sinon
        int color = totals.isGoalReached(goal) ? R.color.primary : R.color.orange;
        bar.setProgressTintList(ColorStateList.valueOf(getColor(color)));
        tableDays.addView(row);
    }
}
