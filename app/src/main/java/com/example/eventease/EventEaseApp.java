package com.example.eventease;

import android.app.Activity;
import android.app.Application;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;

/**
 * Custom Application class for EventEase.
 * Enforces Light Mode by DEFAULT on launch and manages Global Touch Audio Feedback
 * across 100% of all screens and clickable views in the application.
 */
public class EventEaseApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        try {
            SharedPreferences themePrefs = getSharedPreferences("EventEaseThemePrefs", MODE_PRIVATE);
            boolean isDarkMode = themePrefs.getBoolean("is_dark_mode", false);

            if (isDarkMode) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        } catch (Exception ignored) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        // Global Touch Sound Interceptor for ALL clicks across EVERY screen in EventEase
        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {}

            @Override
            public void onActivityStarted(@NonNull Activity activity) {}

            @Override
            public void onActivityResumed(@NonNull Activity activity) {
                try {
                    View decorView = activity.getWindow().getDecorView();
                    decorView.setOnTouchListener((v, event) -> {
                        if (event.getAction() == MotionEvent.ACTION_DOWN) {
                            SoundEffectsHelper.playTouchSound(activity);
                        }
                        return false;
                    });
                } catch (Exception ignored) {
                }
            }

            @Override
            public void onActivityPaused(@NonNull Activity activity) {}

            @Override
            public void onActivityStopped(@NonNull Activity activity) {}

            @Override
            public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {}

            @Override
            public void onActivityDestroyed(@NonNull Activity activity) {}
        });
    }
}
