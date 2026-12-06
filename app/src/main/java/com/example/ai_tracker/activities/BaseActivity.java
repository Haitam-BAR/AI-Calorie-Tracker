/*
 * Projet : AI Calorie Tracker
 * Fichier : BaseActivity.java
 * Description : Activité de base : Toolbar, barre de navigation à 6 onglets, Options Menu et dialogues communs.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.activities;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.example.ai_tracker.R;
import com.example.ai_tracker.managers.FoodDatabase;
import com.example.ai_tracker.managers.NutritionManager;
import com.example.ai_tracker.managers.ProfileManager;
import com.example.ai_tracker.managers.ReminderManager;
import com.example.ai_tracker.models.MealType;
import com.example.ai_tracker.utils.Constants;
import com.example.ai_tracker.utils.UiUtils;

/**
 * Comportements partagés par tous les écrans :
 *  - Toolbar utilisée comme ActionBar (titre + bouton retour) ;
 *  - barre de navigation inférieure à six onglets (navigation par Intent) ;
 *  - Options Menu commun (Settings, Reset demo data, About) ;
 *  - gestion des marges système (edge-to-edge).
 */
public abstract class BaseActivity extends AppCompatActivity {

    /** Identifiants des six onglets, dans l'ordre d'affichage. */
    private static final int[] NAV_IDS = {
            R.id.nav_home, R.id.nav_journal, R.id.nav_add,
            R.id.nav_scanner, R.id.nav_stats, R.id.nav_profile
    };

    /** Activité ouverte par chaque onglet (même ordre que NAV_IDS). */
    private static final Class<?>[] NAV_TARGETS = {
            MainActivity.class, JournalActivity.class, AddFoodActivity.class,
            ScannerActivity.class, StatisticsActivity.class, ProfileActivity.class
    };

    protected NutritionManager nutrition;
    protected ProfileManager profiles;

    /** Onglet actif de l'écran (R.id.nav_xxx), ou 0 pour un écran secondaire. */
    protected abstract int getSelectedNavId();

    /**
     * À appeler juste après setContentView().
     *
     * @param titleRes titre affiché dans la Toolbar
     * @param showBack affiche la flèche de retour (écrans secondaires)
     */
    protected void setupScreen(int titleRes, boolean showBack) {
        nutrition = NutritionManager.getInstance(this);
        profiles = ProfileManager.getInstance(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar bar = getSupportActionBar();
        if (bar != null) {
            bar.setTitle(titleRes);
            if (showBack) {
                bar.setDisplayHomeAsUpEnabled(true);
                bar.setHomeAsUpIndicator(R.drawable.ic_arrow_back);
            }
        }
        toolbar.setOverflowIcon(ContextCompat.getDrawable(this, R.drawable.ic_more));

        View bottomNav = findViewById(R.id.bottom_nav);
        if (bottomNav != null) setupBottomNav();

        View bottomBar = bottomNav != null ? bottomNav : getFixedBottomBar();
        UiUtils.applySystemInsets(this, findViewById(R.id.root), bottomBar, bottomNav != null);
    }

    /** Barre d'action fixe en bas d'un écran secondaire (null par défaut). */
    protected View getFixedBottomBar() {
        return null;
    }

    // =====================================================================
    //  Barre de navigation inférieure
    // =====================================================================

    private void setupBottomNav() {
        int selected = getSelectedNavId();
        int active = ContextCompat.getColor(this, R.color.primary_dark);
        for (int i = 0; i < NAV_IDS.length; i++) {
            View item = findViewById(NAV_IDS[i]);
            final Class<?> target = NAV_TARGETS[i];
            item.setOnClickListener(v -> navigateTo(target));

            if (NAV_IDS[i] == selected) {
                TextView label = findLabel(item);
                if (label != null) {
                    label.setTextColor(active);
                    label.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                }
                if (NAV_IDS[i] != R.id.nav_add) {
                    View pill = ((android.view.ViewGroup) item).getChildAt(0);
                    pill.setBackgroundResource(R.drawable.bg_nav_selected);
                    ImageView icon = (ImageView) ((android.view.ViewGroup) pill).getChildAt(0);
                    icon.setImageTintList(ColorStateList.valueOf(active));
                }
                item.setSelected(true);
            }
        }
    }

    private TextView findLabel(View item) {
        android.view.ViewGroup group = (android.view.ViewGroup) item;
        View last = group.getChildAt(group.getChildCount() - 1);
        return last instanceof TextView ? (TextView) last : null;
    }

    /**
     * Navigation entre onglets par Intent.
     * La pile reste toujours [Home, onglet courant] : le bouton retour d'un onglet
     * ramène donc au Dashboard, et le retour depuis le Dashboard quitte l'application.
     */
    @SuppressWarnings("deprecation")
    protected void navigateTo(Class<?> target) {
        navigateTo(target, null);
    }

    /** Variante avec un écran cible transmis par putExtra (ex : "settings"). */
    protected void navigateTo(Class<?> target, String openScreen) {
        if (getClass() == target) return;
        Intent intent = new Intent(this, target);
        if (openScreen != null) intent.putExtra(Constants.EXTRA_OPEN_SCREEN, openScreen);
        if (target == MainActivity.class) {
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        }
        if (target == AddFoodActivity.class) {
            intent.putExtra(Constants.EXTRA_MEAL_TYPE, MealType.suggestForHour(
                    java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)).name());
        }
        startActivity(intent);
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        if (!(this instanceof MainActivity)) finish();
    }

    /**
     * Après un ajout au journal : retour au Dashboard (pile nettoyée) qui ouvre
     * ensuite le journal sur la bonne date (données transmises par putExtra).
     */
    protected void openJournalAfterAdd(String dateKey, long entryId) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        intent.putExtra(Constants.EXTRA_OPEN_SCREEN, Constants.SCREEN_JOURNAL);
        intent.putExtra(Constants.EXTRA_DATE, dateKey);
        intent.putExtra(Constants.EXTRA_HIGHLIGHT_ENTRY, entryId);
        startActivity(intent);
        finish();
    }

    // =====================================================================
    //  Options Menu (Toolbar)
    // =====================================================================

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            getOnBackPressedDispatcher().onBackPressed();
            return true;
        } else if (id == R.id.action_settings) {
            onSettingsSelected();
            return true;
        } else if (id == R.id.action_reset) {
            confirmReset();
            return true;
        } else if (id == R.id.action_about) {
            showAbout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /** "Settings" ouvre l'écran Profile & Goals (redéfini par ProfileActivity). */
    protected void onSettingsSelected() {
        navigateTo(ProfileActivity.class, Constants.SCREEN_SETTINGS);
    }

    /** AlertDialog de confirmation avant réinitialisation des données. */
    private void confirmReset() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_reset_title)
                .setMessage(R.string.dialog_reset_message)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.dialog_reset_confirm, (d, w) -> {
                    nutrition.resetDemoData();
                    profiles.reset();
                    ReminderManager.cancel(this);
                    Toast.makeText(this, R.string.toast_reset_done, Toast.LENGTH_SHORT).show();
                    onDataReset();
                })
                .show();
    }

    /** AlertDialog d'information importante (mode démo du scanner). */
    private void showAbout() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_about_title)
                .setMessage(getString(R.string.dialog_about_message, FoodDatabase.size()))
                .setPositiveButton(R.string.dialog_ok, null)
                .show();
    }

    /** Appelé après une réinitialisation : l'écran doit se rafraîchir. */
    protected void onDataReset() {
        recreate();
    }
}
