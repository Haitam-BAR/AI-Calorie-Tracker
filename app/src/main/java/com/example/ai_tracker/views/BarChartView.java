/*
 * Projet : AI Calorie Tracker
 * Fichier : BarChartView.java
 * Description : Graphique en barres des calories des 7 derniers jours avec ligne d'objectif.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.views;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.ai_tracker.R;
import com.example.ai_tracker.utils.FormatUtils;
import com.example.ai_tracker.utils.NutritionCalculator;

/**
 * Graphique en barres dessiné sur un Canvas, alimenté par les données réelles du journal.
 * Couleur des barres : vert = objectif atteint, rouge = dépassement,
 * vert clair = sous l'objectif. La barre "aujourd'hui" est mise en évidence.
 */
public class BarChartView extends View {

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint goalPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint goalLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path goalPath = new Path();
    private final float density;

    private float[] values = new float[0];
    private String[] labels = new String[0];
    private int goal;
    private int highlightIndex = -1;
    private float animationFraction = 1f;

    public BarChartView(Context context) {
        this(context, null);
    }

    public BarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;

        goalPaint.setStyle(Paint.Style.STROKE);
        goalPaint.setStrokeWidth(1.5f * density);
        goalPaint.setColor(ContextCompat.getColor(context, R.color.accent_orange));
        goalPaint.setPathEffect(new DashPathEffect(new float[]{6 * density, 5 * density}, 0));

        labelPaint.setTextSize(12 * density);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setColor(ContextCompat.getColor(context, R.color.text_secondary));

        valuePaint.setTextSize(10.5f * density);
        valuePaint.setTextAlign(Paint.Align.CENTER);
        valuePaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        valuePaint.setColor(ContextCompat.getColor(context, R.color.text_primary));

        goalLabelPaint.setTextSize(10.5f * density);
        goalLabelPaint.setTextAlign(Paint.Align.RIGHT);
        goalLabelPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        goalLabelPaint.setColor(ContextCompat.getColor(context, R.color.accent_orange));

        // Fond blanc des étiquettes de valeur : reste lisible au-dessus de la ligne d'objectif
        pillPaint.setColor(ContextCompat.getColor(context, R.color.surface));
    }

    /**
     * @param values         calories par jour
     * @param labels         libellé sous chaque barre
     * @param goal           objectif calorique (ligne pointillée)
     * @param highlightIndex index de la barre à mettre en évidence (aujourd'hui)
     */
    public void setData(float[] values, String[] labels, int goal, int highlightIndex) {
        this.values = values;
        this.labels = labels;
        this.goal = goal;
        this.highlightIndex = highlightIndex;
        ValueAnimator anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(900);
        anim.setInterpolator(new DecelerateInterpolator());
        anim.addUpdateListener(a -> {
            animationFraction = (float) a.getAnimatedValue();
            invalidate();
        });
        anim.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (values.length == 0) return;

        float labelArea = 24 * density;
        float topArea = 30 * density;   // réservé à la légende de l'objectif
        float chartTop = getPaddingTop() + topArea;
        float chartBottom = getHeight() - getPaddingBottom() - labelArea;
        float chartHeight = chartBottom - chartTop;
        float left = getPaddingLeft();
        float width = getWidth() - getPaddingLeft() - getPaddingRight();

        float max = goal;
        for (float v : values) max = Math.max(max, v);
        max *= 1.12f;
        if (max <= 0) max = 1;

        float slot = width / values.length;
        float barWidth = Math.min(slot * 0.5f, 30 * density);
        float radius = barWidth / 2f;
        float[] barTops = new float[values.length];

        // 1) Pistes, barres et libellés des jours
        for (int i = 0; i < values.length; i++) {
            float cx = left + slot * i + slot / 2f;
            float value = values[i];
            barTops[i] = -1;

            // Jour sans donnée : petite pastille grise pour garder le rythme visuel
            if (value <= 0) {
                barPaint.setColor(ContextCompat.getColor(getContext(), R.color.chart_track));
                rect.set(cx - barWidth / 2f, chartBottom - barWidth, cx + barWidth / 2f, chartBottom);
                canvas.drawRoundRect(rect, radius, radius, barPaint);
            }

            // Barre de valeur
            if (value > 0) {
                float h = chartHeight * (value / max) * animationFraction;
                h = Math.max(h, barWidth);
                int colorRes;
                if (NutritionCalculator.isOverGoal(value, goal)) colorRes = R.color.danger;
                else if (NutritionCalculator.isGoalAchieved(value, goal)) colorRes = R.color.primary;
                else colorRes = R.color.primary_light;
                barPaint.setColor(ContextCompat.getColor(getContext(), colorRes));
                rect.set(cx - barWidth / 2f, chartBottom - h, cx + barWidth / 2f, chartBottom);
                canvas.drawRoundRect(rect, radius, radius, barPaint);
                barTops[i] = chartBottom - h;
            }

            // Libellé du jour
            boolean highlighted = i == highlightIndex;
            labelPaint.setColor(ContextCompat.getColor(getContext(),
                    highlighted ? R.color.primary_dark : R.color.text_secondary));
            labelPaint.setTypeface(Typeface.create(highlighted ? "sans-serif-medium" : "sans-serif",
                    highlighted ? Typeface.BOLD : Typeface.NORMAL));
            if (i < labels.length) {
                canvas.drawText(labels[i], cx, getHeight() - getPaddingBottom() - 6 * density, labelPaint);
            }
        }

        // 2) Ligne d'objectif (sous les étiquettes de valeur)
        if (goal > 0) {
            float y = chartBottom - chartHeight * (goal / max);
            goalPath.reset();
            goalPath.moveTo(left, y);
            goalPath.lineTo(left + width, y);
            canvas.drawPath(goalPath, goalPaint);

            // Légende en haut à droite : "- - Goal 1,730"
            String goalText = getContext().getString(R.string.chart_goal_label, FormatUtils.kcal(goal));
            float legendY = getPaddingTop() + 14 * density;
            float textRight = left + width;
            float textWidth = goalLabelPaint.measureText(goalText);
            float dashEnd = textRight - textWidth - 6 * density;
            goalPath.reset();
            goalPath.moveTo(dashEnd - 18 * density, legendY - 4 * density);
            goalPath.lineTo(dashEnd, legendY - 4 * density);
            canvas.drawPath(goalPath, goalPaint);
            canvas.drawText(goalText, textRight, legendY, goalLabelPaint);
        }

        // 3) Étiquettes de valeur sur une pastille blanche, au-dessus de tout
        if (animationFraction > 0.95f) {
            Paint.FontMetrics fm = valuePaint.getFontMetrics();
            for (int i = 0; i < values.length; i++) {
                if (barTops[i] < 0) continue;
                float cx = left + slot * i + slot / 2f;
                String text = FormatUtils.kcal(values[i]);
                float baseline = barTops[i] - 7 * density;
                float halfW = valuePaint.measureText(text) / 2f + 4 * density;
                rect.set(cx - halfW, baseline + fm.ascent - 2 * density,
                        cx + halfW, baseline + fm.descent + 2 * density);
                canvas.drawRoundRect(rect, 6 * density, 6 * density, pillPaint);
                canvas.drawText(text, cx, baseline, valuePaint);
            }
        }
    }
}
