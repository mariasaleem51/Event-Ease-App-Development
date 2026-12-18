package com.example.eventease;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.Executors;

/**
 * Splash screen for EventEase.
 * Displays custom layout with logo and tagline for 3 seconds.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1800L;
    private static final Class<?> NEXT_ACTIVITY = LoginActivity.class;

    private final Handler splashHandler = new Handler(Looper.getMainLooper());
    private final Runnable openNextScreenRunnable = this::openNextScreen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EventEaseThemeHelper.applyTheme(this);
        EventEaseLanguageHelper.applySavedLanguage(this);
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(android.graphics.Color.parseColor("#6021C0"));
            getWindow().setNavigationBarColor(android.graphics.Color.parseColor("#6021C0"));
        }

        setContentView(R.layout.activity_splash);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        android.widget.TextView tvVersion = findViewById(R.id.tvSplashVersion);
        if (tvVersion != null) {
            try {
                String verName = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
                tvVersion.setText("v" + verName);
            } catch (Exception ignored) {
                tvVersion.setText("v2.0");
            }
        }

        try {
            FirebaseEventsHelper.ensureInitialized(this);
        } catch (Exception ignored) {
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                EventsListStore.loadFromPreferences(SplashActivity.this);
                FirebaseEventsHelper.fetchEvents(SplashActivity.this, null);
                GuestStore.syncAllEventsGuestsToFirebase(SplashActivity.this);
                BudgetStore.syncAllEventsBudgetsToFirebase(SplashActivity.this);
                VenueStore.syncVenuesToFirebase(SplashActivity.this);
                EventEaseAiRepository.getInstance(SplashActivity.this);
            } catch (Exception ignored) {
            }
        });

        splashHandler.postDelayed(openNextScreenRunnable, SPLASH_DELAY_MS);
    }

    private void openNextScreen() {
        if (isFinishing() || isDestroyed()) {
            return;
        }

        android.content.SharedPreferences prefs = getSharedPreferences("EventEaseLoginPrefs", MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean("is_logged_in", false);
        Class<?> targetActivity = isLoggedIn ? MainActivity.class : LoginActivity.class;

        Intent intent = new Intent(SplashActivity.this, targetActivity);
        startActivity(intent);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(
                    OVERRIDE_TRANSITION_OPEN,
                    android.R.anim.fade_in,
                    android.R.anim.fade_out
            );
        } else {
            @SuppressWarnings("deprecation")
            int enterAnim = android.R.anim.fade_in;
            @SuppressWarnings("deprecation")
            int exitAnim = android.R.anim.fade_out;
            overridePendingTransition(enterAnim, exitAnim);
        }

        finish();
    }

    @Override
    protected void onDestroy() {
        splashHandler.removeCallbacks(openNextScreenRunnable);
        super.onDestroy();
    }
}