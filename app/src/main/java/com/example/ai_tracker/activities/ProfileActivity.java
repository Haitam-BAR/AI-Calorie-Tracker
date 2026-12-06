/*
 * Projet : AI Calorie Tracker
 * Fichier : ProfileActivity.java
 * Description : Profil et objectifs : informations, poids, objectif, cibles nutritionnelles, rappels.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.activities;

import android.Manifest;
import android.app.TimePickerDialog;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.format.DateFormat;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.example.ai_tracker.R;
import com.example.ai_tracker.managers.ReminderManager;
import com.example.ai_tracker.models.ActivityLevel;
import com.example.ai_tracker.models.Gender;
import com.example.ai_tracker.models.GoalType;
import com.example.ai_tracker.models.NutritionGoal;
import com.example.ai_tracker.models.UserProfile;
import com.example.ai_tracker.utils.Constants;
import com.example.ai_tracker.utils.DateUtils;
import com.example.ai_tracker.utils.FormatUtils;
import com.example.ai_tracker.utils.NutritionCalculator;
import com.example.ai_tracker.utils.UiUtils;

/**
 * Formulaire du profil. Les modifications enregistrées sont persistées
 * (SharedPreferences) et modifient immédiatement le dashboard et les statistiques.
 */
public class ProfileActivity extends BaseActivity {

    private static final String STATE_REMINDER_H = "state_reminder_h";
    private static final String STATE_REMINDER_M = "state_reminder_m";

    private ScrollView scroll;
    private EditText editName, editAge, editHeight, editWeight, editTarget;
    private EditText editCalories, editProtein, editCarbs, editFat;
    private RadioGroup radioGender, radioGoal;
    private Spinner spinnerActivity;
    private CheckBox checkAuto, checkTips, checkReminder;
    private TextView textRecommended, textMacroCheck, textReminderTime;
    private TextView headerAvatar, headerName, headerSummary, headerGoal, headerBmi, headerWeightPath, headerWeightLeft;
    private ProgressBar headerWeightProgress;

    private int reminderHour, reminderMinute;
    /** Empêche les TextWatcher de réagir aux modifications faites par le code. */
    private boolean updatingForm;

