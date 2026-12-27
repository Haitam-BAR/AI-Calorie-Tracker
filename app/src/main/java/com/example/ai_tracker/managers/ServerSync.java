/*
 * Projet : AI Calorie Tracker
 * Fichier : ServerSync.java
 * Description : Communication avec le backend (API REST).
 * Responsable : Sassi Soundous
 */
package com.example.ai_tracker.managers;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Lifecycle;

import com.example.ai_tracker.models.FoodEntry;
import com.example.ai_tracker.models.UserProfile;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Relie l'application au serveur.
 * Le téléphone garde toujours sa propre sauvegarde : si le serveur est éteint,
 * l'application marche normalement et les changements sont envoyés plus tard.
 */
public class ServerSync {

    private static final String TAG = "ServerSync";

    // Vu de l'émulateur, le PC s'appelle 10.0.2.2. Sur un téléphone en USB : "adb reverse tcp:5080 tcp:5080".
    private static final String HOST = Build.HARDWARE.equals("ranchu") ? "10.0.2.2" : "localhost";
    private static final String PROFILES_URL = "http://" + HOST + ":5080/api/profiles";

    // Android interdit le réseau sur le thread de l'écran : on utilise un seul autre thread.
    private static final ExecutorService NETWORK = Executors.newSingleThreadExecutor();

    private final Context context;
    private final SharedPreferences prefs;   // profileId, changes (numéro du dernier changement), sent (dernier envoyé)

    public ServerSync(Context context) {
        this.context = context.getApplicationContext();
        prefs = context.getSharedPreferences("server", Context.MODE_PRIVATE);
    }

    /** Appelée après chaque enregistrement sur le téléphone. */
    public void dataChanged() {
        synchronized (ServerSync.class) {
            prefs.edit().putInt("changes", getChanges() + 1).apply();
        }
        NETWORK.execute(() -> {
            try {
                sendChanges();
            } catch (IOException | JSONException e) {
                Log.w(TAG, "Envoi remis à plus tard : " + e);
            }
        });
    }

    /** Envoie ce qui attend, puis relit le serveur et met l'écran à jour. */
    public void refresh(AppCompatActivity activity, Runnable showData) {
        NETWORK.execute(() -> {
            try {
                sendChanges();
                int changes = getChanges();
                JSONObject profile = new JSONObject(request("GET", profileUrl(), null));
                JSONArray journal = new JSONArray(request("GET", profileUrl() + "/entries", null));

                activity.runOnUiThread(() -> {
                    // On ignore la réponse si l'utilisateur a changé d'écran ou de données entre-temps
                    boolean visible = activity.getLifecycle().getCurrentState().isAtLeast(Lifecycle.State.RESUMED);
                    if (visible && changes == getChanges()) {
                        saveOnPhone(profile, journal);
                        showData.run();
                    }
                });
            } catch (FileNotFoundException e) {
                forgetProfile();   // profil supprimé du serveur : il sera recréé au prochain envoi
            } catch (IOException | JSONException e) {
                Log.w(TAG, "Serveur inaccessible : " + e);
            }
        });
    }

    // ----- Téléphone -> serveur -----

    /** Envoie le profil et tout le journal, seulement s'il y a eu un changement. */
    private void sendChanges() throws IOException, JSONException {
        int changes = getChanges();   // lu avant les données : un changement pendant l'envoi repartira ensuite
        if (changes == prefs.getInt("sent", -1)) return;

        String profile = profileToJson().toString();
        try {
            if (prefs.contains("profileId")) request("PUT", profileUrl(), profile);
        } catch (FileNotFoundException e) {
            forgetProfile();
        }
        if (!prefs.contains("profileId")) {
            JSONObject created = new JSONObject(request("POST", PROFILES_URL, profile));
            prefs.edit().putInt("profileId", created.getInt("id")).apply();
        }
        request("PUT", profileUrl() + "/entries", journalToJson().toString());

        prefs.edit().putInt("sent", changes).apply();
        Log.d(TAG, "Données envoyées au serveur");
    }

    private JSONObject profileToJson() throws JSONException {
        UserProfile profile = new UserProfile(context);
        return new JSONObject()
                .put("name", profile.name)
                .put("age", profile.age)
                .put("isFemale", profile.female)
                .put("heightCm", profile.height)
                .put("weightKg", profile.weight)
                .put("activityLevelId", profile.activity)
                .put("goalId", profile.goal)
                .put("reminderOn", profile.reminderOn)
                .put("reminderHour", profile.reminderHour)
                .put("reminderMinute", profile.reminderMinute);
    }

    private JSONArray journalToJson() throws JSONException {
        JSONArray array = new JSONArray();
        for (FoodEntry entry : new JournalManager(context).getAll()) {
            array.put(new JSONObject()
                    .put("foodId", entry.getFood().getId())
                    .put("date", entry.getDate())
                    .put("mealId", entry.getMeal())
                    .put("grams", entry.getGrams()));
        }
        return array;
    }

    // ----- Serveur -> téléphone -----

    /** Le rappel n'est pas relu : l'alarme appartient au téléphone. */
    private void saveOnPhone(JSONObject json, JSONArray journal) {
        try {
            ArrayList<FoodEntry> entries = new ArrayList<>();
            for (int i = 0; i < journal.length(); i++) {
                JSONObject row = journal.getJSONObject(i);
                if (FoodDatabase.getById(row.getInt("foodId")) == null) continue;   // aliment inconnu de l'application
                entries.add(new FoodEntry(row.getInt("id"), row.getInt("foodId"),
                        row.getString("date"), row.getInt("mealId"), row.getInt("grams")));
            }
            UserProfile profile = new UserProfile(context);
            profile.name = json.getString("name");
            profile.age = json.getInt("age");
            profile.female = json.getBoolean("isFemale");
            profile.height = json.getInt("heightCm");
            profile.weight = json.getInt("weightKg");
            profile.activity = json.getInt("activityLevelId");
            profile.goal = json.getInt("goalId");
            profile.calorieGoal = json.getJSONObject("dailyGoal").getInt("calories");

            profile.saveOnPhone();
            new JournalManager(context).saveOnPhone(entries);
        } catch (JSONException e) {
            Log.w(TAG, "Réponse illisible : " + e);
        }
    }

    // ----- Outils -----

    /** Envoie une requête HTTP et renvoie le texte reçu. Code 404 : FileNotFoundException. */
    private String request(String method, String url, String body) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setRequestMethod(method);
            connection.setConnectTimeout(3000);
            connection.setReadTimeout(5000);
            if (body != null) {
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json");
                connection.getOutputStream().write(body.getBytes(StandardCharsets.UTF_8));
            }
            try (InputStream input = connection.getInputStream();
                 Scanner scanner = new Scanner(input, "UTF-8").useDelimiter("\\A")) {
                return scanner.hasNext() ? scanner.next() : "";   // "\\A" : lire tout d'un coup
            }
        } finally {
            connection.disconnect();
        }
    }

    private String profileUrl() {
        return PROFILES_URL + "/" + prefs.getInt("profileId", 0);
    }

    private int getChanges() {
        return prefs.getInt("changes", 0);
    }

    private void forgetProfile() {
        prefs.edit().remove("profileId").remove("sent").apply();
    }
}
