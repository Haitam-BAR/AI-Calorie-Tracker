/*
 * Projet : AI Calorie Tracker
 * Fichier : DonutChartView.java
 * Description : Graphique en anneau de répartition des macronutriments.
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
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.ai_tracker.R;

/**
 * Anneau segmenté : chaque segment représente la part d'un macronutriment
 * dans l'énergie totale. Les segments sont séparés par un petit espace.
 */
public class DonutChartView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private final float stroke;

    private float[] values = new float[0];
    private int[] colors = new int[0];
    private float animationFraction = 1f;

    public DonutChartView(Context context) {
        this(context, null);
    }

    public DonutChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        stroke = 16 * getResources().getDisplayMetrics().density;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(stroke);
        paint.setStrokeCap(Paint.Cap.BUTT);
    }

    public void setData(float[] values, int[] colors) {
        this.values = values;
        this.colors = colors;
        ValueAnimator anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(1000);
        anim.setInterpolator(new DecelerateInterpolator(1.5f));
        anim.addUpdateListener(a -> {
            animationFraction = (float) a.getAnimatedValue();
            invalidate();
        });
        anim.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float size = Math.min(getWidth(), getHeight());
        float half = stroke / 2f;
        float l = (getWidth() - size) / 2f + half;
        float t = (getHeight() - size) / 2f + half;
        oval.set(l, t, l + size - stroke, t + size - stroke);

        float total = 0;
        for (float v : values) total += v;

        if (total <= 0) {
            paint.setColor(ContextCompat.getColor(getContext(), R.color.chart_track));
            canvas.drawArc(oval, 0, 360, false, paint);
            return;
        }

        float gap = 3f;
        float start = -90f;
        for (int i = 0; i < values.length; i++) {
            float sweep = values[i] / total * 360f * animationFraction;
            if (sweep <= 0) continue;
            paint.setColor(colors[i % colors.length]);
            float drawn = Math.max(0.5f, sweep - gap);
            canvas.drawArc(oval, start + gap / 2f, drawn, false, paint);
            start += sweep;
        }
    }
}