    /** Demande de la permission de notification (Android 13+). */
    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (!granted) {
                    checkReminder.setChecked(false);
                    Toast.makeText(this, R.string.notification_permission_denied, Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        setupScreen(R.string.title_profile, false);

        bindViews();
        setupGoalOptions();
        setupActivitySpinner();

        UserProfile p = profiles.getProfile();
        if (savedInstanceState == null) {
            populate(p);
        } else {
            // Rotation : les champs se restaurent seuls ; on récupère l'heure du rappel
            reminderHour = savedInstanceState.getInt(STATE_REMINDER_H, p.getReminderHour());
            reminderMinute = savedInstanceState.getInt(STATE_REMINDER_M, p.getReminderMinute());
        }
        textReminderTime.setText(DateUtils.formatTime(reminderHour, reminderMinute));
        setupListeners();
        // Après restauration de l'état des vues (rotation), on resynchronise l'affichage
        scroll.post(() -> {
            setTargetsEnabled(!checkAuto.isChecked());
            updateDerivedViews();
        });

        // Ouvert via le menu "Settings" d'un autre écran : on affiche directement les préférences
        if (savedInstanceState == null
                && Constants.SCREEN_SETTINGS.equals(getIntent().getStringExtra(Constants.EXTRA_OPEN_SCREEN))) {
            onSettingsSelected();
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_REMINDER_H, reminderHour);
        outState.putInt(STATE_REMINDER_M, reminderMinute);
    }

    @Override
    protected int getSelectedNavId() {
        return R.id.nav_profile;
    }

    /** "Settings" depuis le profil : défilement vers les préférences. */
    @Override
    protected void onSettingsSelected() {
        scroll.post(() -> scroll.smoothScrollTo(0, ((View) checkTips.getParent()).getTop()));
    }

    private void bindViews() {
        scroll = findViewById(R.id.scroll);
        editName = findViewById(R.id.edit_name);
        editAge = findViewById(R.id.edit_age);
        editHeight = findViewById(R.id.edit_height);
        editWeight = findViewById(R.id.edit_weight);
        editTarget = findViewById(R.id.edit_target_weight);
        editCalories = findViewById(R.id.edit_calories);
        editProtein = findViewById(R.id.edit_protein);
        editCarbs = findViewById(R.id.edit_carbs);
        editFat = findViewById(R.id.edit_fat);
        radioGender = findViewById(R.id.radio_gender);
        radioGoal = findViewById(R.id.radio_goal);
        spinnerActivity = findViewById(R.id.spinner_activity);
        checkAuto = findViewById(R.id.check_auto);
        checkTips = findViewById(R.id.check_tips);
        checkReminder = findViewById(R.id.check_reminder);
        textRecommended = findViewById(R.id.text_recommended);
        textMacroCheck = findViewById(R.id.text_macro_check);
        textReminderTime = findViewById(R.id.text_reminder_time);
        headerAvatar = findViewById(R.id.profile_avatar);
        headerName = findViewById(R.id.profile_name);
        headerSummary = findViewById(R.id.profile_summary);
        headerGoal = findViewById(R.id.profile_goal_pill);
        headerBmi = findViewById(R.id.profile_bmi_pill);
        headerWeightPath = findViewById(R.id.profile_weight_path);
        headerWeightLeft = findViewById(R.id.profile_weight_left);
        headerWeightProgress = findViewById(R.id.profile_weight_progress);
    }

    /** RadioButtons d'objectif sur deux lignes : libellé + ajustement calorique. */
    private void setupGoalOptions() {
        setGoalText(R.id.radio_goal_loss, R.string.goal_weight_loss, R.string.goal_loss_desc);
        setGoalText(R.id.radio_goal_maintain, R.string.goal_maintain, R.string.goal_maintain_desc);
        setGoalText(R.id.radio_goal_gain, R.string.goal_weight_gain, R.string.goal_gain_desc);
    }

    private void setGoalText(int radioId, int titleRes, int descRes) {
        String title = getString(titleRes);
        String desc = getString(descRes);
        SpannableString text = new SpannableString(title + "\n" + desc);
        int start = title.length() + 1;
        text.setSpan(new RelativeSizeSpan(0.85f), start, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        text.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this, R.color.text_secondary)),
                start, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ((RadioButton) findViewById(radioId)).setText(text);
    }

