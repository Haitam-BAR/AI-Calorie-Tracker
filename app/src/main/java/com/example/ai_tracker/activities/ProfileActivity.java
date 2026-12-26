/*
 * Projet : AI Calorie Tracker
 * Fichier : ProfileActivity.java
 * Description : Formulaire du profil.
 * Responsable : Nour Labriki
 */
package com.example.ai_tracker.activities;

import android.app.TimePickerDialog;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.ai_tracker.R;
import com.example.ai_tracker.managers.ReminderReceiver;
import com.example.ai_tracker.models.UserProfile;

/** Formulaire du profil : informations, objectif et rappel. */
public class ProfileActivity extends BaseActivity {

    private UserProfile profile;
    private EditText editName, editAge, editHeight, editWeight;
    private RadioGroup groupSex, groupGoal;
    private Spinner spinnerActivity;
    private CheckBox checkReminder;
    private Button buttonTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        selectTab(R.id.tab_profile);
        profile = new UserProfile(this);

        editName = findViewById(R.id.edit_name);
        editAge = findViewById(R.id.edit_age);
        editHeight = findViewById(R.id.edit_height);
        editWeight = findViewById(R.id.edit_weight);
        groupSex = findViewById(R.id.group_sex);
        groupGoal = findViewById(R.id.group_goal);
        spinnerActivity = findViewById(R.id.spinner_activity);
        checkReminder = findViewById(R.id.check_reminder);
        buttonTime = findViewById(R.id.button_time);

        buttonTime.setOnClickListener(v -> pickTime());
        findViewById(R.id.button_save).setOnClickListener(v -> saveProfile());

        showProfile();
    }

    /** Profil -> formulaire. */
    private void showProfile() {
        editName.setText(profile.name);
        editAge.setText(String.valueOf(profile.age));
        editHeight.setText(String.valueOf(profile.height));
        editWeight.setText(String.valueOf(profile.weight));
        groupSex.check(profile.female ? R.id.radio_female : R.id.radio_male);
        ((RadioButton) groupGoal.getChildAt(profile.goal)).setChecked(true);
        spinnerActivity.setSelection(profile.activity);
        checkReminder.setChecked(profile.reminderOn);
        showTime();
        showSummary();
    }

    /** Résumé en haut : IMC = poids / taille², et objectif du jour. */
    private void showSummary() {
        double meters = profile.height / 100.0;
        TextView textSummary = findViewById(R.id.text_summary);
        textSummary.setText(getString(R.string.profile_summary, profile.calorieGoal,
                profile.getProteinGoal(), profile.getCarbsGoal(), profile.getFatGoal(),
                profile.weight / (meters * meters)));
    }

    private void showTime() {
        buttonTime.setText(getString(R.string.reminder_time, profile.reminderHour, profile.reminderMinute));
    }

    /** Horloge : l'heure choisie est enregistrée tout de suite. */
    private void pickTime() {
        new TimePickerDialog(this, (picker, hour, minute) -> {
            profile.reminderHour = hour;
            profile.reminderMinute = minute;
            profile.save();
            updateReminder();
            showTime();
        }, profile.reminderHour, profile.reminderMinute, true).show();
    }

    /** Lit un nombre. Affiche une erreur et renvoie -1 s'il n'est pas entre min et max. */
    private int readNumber(EditText field, int min, int max) {
        try {
            int number = Integer.parseInt(field.getText().toString());
            if (number >= min && number <= max) return number;
        } catch (NumberFormatException e) {
            // champ vide : on affiche la même erreur
        }
        field.setError(getString(R.string.error_number, min, max));
        return -1;
    }

    /** Formulaire -> profil, puis enregistrement. */
    private void saveProfile() {
        String name = editName.getText().toString().trim();
        int age = readNumber(editAge, 13, 100);
        int height = readNumber(editHeight, 100, 250);
        int weight = readNumber(editWeight, 30, 300);
        if (name.isEmpty()) editName.setError(getString(R.string.error_name));
        if (name.isEmpty() || age < 0 || height < 0 || weight < 0) return;

        profile.name = name;
        profile.age = age;
        profile.height = height;
        profile.weight = weight;
        profile.female = groupSex.getCheckedRadioButtonId() == R.id.radio_female;
        profile.goal = groupGoal.indexOfChild(findViewById(groupGoal.getCheckedRadioButtonId()));
        profile.activity = spinnerActivity.getSelectedItemPosition();
        profile.reminderOn = checkReminder.isChecked();
        profile.calorieGoal = UserProfile.calculateCalories(profile.female, weight, height,
                profile.age, profile.activity, profile.goal);
        profile.save();
        updateReminder();
        showProfile();
        Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show();
    }

    private void updateReminder() {
        if (!profile.reminderOn) {
            ReminderReceiver.cancel(this);
            return;
        }
        if (Build.VERSION.SDK_INT >= 33) {   // Android 13+ : il faut demander la permission
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
        ReminderReceiver.schedule(this, profile.reminderHour, profile.reminderMinute);
    }
}
