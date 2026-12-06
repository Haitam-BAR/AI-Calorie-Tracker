/*
 * Projet : AI Calorie Tracker
 * Fichier : UiUtils.java
 * Description : Utilitaires d'interface : gestion des marges système (edge-to-edge), conversions dp.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.utils;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ProgressBar;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.example.ai_tracker.R;

/** Fonctions d'aide pour l'interface. */
public final class UiUtils {

    private UiUtils() { }

    public static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    /**
     * Android 15+ impose l'affichage "edge-to-edge" : le contenu passe sous les
     * barres système. On ajoute donc des marges internes égales aux barres système
     * (et au clavier) pour que rien ne soit masqué.
     *
     * @param root      vue racine de l'écran
     * @param bottomBar barre inférieure de l'app (peut être null)
     */
    public static void applySystemInsets(Activity activity, View root, View bottomBar) {
        applySystemInsets(activity, root, bottomBar, true);
    }

    /**
     * @param hideBarWithKeyboard true : la barre inférieure est masquée quand le clavier est ouvert
     *                            (barre de navigation) ; false : elle reste au-dessus du clavier
     *                            (bouton d'action principal).
     */
    public static void applySystemInsets(Activity activity, View root, View bottomBar,
                                         boolean hideBarWithKeyboard) {
        WindowCompat.setDecorFitsSystemWindows(activity.getWindow(), false);
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(activity.getWindow(), root);
        controller.setAppearanceLightStatusBars(true);
        controller.setAppearanceLightNavigationBars(true);

        final int barPaddingBottom = bottomBar != null ? bottomBar.getPaddingBottom() : 0;
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            boolean imeVisible = ime.bottom > 0;
            int rootBottom;
            if (bottomBar != null) {
                // Clavier ouvert : on remonte tout le contenu ; sinon la barre absorbe la marge.
                rootBottom = imeVisible ? ime.bottom : 0;
                if (hideBarWithKeyboard) {
                    bottomBar.setVisibility(imeVisible ? View.GONE : View.VISIBLE);
                }
                bottomBar.setPadding(bottomBar.getPaddingLeft(), bottomBar.getPaddingTop(),
                        bottomBar.getPaddingRight(), barPaddingBottom + (imeVisible ? 0 : bars.bottom));
            } else {
                rootBottom = Math.max(bars.bottom, ime.bottom);
            }
            v.setPadding(bars.left, bars.top, bars.right, rootBottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    /** Barre de progression : bascule en rouge en cas de dépassement. */
    public static void setMacroProgress(ProgressBar bar, double consumed, double goal, int normalColorRes) {
        float fraction = NutritionCalculator.progress(consumed, goal);
        bar.setMax(1000);
        bar.setProgress((int) Math.min(1000, fraction * 1000));
        int color = fraction > NutritionCalculator.GOAL_MAX_RATIO ? R.color.danger : normalColorRes;
        bar.setProgressTintList(ColorStateList.valueOf(ContextCompat.getColor(bar.getContext(), color)));
    }

    public static void tintBackground(View view, int colorRes) {
        view.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(view.getContext(), colorRes)));
    }

    public static void hideKeyboard(Activity activity) {
        View focus = activity.getCurrentFocus();
        if (focus != null) {
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
            focus.clearFocus();
        }
    }
}
