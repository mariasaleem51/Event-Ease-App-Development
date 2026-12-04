package com.example.eventease;

import android.app.Application;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

/**
 * Custom Application class for EventEase.
 * Guarantees Light Mode is enforced by DEFAULT on app launch,
 * unless Dark Mode was explicitly turned on by the user in Profile settings.
 */
public class EventEaseApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        try {
            SharedPreferences themePrefs = getSharedPreferences("EventEaseThemePrefs", MODE_PRIVATE);
            boolean isDarkMode = themePrefs.getBoolean("is_dark_mode", false);

            // FORCE Light Mode on app start unless user explicitly enabled Dark Mode in settings
            if (isDarkMode) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        } catch (Exception ignored) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }
}