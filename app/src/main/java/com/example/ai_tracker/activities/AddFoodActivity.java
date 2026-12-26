/*
 * Projet : AI Calorie Tracker
 * Fichier : AddFoodActivity.java
 * Description : Recherche et choix d'un aliment.
 * Responsable : Maha Elhouta
 */
package com.example.ai_tracker.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;

import com.example.ai_tracker.R;
import com.example.ai_tracker.adapters.FoodAdapter;
import com.example.ai_tracker.managers.FoodDatabase;
import com.example.ai_tracker.models.Food;

import java.util.ArrayList;

/** Écran de recherche : on choisit un aliment dans la liste. */
public class AddFoodActivity extends BaseActivity {

    private EditText editSearch;
    private Spinner spinnerCategory;
    private FoodAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_food);
        selectTab(R.id.tab_add);

        editSearch = findViewById(R.id.edit_search);
        spinnerCategory = findViewById(R.id.spinner_category);

        adapter = new FoodAdapter(this, new ArrayList<>());
        ListView list = findViewById(R.id.list_foods);
        list.setAdapter(adapter);
        list.setEmptyView(findViewById(R.id.text_empty));
        list.setOnItemClickListener((parent, view, position, id) -> openDetail(adapter.getItem(position)));

        // La liste est filtrée à chaque lettre tapée...
        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) { filterFoods(); }
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
            @Override
            public void afterTextChanged(Editable text) { }
        });
        // ... et à chaque changement de catégorie
        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) { filterFoods(); }
            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    /** Garde seulement les aliments qui correspondent au texte et à la catégorie. */
    private void filterFoods() {
        String search = editSearch.getText().toString().trim().toLowerCase();
        String category = spinnerCategory.getSelectedItem().toString();
        boolean allCategories = spinnerCategory.getSelectedItemPosition() == 0;

        adapter.clear();
        for (Food food : FoodDatabase.getAll()) {
            boolean goodName = food.getName().toLowerCase().contains(search);
            boolean goodCategory = allCategories || food.getCategory().equals(category);
            if (goodName && goodCategory) {
                adapter.add(food);
            }
        }
    }

    /** Ouvre l'écran de détail en lui envoyant l'aliment choisi et la date. */
    private void openDetail(Food food) {
        Intent intent = new Intent(this, FoodDetailActivity.class);
        intent.putExtra(FoodDetailActivity.EXTRA_FOOD_ID, food.getId());
        intent.putExtra(FoodDetailActivity.EXTRA_DATE, getIntent().getStringExtra(FoodDetailActivity.EXTRA_DATE));
        startActivity(intent);
    }
}