    private void setupActivitySpinner() {
        ActivityLevel[] levels = ActivityLevel.values();
        String[] labels = new String[levels.length];
        for (int i = 0; i < levels.length; i++) labels[i] = getString(levels[i].getLabelRes());
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.item_spinner, labels);
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinnerActivity.setAdapter(adapter);
    }

    /** Remplit le formulaire à partir du profil enregistré. */
    private void populate(UserProfile p) {
        updatingForm = true;
        editName.setText(p.getName());
        editAge.setText(String.valueOf(p.getAge()));
        editHeight.setText(FormatUtils.plain(p.getHeightCm()));
        editWeight.setText(FormatUtils.plain(p.getWeightKg()));
        editTarget.setText(FormatUtils.plain(p.getTargetWeightKg()));
        radioGender.check(p.getGender() == Gender.MALE ? R.id.radio_male : R.id.radio_female);
        radioGoal.check(radioIdFor(p.getGoalType()));
        spinnerActivity.setSelection(p.getActivityLevel().ordinal());
        NutritionGoal g = p.getNutritionGoal();
        editCalories.setText(String.valueOf(g.getCalories()));
        editProtein.setText(String.valueOf(g.getProteinGrams()));
        editCarbs.setText(String.valueOf(g.getCarbsGrams()));
        editFat.setText(String.valueOf(g.getFatGrams()));
        checkAuto.setChecked(p.isAutoCalories());
        checkTips.setChecked(p.isShowTips());
        checkReminder.setChecked(p.isReminderEnabled());
        reminderHour = p.getReminderHour();
        reminderMinute = p.getReminderMinute();
        updatingForm = false;
    }

    private void setupListeners() {
        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                if (!updatingForm) updateDerivedViews();
            }
        };
        for (EditText e : new EditText[]{editName, editAge, editHeight, editWeight, editTarget,
                editCalories, editProtein, editCarbs, editFat}) {
            e.addTextChangedListener(watcher);
        }
        radioGender.setOnCheckedChangeListener((g, id) -> updateDerivedViews());
        radioGoal.setOnCheckedChangeListener((g, id) -> updateDerivedViews());
        spinnerActivity.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateDerivedViews();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        checkAuto.setOnCheckedChangeListener((b, checked) -> {
            setTargetsEnabled(!checked);
            updateDerivedViews();
        });
        findViewById(R.id.button_apply_recommended).setOnClickListener(v -> {
            NutritionGoal rec = recommendedFromForm();
            if (rec != null) fillTargets(rec);
        });
        checkReminder.setOnCheckedChangeListener((b, checked) -> {
            if (checked) ensureNotificationPermission();
        });
        findViewById(R.id.row_reminder_time).setOnClickListener(v -> showTimePicker());
        findViewById(R.id.button_save).setOnClickListener(v -> save());
    }

    // =====================================================================
    //  Calculs en direct
    // =====================================================================

    /** Objectif recommandé à partir des valeurs saisies (null si saisie incomplète). */
    private NutritionGoal recommendedFromForm() {
        double weight = FormatUtils.parse(editWeight.getText().toString(), -1);
        double height = FormatUtils.parse(editHeight.getText().toString(), -1);
        int age = (int) FormatUtils.parse(editAge.getText().toString(), -1);
        if (weight < 30 || height < 100 || age < 13) return null;
        int calories = NutritionCalculator.recommendedCalories(selectedGender(), weight, height, age,
                selectedActivity(), selectedGoal());
        return NutritionCalculator.macrosFor(calories, weight, selectedGoal());
    }

    /** Met à jour la carte d'en-tête, la recommandation et la vérification des macros. */
    private void updateDerivedViews() {
        NutritionGoal rec = recommendedFromForm();
        if (rec != null) {
            textRecommended.setText(getString(R.string.recommended_format, FormatUtils.kcal(rec.getCalories()),
                    String.valueOf(rec.getProteinGrams()), String.valueOf(rec.getCarbsGrams()),
                    String.valueOf(rec.getFatGrams())));
            if (checkAuto.isChecked()) fillTargets(rec);
        }
        // "Apply" n'a de sens qu'en mode manuel (en mode auto, les valeurs sont déjà appliquées)
        findViewById(R.id.button_apply_recommended)
                .setVisibility(checkAuto.isChecked() ? View.GONE : View.VISIBLE);

        int cal = (int) FormatUtils.parse(editCalories.getText().toString(), 0);
        double macroKcal = FormatUtils.parse(editProtein.getText().toString(), 0) * 4
                + FormatUtils.parse(editCarbs.getText().toString(), 0) * 4
                + FormatUtils.parse(editFat.getText().toString(), 0) * 9;
        textMacroCheck.setText(getString(R.string.macro_energy_check, FormatUtils.kcal(macroKcal), FormatUtils.kcal(cal)));
        boolean consistent = cal > 0 && Math.abs(macroKcal - cal) <= cal * 0.1;
        textMacroCheck.setTextColor(getColor(consistent ? R.color.text_secondary : R.color.accent_orange));

        updateHeader();
    }

    private void fillTargets(NutritionGoal g) {
        updatingForm = true;
        editCalories.setText(String.valueOf(g.getCalories()));
        editProtein.setText(String.valueOf(g.getProteinGrams()));
        editCarbs.setText(String.valueOf(g.getCarbsGrams()));
        editFat.setText(String.valueOf(g.getFatGrams()));
        updatingForm = false;
    }

    private void setTargetsEnabled(boolean enabled) {
        for (EditText e : new EditText[]{editCalories, editProtein, editCarbs, editFat}) {
            e.setEnabled(enabled);
            e.setAlpha(enabled ? 1f : 0.6f);
        }
    }

    /** Carte d'identité : nom, IMC, objectif et progression vers le poids cible. */
    private void updateHeader() {
        String name = editName.getText().toString().trim();
        UserProfile preview = new UserProfile(name, 0, Gender.FEMALE, 0, 0, 0, null, null, null);
        headerAvatar.setText(preview.getInitials());
        headerName.setText(name.isEmpty() ? "—" : name);

        int age = (int) FormatUtils.parse(editAge.getText().toString(), 0);
        double height = FormatUtils.parse(editHeight.getText().toString(), 0);
        double weight = FormatUtils.parse(editWeight.getText().toString(), 0);
        double target = FormatUtils.parse(editTarget.getText().toString(), 0);
        headerSummary.setText(getString(R.string.profile_summary, age,
                FormatUtils.number(height), FormatUtils.number(weight)));
        headerGoal.setText(selectedGoal().getLabelRes());

        // Arrondi à 0,1 AVANT la catégorie : l'affichage et la catégorie restent cohérents (25.0 → surpoids)
        double bmi = Math.round(NutritionCalculator.bmi(weight, height) * 10) / 10.0;
        headerBmi.setText(getString(R.string.bmi_label, String.format(java.util.Locale.US, "%.1f", bmi),
                getString(NutritionCalculator.bmiCategoryRes(bmi))));

        headerWeightPath.setText(getString(R.string.weight_path, FormatUtils.number(weight), FormatUtils.number(target)));
        double diff = Math.abs(weight - target);
        headerWeightLeft.setText(diff < 0.1 ? getString(R.string.weight_reached)
                : getString(R.string.weight_to_go, FormatUtils.number(diff)));
        // Progression réelle depuis le poids de départ de l'objectif
        double start = startWeightFor(weight, target, selectedGoal());
        float progress = NutritionCalculator.weightProgress(start, weight, target);
        headerWeightProgress.setProgress((int) Math.max(4, progress * 100));
    }

    // =====================================================================
    //  Rappel : TimePickerDialog + permission de notification
    // =====================================================================

    private void showTimePicker() {
        new TimePickerDialog(this, (view, hour, minute) -> {
            reminderHour = hour;
            reminderMinute = minute;
            textReminderTime.setText(DateUtils.formatTime(hour, minute));
            if (!checkReminder.isChecked()) checkReminder.setChecked(true);
        }, reminderHour, reminderMinute, DateFormat.is24HourFormat(this)).show();
    }

    private void ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    // =====================================================================
    //  Lecture du formulaire et enregistrement
    // =====================================================================

    private Gender selectedGender() {
        return radioGender.getCheckedRadioButtonId() == R.id.radio_male ? Gender.MALE : Gender.FEMALE;
    }

    private GoalType selectedGoal() {
        int id = radioGoal.getCheckedRadioButtonId();
        if (id == R.id.radio_goal_maintain) return GoalType.MAINTAIN;
        if (id == R.id.radio_goal_gain) return GoalType.WEIGHT_GAIN;
        return GoalType.WEIGHT_LOSS;
    }

    private ActivityLevel selectedActivity() {
        int pos = spinnerActivity.getSelectedItemPosition();
        ActivityLevel[] levels = ActivityLevel.values();
        return pos >= 0 && pos < levels.length ? levels[pos] : ActivityLevel.MODERATE;
    }

    private int radioIdFor(GoalType goal) {
        if (goal == GoalType.MAINTAIN) return R.id.radio_goal_maintain;
        if (goal == GoalType.WEIGHT_GAIN) return R.id.radio_goal_gain;
        return R.id.radio_goal_loss;
    }

    /** Lit un nombre et signale l'erreur directement sur le champ (setError). */
    private double readNumber(EditText field, double min, double max) {
        String raw = field.getText().toString().trim();
        if (raw.isEmpty()) {
            field.setError(getString(R.string.error_required));
            return Double.NaN;
        }
        double value = FormatUtils.parse(raw, Double.NaN);
        if (Double.isNaN(value) || value < min || value > max) {
            field.setError(getString(R.string.error_range));
            return Double.NaN;
        }
        return value;
    }

    /**
     * Poids de départ de l'objectif : conservé tant que la cible et le type d'objectif ne changent pas.
     * Si l'utilisateur fixe un nouvel objectif, ou s'éloigne au-delà du point de départ,
     * le départ devient le poids actuel.
     */
    private double startWeightFor(double weight, double target, GoalType goal) {
        UserProfile saved = profiles.getProfile();
        double start = saved.getStartWeightKg();
        boolean sameObjective = Math.abs(saved.getTargetWeightKg() - target) < 0.05
                && saved.getGoalType() == goal;
        if (!sameObjective) return weight;
        boolean losing = start > target;
        if (losing ? weight > start : weight < start) return weight;
        return start;
    }

    private void save() {
        String name = editName.getText().toString().trim();
        boolean ok = true;
        if (name.isEmpty()) {
            editName.setError(getString(R.string.error_required));
            ok = false;
        }
        double age = readNumber(editAge, 13, 100);
        double height = readNumber(editHeight, 100, 250);
        double weight = readNumber(editWeight, 30, 300);
        double target = readNumber(editTarget, 30, 300);
        double calories = readNumber(editCalories, 1000, 6000);
        double protein = readNumber(editProtein, 0, 500);
        double carbs = readNumber(editCarbs, 0, 1000);
        double fat = readNumber(editFat, 0, 400);
        for (double v : new double[]{age, height, weight, target, calories, protein, carbs, fat}) {
            if (Double.isNaN(v)) ok = false;
        }
        if (!ok) {
            Toast.makeText(this, R.string.toast_fix_errors, Toast.LENGTH_SHORT).show();
            return;
        }

        UserProfile p = new UserProfile(name, (int) age, selectedGender(), height, weight, target,
                selectedActivity(), selectedGoal(),
                new NutritionGoal((int) calories, (int) protein, (int) carbs, (int) fat));
        p.setStartWeightKg(startWeightFor(weight, target, selectedGoal()));
        p.setAutoCalories(checkAuto.isChecked());
        p.setShowTips(checkTips.isChecked());
        p.setReminderEnabled(checkReminder.isChecked());
        p.setReminderHour(reminderHour);
        p.setReminderMinute(reminderMinute);
        profiles.save(p);

        if (p.isReminderEnabled()) {
            ReminderManager.schedule(this, reminderHour, reminderMinute);
            Toast.makeText(this, getString(R.string.reminder_scheduled,
                    DateUtils.formatTime(reminderHour, reminderMinute)), Toast.LENGTH_SHORT).show();
        } else {
            ReminderManager.cancel(this);
        }
        UiUtils.hideKeyboard(this);
        Toast.makeText(this, R.string.toast_profile_saved, Toast.LENGTH_SHORT).show();
        updateDerivedViews();
    }

    @Override
    protected void onDataReset() {
        populate(profiles.getProfile());
        textReminderTime.setText(DateUtils.formatTime(reminderHour, reminderMinute));
        setTargetsEnabled(!checkAuto.isChecked());
        updateDerivedViews();
    }
}
