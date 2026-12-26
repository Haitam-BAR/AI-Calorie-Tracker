/*
 * Projet : AI Calorie Tracker
 * Fichier : ReminderReceiver.java
 * Description : Alarme quotidienne et notification.
 * Responsable : Sassi Soundous
 */
package com.example.ai_tracker.managers;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.example.ai_tracker.R;
import com.example.ai_tracker.activities.MainActivity;
import com.example.ai_tracker.models.UserProfile;

import java.util.Calendar;

/**
 * Rappel quotidien. Android réveille cette classe à l'heure choisie,
 * même si l'application est fermée, et elle affiche une notification.
 */
public class ReminderReceiver extends BroadcastReceiver {

    private static final long TEN_MINUTES = 10 * 60 * 1000;   // en millisecondes
    private static final String CHANNEL_ID = "meal_reminder";

    /** Programme la prochaine alarme (Android peut la retarder de 10 minutes au maximum). */
    public static void schedule(Context context, int hour, int minute) {
        Calendar time = Calendar.getInstance();
        time.set(Calendar.HOUR_OF_DAY, hour);
        time.set(Calendar.MINUTE, minute);
        time.set(Calendar.SECOND, 0);
        if (time.getTimeInMillis() <= System.currentTimeMillis()) {
            time.add(Calendar.DAY_OF_YEAR, 1);   // heure déjà passée : on commence demain
        }
        context.getSystemService(AlarmManager.class).setWindow(AlarmManager.RTC_WAKEUP,
                time.getTimeInMillis(), TEN_MINUTES, getAlarmIntent(context));
    }

    public static void cancel(Context context) {
        context.getSystemService(AlarmManager.class).cancel(getAlarmIntent(context));
    }

    /** PendingIntent : un Intent qu'Android enverra plus tard à notre place. */
    private static PendingIntent getAlarmIntent(Context context) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        return PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_IMMUTABLE);
    }

    /** Appelée par Android à l'heure du rappel. */
    @Override
    public void onReceive(Context context, Intent intent) {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        manager.createNotificationChannel(new NotificationChannel(CHANNEL_ID,
                context.getString(R.string.reminder_channel), NotificationManager.IMPORTANCE_DEFAULT));

        PendingIntent openApp = PendingIntent.getActivity(context, 0,
                new Intent(context, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        Notification notification = new Notification.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(context.getString(R.string.reminder_title))
                .setContentText(context.getString(R.string.reminder_text))
                .setContentIntent(openApp)
                .setAutoCancel(true)
                .build();
        manager.notify(1, notification);

        // L'alarme ne sonne qu'une fois : on programme celle de demain
        UserProfile profile = new UserProfile(context);
        schedule(context, profile.reminderHour, profile.reminderMinute);
    }
}
