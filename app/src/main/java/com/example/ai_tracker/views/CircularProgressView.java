/*
 * Projet : AI Calorie Tracker
 * Fichier : CircularProgressView.java
 * Description : Anneau de progression animé (calories consommées / objectif).
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.views;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.Nullable;

import com.example.ai_tracker.R;

/**
 * Vue personnalisée déclarée dans les layouts XML (app:cpv_* pour la configurer).
 * Dessine une piste circulaire et un arc de progression à extrémités arrondies.
 * Au-delà de 100 %, l'arc prend la couleur de dépassement (rouge).
 */
public class CircularProgressView extends View {

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();

    private int progressColor;
    private int overColor;
    private float progress;          // valeur cible (0..n)
    private float displayedProgress; // valeur animée
    private ValueAnimator animator;

    public CircularProgressView(Context context) {
        this(context, null);
    }

    public CircularProgressView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        float density = getResources().getDisplayMetrics().density;
        float stroke = 12 * density;
        int trackColor = 0x33FFFFFF;
        progressColor = 0xFFFFFFFF;
        overColor = 0xFFFFB4A8;

        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.CircularProgressView);
            stroke = a.getDimension(R.styleable.CircularProgressView_cpv_strokeWidth, stroke);
            trackColor = a.getColor(R.styleable.CircularProgressView_cpv_trackColor, trackColor);
            progressColor = a.getColor(R.styleable.CircularProgressView_cpv_progressColor, progressColor);
            overColor = a.getColor(R.styleable.CircularProgressView_cpv_overColor, overColor);
            a.recycle();
        }

        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(stroke);
        trackPaint.setColor(trackColor);

        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setStrokeWidth(stroke);
        progressPaint.setStrokeCap(Paint.Cap.ROUND);
        progressPaint.setColor(progressColor);
    }

    /**
     * @param value   fraction de l'objectif (1 = 100 %)
     * @param animate true pour animer le remplissage
     */
    public void setProgress(float value, boolean animate) {
        progress = Math.max(0f, value);
        if (animator != null) animator.cancel();
        if (!animate) {
            displayedProgress = progress;
            invalidate();
            return;
        }
        animator = ValueAnimator.ofFloat(0f, progress);
        animator.setDuration(1100);
        animator.setInterpolator(new DecelerateInterpolator(1.6f));
        animator.addUpdateListener(a -> {
            displayedProgress = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    public float getProgress() {
        return progress;
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator != null) animator.cancel();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float half = trackPaint.getStrokeWidth() / 2f;
        float size = Math.min(getWidth() - getPaddingLeft() - getPaddingRight(),
                getHeight() - getPaddingTop() - getPaddingBottom());
        float left = getPaddingLeft() + (getWidth() - getPaddingLeft() - getPaddingRight() - size) / 2f;
        float top = getPaddingTop() + (getHeight() - getPaddingTop() - getPaddingBottom() - size) / 2f;
        oval.set(left + half, top + half, left + size - half, top + size - half);

        canvas.drawArc(oval, 0, 360, false, trackPaint);

        boolean over = displayedProgress > 1f;
        progressPaint.setColor(over ? overColor : progressColor);
        float sweep = Math.min(displayedProgress, 1f) * 360f;
        if (sweep > 0.5f) {
            canvas.drawArc(oval, -90, sweep, false, progressPaint);
        }
    }
}
