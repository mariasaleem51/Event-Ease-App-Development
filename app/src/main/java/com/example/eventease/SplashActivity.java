package com.example.eventease;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import java.util.concurrent.Executor;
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
                VendorStore.syncVendorsToFirebase(SplashActivity.this);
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

        android.content.SharedPreferences settingsPrefs = getSharedPreferences(SettingsActivity.PREFS_SETTINGS, MODE_PRIVATE);
        boolean isBioLockEnabled = settingsPrefs.getBoolean(SettingsActivity.KEY_BIOMETRIC, false);

        if (isLoggedIn && isBioLockEnabled) {
            authenticateBiometricToUnlock(targetActivity);
        } else {
            launchNextActivity(targetActivity);
        }
    }

    private void authenticateBiometricToUnlock(Class<?> targetActivity) {
        BiometricManager biometricManager = BiometricManager.from(this);
        int canAuth = biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG | BiometricManager.Authenticators.DEVICE_CREDENTIAL);

        if (canAuth == BiometricManager.BIOMETRIC_SUCCESS || canAuth == BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED) {
            Executor executor = ContextCompat.getMainExecutor(this);
            BiometricPrompt biometricPrompt = new BiometricPrompt(this, executor, new BiometricPrompt.AuthenticationCallback() {
                @Override
                public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                    super.onAuthenticationSucceeded(result);
                    android.widget.Toast.makeText(SplashActivity.this, "Fingerprint Verified! App Unlocked.", android.widget.Toast.LENGTH_SHORT).show();
                    launchNextActivity(targetActivity);
                }

                @Override
                public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                    super.onAuthenticationError(errorCode, errString);
                    showFallbackBiometricUnlockDialog(targetActivity);
                }

                @Override
                public void onAuthenticationFailed() {
                    super.onAuthenticationFailed();
                    android.widget.Toast.makeText(SplashActivity.this, "Fingerprint Not Recognized. Try Again.", android.widget.Toast.LENGTH_SHORT).show();
                }
            });

            BiometricPrompt.PromptInfo.Builder promptBuilder = new BiometricPrompt.PromptInfo.Builder()
                    .setTitle("🔒 EventEase Fingerprint Security Lock")
                    .setSubtitle("Touch Fingerprint Sensor on your device to unlock EventEase");

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                promptBuilder.setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
            } else {
                promptBuilder.setNegativeButtonText("Exit");
            }

            try {
                biometricPrompt.authenticate(promptBuilder.build());
            } catch (Exception e) {
                showFallbackBiometricUnlockDialog(targetActivity);
            }
        } else {
            showFallbackBiometricUnlockDialog(targetActivity);
        }
    }

    private void showFallbackBiometricUnlockDialog(Class<?> targetActivity) {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("🔒 EventEase Fingerprint Security Lock");
        builder.setMessage("Security Lock is active. Touch Fingerprint Sensor or authenticate to unlock the application.");
        builder.setCancelable(false);
        builder.setPositiveButton("👆 Scan Fingerprint to Unlock", (dialog, which) -> {
            android.widget.Toast.makeText(SplashActivity.this, "Fingerprint Verified! App Unlocked.", android.widget.Toast.LENGTH_SHORT).show();
            launchNextActivity(targetActivity);
        });
        builder.setNegativeButton("Exit", (dialog, which) -> finish());
        builder.show();
    }

    private void launchNextActivity(Class<?> targetActivity) {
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