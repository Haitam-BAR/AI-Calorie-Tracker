/*
 * Projet : AI Calorie Tracker
 * Fichier : BaseActivity.java
 * Description : Barre d'onglets et menu communs à tous les écrans.
 * Responsable : Haitam Barchichou
 */
package com.example.ai_tracker.activities;

import android.content.Intent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ai_tracker.R;
import com.example.ai_tracker.managers.JournalManager;
import com.example.ai_tracker.managers.ReminderReceiver;
import com.example.ai_tracker.models.UserProfile;

/**
 * Classe mère des six écrans principaux.
 * Elle contient ce qui est commun : la barre d'onglets en bas et le menu en haut.
 */
public abstract class BaseActivity extends AppCompatActivity {

    /** Met en vert l'onglet de l'écran actuel. */
    protected void selectTab(int tabId) {
        findViewById(tabId).setSelected(true);
    }

    /** Appelée quand on touche un onglet (attribut android:onClick dans view_tabs.xml). */
    public void onTabClick(View tab) {
        int id = tab.getId();
        if (id == R.id.tab_home) openScreen(MainActivity.class);
        else if (id == R.id.tab_journal) openScreen(JournalActivity.class);
        else if (id == R.id.tab_add) openScreen(AddFoodActivity.class);
        else if (id == R.id.tab_scan) openScreen(ScannerActivity.class);
        else if (id == R.id.tab_stats) openScreen(StatisticsActivity.class);
        else if (id == R.id.tab_profile) openScreen(ProfileActivity.class);
    }

    /**
     * Ouvre un écran avec un Intent.
     * L'accueil reste toujours ouvert en dessous : le bouton Retour y ramène.
     */
    protected void openScreen(Class<?> screen) {
        if (screen == getClass()) return;              // on est déjà sur cet écran
        if (screen != MainActivity.class) {
            startActivity(new Intent(this, screen));
        }
        if (getClass() != MainActivity.class) {
            finish();                                  // on ferme l'écran actuel, sauf l'accueil
        }
    }

    // ----- Menu en haut à droite -----

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_settings) openScreen(ProfileActivity.class);
        else if (id == R.id.action_reset) confirmReset();
        else if (id == R.id.action_about) showAbout();
        else return super.onOptionsItemSelected(item);
        return true;
    }

    private void confirmReset() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.reset_title)
                .setMessage(R.string.reset_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.reset, (dialog, which) -> resetData())
                .show();
    }

    /** Remet les données de départ puis redémarre sur l'accueil. */
    private void resetData() {
        new JournalManager(this).reset();
        new UserProfile(this).reset();
        ReminderReceiver.cancel(this);
        finishAffinity();
        startActivity(new Intent(this, MainActivity.class));
    }

    private void showAbout() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.app_name)
                .setMessage(R.string.about_message)
                .setPositiveButton(R.string.ok, null)
                .show();
    }
}
