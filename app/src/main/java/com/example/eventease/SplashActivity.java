package com.example.eventease;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

import java.util.concurrent.Executors;

/**
 * Splash screen for EventEase.
 * Installs system splash screen handling and displays custom layout for 3 seconds.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 3000L;
    private static final Class<?> NEXT_ACTIVITY = LoginActivity.class;

    private final Handler splashHandler = new Handler(Looper.getMainLooper());
    private final Runnable openNextScreenRunnable = this::openNextScreen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                if (com.google.firebase.FirebaseApp.getApps(SplashActivity.this).isEmpty()) {
                    com.google.firebase.FirebaseApp.initializeApp(SplashActivity.this);
                }
                FirebaseEventsHelper.ensureInitialized(SplashActivity.this);
                EventsListStore.loadFromPreferences(SplashActivity.this);
                FirebaseEventsHelper.fetchEvents(SplashActivity.this, null);
                GuestStore.syncAllEventsGuestsToFirebase(SplashActivity.this);
                BudgetStore.syncAllEventsBudgetsToFirebase(SplashActivity.this);
            } catch (Exception ignored) {
            }
        });

        splashHandler.postDelayed(openNextScreenRunnable, SPLASH_DELAY_MS);
    }

    private void openNextScreen() {
        if (isFinishing() || isDestroyed()) {
            return;
        }

        Intent intent = new Intent(SplashActivity.this, NEXT_ACTIVITY);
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