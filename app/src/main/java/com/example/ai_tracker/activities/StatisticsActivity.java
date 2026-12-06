/*
 * Projet : AI Calorie Tracker
 * Fichier : StatisticsActivity.java
 * Description : Statistiques sur 7 jours calculées à partir du journal (indicateurs, graphiques, historique).
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.activities;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TableLayout;
import android.widget.TextView;

import com.example.ai_tracker.R;
import com.example.ai_tracker.models.DailySummary;
import com.example.ai_tracker.models.NutritionGoal;
import com.example.ai_tracker.models.NutritionTotals;
import com.example.ai_tracker.utils.DateUtils;
import com.example.ai_tracker.utils.FormatUtils;
import com.example.ai_tracker.utils.NutritionCalculator;
import com.example.ai_tracker.utils.UiUtils;
import com.example.ai_tracker.views.BarChartView;
import com.example.ai_tracker.views.DonutChartView;

import java.util.List;

/**
 * Tableau de bord analytique. Aucune donnée décorative : tout est dérivé
 * des entrées du journal (NutritionManager) et des objectifs du profil.
 */
public class StatisticsActivity extends BaseActivity {

    private static final int PERIOD_DAYS = 7;

    private TextView textPeriod, textDonutValue;
    private BarChartView chartCalories;
    private DonutChartView chartMacros;
    private TableLayout tableHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);
        setupScreen(R.string.title_statistics, false);

        textPeriod = findViewById(R.id.text_period);
        textDonutValue = findViewById(R.id.text_donut_value);
        chartCalories = findViewById(R.id.chart_calories);
        chartMacros = findViewById(R.id.chart_macros);
        tableHistory = findViewById(R.id.table_history);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    @Override
    protected int getSelectedNavId() {
        return R.id.nav_stats;
    }

    private void refresh() {
        NutritionGoal goal = profiles.getProfile().getNutritionGoal();
        int calorieGoal = goal.getCalories();
        List<DailySummary> days = nutrition.getLastDays(PERIOD_DAYS, calorieGoal);

        // ---- Agrégats ----
        int loggedDays = 0, reached = 0;
        double sumKcal = 0, sumProtein = 0;
        NutritionTotals periodTotals = new NutritionTotals();
        float[] values = new float[days.size()];
        String[] labels = new String[days.size()];
        for (int i = 0; i < days.size(); i++) {
            DailySummary d = days.get(i);
            NutritionTotals t = d.getTotals();
            values[i] = (float) t.getCalories();
            labels[i] = DateUtils.formatDayName(d.getDateKey());
            if (d.hasData()) {
                loggedDays++;
                sumKcal += t.getCalories();
                sumProtein += t.getProtein();
                periodTotals.add(t);
                if (NutritionCalculator.isGoalAchieved(t.getCalories(), calorieGoal)) reached++;
            }
        }
        double avgKcal = loggedDays > 0 ? sumKcal / loggedDays : 0;
        double avgProtein = loggedDays > 0 ? sumProtein / loggedDays : 0;
        DailySummary today = days.get(days.size() - 1);
        double todayKcal = today.getTotals().getCalories();

        textPeriod.setText(getString(R.string.stats_period,
                DateUtils.formatShort(days.get(0).getDateKey()), DateUtils.formatShort(today.getDateKey())));

        // ---- Indicateurs clés ----
        bindKpi(R.id.kpi_average, R.drawable.ic_flame, R.color.accent_orange_soft, R.color.accent_orange,
                getString(R.string.stats_avg_calories),
                getString(R.string.kcal_unit_value, FormatUtils.kcal(avgKcal)),
                getString(R.string.stats_of_goal, Math.round(NutritionCalculator.progress(avgKcal, calorieGoal) * 100)));
        bindKpi(R.id.kpi_goals, R.drawable.ic_target, R.color.primary_soft, R.color.primary_dark,
                getString(R.string.stats_goals_reached),
                getString(R.string.stats_days_format, reached, PERIOD_DAYS),
                getString(R.string.stats_logged_days, loggedDays));
        bindKpi(R.id.kpi_today, R.drawable.ic_trend, R.color.meal_dinner_soft, R.color.meal_dinner,
                getString(R.string.stats_today),
                getString(R.string.kcal_unit_value, FormatUtils.kcal(todayKcal)),
                getString(R.string.stats_of_goal, Math.round(NutritionCalculator.progress(todayKcal, calorieGoal) * 100)));
        bindKpi(R.id.kpi_protein, R.drawable.ic_meal_lunch, R.color.macro_fat_soft, R.color.macro_fat,
                getString(R.string.stats_avg_protein),
                FormatUtils.grams(avgProtein),
                getString(R.string.stats_protein_goal, String.valueOf(goal.getProteinGrams())));

        // ---- Graphique en barres ----
        chartCalories.setData(values, labels, calorieGoal, days.size() - 1);

        // ---- Répartition des macronutriments (part de l'énergie) ----
        int[] split = NutritionCalculator.macroEnergySplit(periodTotals);
        chartMacros.setData(
                new float[]{(float) periodTotals.getProtein() * 4, (float) periodTotals.getCarbs() * 4,
                        (float) periodTotals.getFat() * 9},
                new int[]{getColor(R.color.macro_protein), getColor(R.color.macro_carbs), getColor(R.color.macro_fat)});
        textDonutValue.setText(FormatUtils.kcal(avgKcal));
        int divisor = Math.max(1, loggedDays);
        bindLegend(R.id.legend_protein, R.color.macro_protein, R.string.macro_protein,
                periodTotals.getProtein() / divisor, split[0]);
        bindLegend(R.id.legend_carbs, R.color.macro_carbs, R.string.macro_carbs,
                periodTotals.getCarbs() / divisor, split[1]);
        bindLegend(R.id.legend_fat, R.color.macro_fat, R.string.macro_fat,
                periodTotals.getFat() / divisor, split[2]);

        // ---- Historique (TableLayout) : du plus récent au plus ancien ----
        if (tableHistory.getChildCount() > 1) {
            tableHistory.removeViews(1, tableHistory.getChildCount() - 1);
        }
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = days.size() - 1; i >= 0; i--) {
            DailySummary d = days.get(i);
            View row = inflater.inflate(R.layout.item_history_row, tableHistory, false);
            bindHistoryRow(row, d, calorieGoal);
            tableHistory.addView(row);
        }
    }

    private void bindKpi(int includeId, int iconRes, int bgColorRes, int iconColorRes,
                         String label, String value, String sub) {
        View card = findViewById(includeId);
        UiUtils.tintBackground(card.findViewById(R.id.kpi_icon_bg), bgColorRes);
        ImageView icon = card.findViewById(R.id.kpi_icon);
        icon.setImageResource(iconRes);
        icon.setImageTintList(ColorStateList.valueOf(getColor(iconColorRes)));
        ((TextView) card.findViewById(R.id.kpi_label)).setText(label);
        ((TextView) card.findViewById(R.id.kpi_value)).setText(value);
        ((TextView) card.findViewById(R.id.kpi_sub)).setText(sub);
    }

    private void bindLegend(int includeId, int colorRes, int nameRes, double avgGrams, int percent) {
        View legend = findViewById(includeId);
        UiUtils.tintBackground(legend.findViewById(R.id.legend_dot), colorRes);
        ((TextView) legend.findViewById(R.id.legend_name)).setText(nameRes);
        ((TextView) legend.findViewById(R.id.legend_value)).setText(
                getString(R.string.macro_legend, FormatUtils.number(avgGrams), percent));
    }

    private void bindHistoryRow(View row, DailySummary d, int calorieGoal) {
        NutritionTotals t = d.getTotals();
        String dayLabel = DateUtils.isToday(d.getDateKey()) ? getString(R.string.today)
                : DateUtils.formatDayName(d.getDateKey()) + " "
                + DateUtils.toCalendar(d.getDateKey()).get(java.util.Calendar.DAY_OF_MONTH);
        ((TextView) row.findViewById(R.id.row_day)).setText(dayLabel);
        ((TextView) row.findViewById(R.id.row_kcal)).setText(d.hasData() ? FormatUtils.kcal(t.getCalories()) : "–");
        ((TextView) row.findViewById(R.id.row_protein)).setText(d.hasData() ? FormatUtils.number(t.getProtein()) : "–");
        ((TextView) row.findViewById(R.id.row_carbs)).setText(d.hasData() ? FormatUtils.number(t.getCarbs()) : "–");
        ((TextView) row.findViewById(R.id.row_fat)).setText(d.hasData() ? FormatUtils.number(t.getFat()) : "–");

        TextView status = row.findViewById(R.id.row_status);
        int textRes, colorRes, bgRes;
        if (!d.hasData()) {
            textRes = R.string.status_none; colorRes = R.color.text_tertiary; bgRes = R.color.surface_variant;
        } else if (NutritionCalculator.isGoalAchieved(t.getCalories(), calorieGoal)) {
            textRes = R.string.status_reached; colorRes = R.color.primary_dark; bgRes = R.color.primary_soft;
        } else if (NutritionCalculator.isOverGoal(t.getCalories(), calorieGoal)) {
            textRes = R.string.status_over; colorRes = R.color.danger; bgRes = R.color.danger_soft;
        } else {
            textRes = R.string.status_under; colorRes = R.color.accent_orange; bgRes = R.color.accent_orange_soft;
        }
        status.setText(textRes);
        status.setTextColor(getColor(colorRes));
        UiUtils.tintBackground(status, bgRes);
    }

    @Override
    protected void onDataReset() {
        refresh();
    }
}
