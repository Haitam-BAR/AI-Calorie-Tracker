/*
 * Projet : AI Calorie Tracker
 * Fichier : DateUtils.java
 * Description : Outils de manipulation et de formatage des dates du journal.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.utils;

import com.example.ai_tracker.R;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Les dates du journal sont stockées sous forme de clé "yyyy-MM-dd".
 * Cette classe centralise conversions et formatages.
 */
public final class DateUtils {

    private static final String KEY_PATTERN = "yyyy-MM-dd";

    private DateUtils() { }

    private static SimpleDateFormat keyFormat() {
        return new SimpleDateFormat(KEY_PATTERN, Locale.US);
    }

    public static String todayKey() {
        return keyOf(Calendar.getInstance());
    }

    public static String keyOf(Calendar calendar) {
        return keyFormat().format(calendar.getTime());
    }

    public static String keyOf(int year, int month, int dayOfMonth) {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(year, month, dayOfMonth);
        return keyOf(c);
    }

    /** Clé correspondant à aujourd'hui + offsetDays (négatif = passé). */
    public static String offsetFromToday(int offsetDays) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, offsetDays);
        return keyOf(c);
    }

    public static String shift(String key, int days) {
        Calendar c = toCalendar(key);
        c.add(Calendar.DAY_OF_YEAR, days);
        return keyOf(c);
    }

    public static Calendar toCalendar(String key) {
        Calendar c = Calendar.getInstance();
        try {
            Date date = keyFormat().parse(key);
            if (date != null) c.setTime(date);
        } catch (ParseException | NullPointerException ignored) {
            // clé invalide : on retourne la date du jour
        }
        return c;
    }

    public static boolean isToday(String key) {
        return todayKey().equals(key);
    }

    public static boolean isFuture(String key) {
        return key.compareTo(todayKey()) > 0;
    }

    /** "Sunday, 6 December" */
    public static String formatLong(String key) {
        return new SimpleDateFormat("EEEE, d MMMM", Locale.ENGLISH).format(toCalendar(key).getTime());
    }

    /** "Dec 6" */
    public static String formatShort(String key) {
        return new SimpleDateFormat("MMM d", Locale.ENGLISH).format(toCalendar(key).getTime());
    }

    /** "Mon" */
    public static String formatDayName(String key) {
        return new SimpleDateFormat("EEE", Locale.ENGLISH).format(toCalendar(key).getTime());
    }

    /** Ressource du message de bienvenue selon l'heure actuelle. */
    public static int greetingRes() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 5) return R.string.greeting_evening;
        if (hour < 12) return R.string.greeting_morning;
        if (hour < 18) return R.string.greeting_afternoon;
        return R.string.greeting_evening;
    }

    /** "08:05" */
    public static String formatTime(int hour, int minute) {
        return String.format(Locale.US, "%02d:%02d", hour, minute);
    }
}
