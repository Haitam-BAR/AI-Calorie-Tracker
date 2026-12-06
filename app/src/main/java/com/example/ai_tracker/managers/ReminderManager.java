/*
 * Projet : AI Calorie Tracker
 * Fichier : ReminderManager.java
 * Description : Planification du rappel quotidien de repas avec AlarmManager.
 * Responsable(s) :
 *   - Haitam Barchichou
 *   - Maha Elhouta
 *   - Nour Labriki
 *   - Sassi Soundouss
 */
package com.example.ai_tracker.managers;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.example.ai_tracker.R;
import com.example.ai_tracker.utils.Constants;

import java.util.Calendar;

/**
 * Rappel quotidien "Time to log your meal" programmé à l'heure choisie
 * avec le TimePickerDialog. Alarme inexacte : aucune permission spéciale requise.
 */
public final class ReminderManager {

    private ReminderManager() { }

    public static void schedule(Context context, int hour, int minute) {
        AlarmManager alarm = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarm == null) return;
        createChannel(context);

        Calendar trigger = Calendar.getInstance();
        trigger.set(Calendar.HOUR_OF_DAY, hour);
        trigger.set(Calendar.MINUTE, minute);
        trigger.set(Calendar.SECOND, 0);
        trigger.set(Calendar.MILLISECOND, 0);
        if (trigger.getTimeInMillis() <= System.currentTimeMillis()) {
            trigger.add(Calendar.DAY_OF_YEAR, 1); // heure déjà passée : demain
        }
        alarm.setInexactRepeating(AlarmManager.RTC_WAKEUP, trigger.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY, pendingIntent(context));
    }

    public static void cancel(Context context) {
        AlarmManager alarm = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarm != null) alarm.cancel(pendingIntent(context));
    }

    private static PendingIntent pendingIntent(Context context) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        return PendingIntent.getBroadcast(context, Constants.REMINDER_REQUEST_CODE, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm = context.getSystemService(NotificationManager.class);
            if (nm != null && nm.getNotificationChannel(Constants.REMINDER_CHANNEL_ID) == null) {
                NotificationChannel channel = new NotificationChannel(Constants.REMINDER_CHANNEL_ID,
                        context.getString(R.string.reminder_channel_name), NotificationManager.IMPORTANCE_DEFAULT);
                channel.setDescription(context.getString(R.string.reminder_channel_desc));
                nm.createNotificationChannel(channel);
            }
        }
    }
}
