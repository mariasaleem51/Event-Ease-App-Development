package com.example.eventease;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

/**
 * Helper class ensuring default Light Mode on app launch and smooth toggling
 * to Dark Mode when switched by the user.
 */
public class EventEaseThemeHelper {

    private static final String PREF_NAME = "EventEaseThemePrefs";
    private static final String KEY_IS_DARK = "is_dark_mode";

    private EventEaseThemeHelper() {
    }

    public static void applyTheme(Context context) {
        if (context == null) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            return;
        }
        try {
            SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            boolean isDark = prefs.getBoolean(KEY_IS_DARK, false);
            int mode = isDark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO;
            AppCompatDelegate.setDefaultNightMode(mode);
        } catch (Exception e) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }
}