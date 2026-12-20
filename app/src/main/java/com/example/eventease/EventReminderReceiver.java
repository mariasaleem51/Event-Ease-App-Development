package com.example.eventease;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

/**
 * BroadcastReceiver triggering Event Reminder sound alert and Android notification.
 */
public class EventReminderReceiver extends BroadcastReceiver {

    private static final String TAG = "EventReminderReceiver";
    public static final String ACTION_EVENT_REMINDER = "com.example.eventease.ACTION_EVENT_REMINDER";
    public static final String EXTRA_EVENT_TITLE = "extra_reminder_event_title";
    private static final String CHANNEL_ID = "eventease_reminders_channel";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null) return;

        String eventTitle = intent != null ? intent.getStringExtra(EXTRA_EVENT_TITLE) : "Upcoming Event";
        if (eventTitle == null || eventTitle.isEmpty()) {
            eventTitle = "Upcoming Event";
        }

        Log.d(TAG, "BroadcastReceiver triggered reminder for event: " + eventTitle);

        if (SoundEffectsHelper.isSoundEnabled(context)) {
            SoundEffectsHelper.playSuccessTring(context);
        }

        showNotification(context, eventTitle);
    }

    @SuppressWarnings("all")
    public static void showNotification(Context context, String eventTitle) {
        if (context == null) return;
        String safeTitle = (eventTitle != null && !eventTitle.trim().isEmpty()) ? eventTitle.trim() : "Upcoming Event";

        try {
            NotificationManager nm = (NotificationManager) context.getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                NotificationChannel channel = new NotificationChannel(
                        CHANNEL_ID,
                        "EventEase Reminders",
                        NotificationManager.IMPORTANCE_HIGH
                );
                channel.setDescription("Notifications for upcoming event reminders");
                channel.enableVibration(true);
                nm.createNotificationChannel(channel);
            }

            Uri soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);

            NotificationCompat.Builder builder = new NotificationCompat.Builder(context.getApplicationContext(), CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_event_calendar)
                    .setContentTitle("⏰ Event Reminder: " + safeTitle)
                    .setContentText("Your event is coming up soon! Tap to check details.")
                    .setPriority(NotificationCompat.PRIORITY_MAX)
                    .setDefaults(NotificationCompat.DEFAULT_ALL)
                    .setSound(soundUri)
                    .setAutoCancel(true);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(context, "android.permission.POST_NOTIFICATIONS")
                        != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    Log.w(TAG, "POST_NOTIFICATIONS permission not granted");
                    return;
                }
            }

            try {
                nm.notify((int) System.currentTimeMillis(), builder.build());
            } catch (SecurityException e) {
                Log.w(TAG, "Notification permission required: " + e.getMessage());
            }
            Log.d(TAG, "Notification posted successfully for: " + safeTitle);
        } catch (Throwable t) {
            Log.w(TAG, "Notification post note: " + t.getMessage(), t);
        }
    }
}
