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

        // Sound 1: Play Reminder Notification Sound
        if (SoundEffectsHelper.isSoundEnabled(context)) {
            SoundEffectsHelper.playSuccessTring(context);
        }

        // Post System Notification
        showNotification(context, eventTitle);
    }

    private void showNotification(Context context, String eventTitle) {
        try {
            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                NotificationChannel channel = new NotificationChannel(
                        CHANNEL_ID,
                        "EventEase Reminders",
                        NotificationManager.IMPORTANCE_HIGH
                );
                channel.setDescription("Notifications for upcoming event reminders");
                nm.createNotificationChannel(channel);
            }

            Uri soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);

            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_event_calendar)
                    .setContentTitle("⏰ Event Reminder: " + eventTitle)
                    .setContentText("Your event is coming up soon! Tap to check details.")
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setSound(soundUri)
                    .setAutoCancel(true);

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    androidx.core.content.ContextCompat.checkSelfPermission(context, "android.permission.POST_NOTIFICATIONS")
                            == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                nm.notify((int) System.currentTimeMillis(), builder.build());
            }
        } catch (Throwable t) {
            Log.w(TAG, "Notification post note: " + t.getMessage());
        }
    }
}