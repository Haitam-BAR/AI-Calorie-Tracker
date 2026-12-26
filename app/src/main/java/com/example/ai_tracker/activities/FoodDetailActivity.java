/*
 * Projet : AI Calorie Tracker
 * Fichier : FoodDetailActivity.java
 * Description : Quantité et repas : ajout ou modification.
 * Responsable : Maha Elhouta
 */
package com.example.ai_tracker.activities;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ai_tracker.R;
import com.example.ai_tracker.managers.FoodDatabase;
import com.example.ai_tracker.managers.JournalManager;
import com.example.ai_tracker.models.Food;
import com.example.ai_tracker.models.FoodEntry;

import java.time.LocalDate;

/** Écran de détail : on choisit la quantité et le repas. Sert à ajouter ET à modifier. */
public class FoodDetailActivity extends AppCompatActivity {

    // Noms des données reçues par l'Intent
    public static final String EXTRA_FOOD_ID = "foodId";
    public static final String EXTRA_DATE = "date";
    public static final String EXTRA_ENTRY_ID = "entryId";

    private JournalManager journal;
    private Food food;
    private FoodEntry entry;   // null si on ajoute, rempli si on modifie
    private EditText editGrams;
    private Spinner spinnerMeal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_detail);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);   // flèche retour

        journal = new JournalManager(this);
        food = FoodDatabase.getById(getIntent().getIntExtra(EXTRA_FOOD_ID, 1));
        entry = journal.getEntry(getIntent().getIntExtra(EXTRA_ENTRY_ID, -1));
        editGrams = findViewById(R.id.edit_grams);
        spinnerMeal = findViewById(R.id.spinner_meal);

        TextView emoji = findViewById(R.id.text_emoji);
        TextView name = findViewById(R.id.text_name);
        emoji.setText(food.getEmoji());
        name.setText(food.getName());

        // Les valeurs sont recalculées à chaque changement de la quantité
        editGrams.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) { showNutrition(); }
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
            @Override
            public void afterTextChanged(Editable text) { }
        });

        Button buttonSave = findViewById(R.id.button_save);
        buttonSave.setOnClickListener(v -> save());

        if (entry == null) {   // ajout : portion normale et repas selon l'heure
            editGrams.setText(String.valueOf(food.getServingGrams()));
            spinnerMeal.setSelection(FoodEntry.getMealForNow());
        } else {               // modification : valeurs déjà enregistrées
            editGrams.setText(String.valueOf(entry.getGrams()));
            spinnerMeal.setSelection(entry.getMeal());
            buttonSave.setText(R.string.save_changes);
        }
    }

    /** Lit la quantité tapée (0 si le champ est vide). */
    private int readGrams() {
        String text = editGrams.getText().toString();
        return text.isEmpty() ? 0 : Integer.parseInt(text);
    }

    private void showNutrition() {
        int grams = readGrams();
        TextView calories = findViewById(R.id.text_calories);
        TextView protein = findViewById(R.id.text_protein);
        TextView carbs = findViewById(R.id.text_carbs);
        TextView fat = findViewById(R.id.text_fat);
        calories.setText(getString(R.string.kcal, food.getCalories(grams)));
        protein.setText(getString(R.string.grams, food.getProtein(grams)));
        carbs.setText(getString(R.string.grams, food.getCarbs(grams)));
        fat.setText(getString(R.string.grams, food.getFat(grams)));
    }

    private void save() {
        int grams = readGrams();
        if (grams < 1 || grams > 2000) {
            editGrams.setError(getString(R.string.error_grams));
            return;
        }
        int meal = spinnerMeal.getSelectedItemPosition();
        if (entry == null) {
            String date = getIntent().getStringExtra(EXTRA_DATE);
            if (date == null) date = LocalDate.now().toString();
            journal.add(food.getId(), date, meal, grams);
        } else {
            journal.update(entry.getId(), meal, grams);
        }
        Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show();
        finish();   // retour à l'écran précédent
    }

    /** Flèche retour de la barre du haut. */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
