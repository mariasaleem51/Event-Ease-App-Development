package com.example.eventease;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.Log;
import android.util.Patterns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

/**
 * Login screen that defaults to Light Mode when app starts and validates user
 * credentials with theme-aware styling.
 */
public class LoginActivity extends AppCompatActivity {

    public static final String EXTRA_PREFILL_EMAIL = "extra_prefill_email";

    // Adjustable parameters: default Google email, shared preferences keys, and rules
    private static final String DEFAULT_GOOGLE_EMAIL = "mariasaleem615@gmail.com";
    public static final String PREFS_NAME = "EventEaseLoginPrefs";
    public static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_REMEMBER_ME = "remember_me";
    private static final String KEY_SAVED_EMAIL = "saved_email";
    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final boolean REQUIRE_REGISTERED_EMAIL_MATCH = true;

    // Adjustable target activities
    private static final Class<?> FORGOT_PASSWORD_ACTIVITY = ForgotPasswordActivity.class;
    private static final Class<?> SIGN_UP_ACTIVITY = SignUpActivity.class;
    private static final Class<?> TARGET_HOME_ACTIVITY = MainActivity.class;

    private EditText etEmail;
    private EditText etPassword;
    private CheckBox cbRememberMe;
    private Button btnLogin;
    private Button btnContinueWithGoogle;
    private TextView tvForgotPassword;
    private TextView tvCreateAccount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Light mode is DEFAULT when app opens unless user toggling dark mode saved true
        try {
            SharedPreferences themePrefs = getSharedPreferences("EventEaseThemePrefs", MODE_PRIVATE);
            boolean isDarkMode = themePrefs.getBoolean("is_dark_mode", false);
            int targetMode = isDarkMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO;
            if (AppCompatDelegate.getDefaultNightMode() != targetMode) {
                AppCompatDelegate.setDefaultNightMode(targetMode);
            }
        } catch (Exception ignored) {}

        setContentView(R.layout.activity_login);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        cbRememberMe = findViewById(R.id.cbRememberMe);
        btnLogin = findViewById(R.id.btnLogin);
        btnContinueWithGoogle = findViewById(R.id.btnContinueWithGoogle);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvCreateAccount = findViewById(R.id.tvCreateAccount);

        styleCreateAccountText();
        loadSavedCredentials();
        applyPrefillEmailIfPresent();

        if (tvForgotPassword != null) {
            tvForgotPassword.setOnClickListener(view ->
                    startActivity(new Intent(LoginActivity.this, FORGOT_PASSWORD_ACTIVITY))
            );
        }

        if (btnLogin != null) {
            btnLogin.setOnClickListener(view -> attemptLogin());
        }

        if (btnContinueWithGoogle != null) {
            btnContinueWithGoogle.setOnClickListener(view -> connectWithGoogle());
        }

        if (tvCreateAccount != null) {
            tvCreateAccount.setOnClickListener(view ->
                    startActivity(new Intent(LoginActivity.this, SIGN_UP_ACTIVITY))
            );
        }
    }

    private void styleCreateAccountText() {
        if (tvCreateAccount == null) {
            return;
        }
        String fullText = "Don't have an account? Create Account";
        String target = "Create Account";
        int startIndex = fullText.indexOf(target);

        if (startIndex >= 0) {
            SpannableString spannable = new SpannableString(fullText);
            int endIndex = startIndex + target.length();
            spannable.setSpan(
                    new ForegroundColorSpan(Color.parseColor("#7B3FE4")),
                    startIndex,
                    endIndex,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );
            spannable.setSpan(
                    new StyleSpan(Typeface.BOLD),
                    startIndex,
                    endIndex,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );
            tvCreateAccount.setText(spannable);
        }
    }

    private void loadSavedCredentials() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean remember = prefs.getBoolean(KEY_REMEMBER_ME, true);
        String savedEmail = prefs.getString(KEY_SAVED_EMAIL, "");

        if (cbRememberMe != null) {
            cbRememberMe.setChecked(remember);
        }
        if (remember && !TextUtils.isEmpty(savedEmail) && etEmail != null) {
            etEmail.setText(savedEmail);
        }
    }

    private void applyPrefillEmailIfPresent() {
        if (getIntent() != null && getIntent().hasExtra(EXTRA_PREFILL_EMAIL) && etEmail != null) {
            String prefillEmail = getIntent().getStringExtra(EXTRA_PREFILL_EMAIL);
            if (!TextUtils.isEmpty(prefillEmail)) {
                etEmail.setText(prefillEmail);
            }
        }
    }

    private void connectWithGoogle() {
        try {
            String gmail = DEFAULT_GOOGLE_EMAIL.trim().toLowerCase();
            if (etEmail != null) {
                etEmail.setText(gmail);
            }

            SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
            editor.putBoolean(KEY_REMEMBER_ME, true);
            editor.putString(KEY_SAVED_EMAIL, gmail);
            editor.putBoolean(KEY_IS_LOGGED_IN, true);
            editor.apply();

            SharedPreferences.Editor accountEditor = getSharedPreferences(SignUpActivity.PREFS_ACCOUNT, MODE_PRIVATE).edit();
            accountEditor.putString(SignUpActivity.KEY_REGISTERED_EMAIL, gmail);
            accountEditor.putString(SignUpActivity.KEY_REGISTERED_NAME, "Maria");
            accountEditor.apply();

            Toast.makeText(this, "Welcome, Maria", Toast.LENGTH_SHORT).show();
            navigateToHome();
        } catch (Exception e) {
            Log.e("LoginActivity", "Google connect error", e);
            navigateToHome();
        }
    }

    private void attemptLogin() {
        String email = etEmail != null ? etEmail.getText().toString().trim().toLowerCase() : "";
        String password = etPassword != null ? etPassword.getText().toString() : "";

        if (TextUtils.isEmpty(email)) {
            if (etEmail != null) {
                etEmail.setError("Email is required");
                etEmail.requestFocus();
            }
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            if (etEmail != null) {
                etEmail.setError("Enter a valid email address");
                etEmail.requestFocus();
            }
            return;
        }

        if (TextUtils.isEmpty(password)) {
            if (etPassword != null) {
                etPassword.setError("Password is required");
                etPassword.requestFocus();
            }
            return;
        }

        if (password.length() < MIN_PASSWORD_LENGTH) {
            if (etPassword != null) {
                etPassword.setError("Password must be at least " + MIN_PASSWORD_LENGTH + " characters");
                etPassword.requestFocus();
            }
            return;
        }

        if (REQUIRE_REGISTERED_EMAIL_MATCH && !isRegisteredEmail(email)) {
            if (etEmail != null) {
                etEmail.setError("Please sign up with this email first");
                etEmail.requestFocus();
            }
            Toast.makeText(this, "Account not found. Tap Create Account to sign up.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate updated password if changed via ChangePasswordActivity
        SharedPreferences accountPrefs = getSharedPreferences(SignUpActivity.PREFS_ACCOUNT, MODE_PRIVATE);
        String updatedPassword = accountPrefs.getString(ChangePasswordActivity.KEY_REGISTERED_PASSWORD, "");
        if (!TextUtils.isEmpty(updatedPassword) && !updatedPassword.equals(password)) {
            if (etPassword != null) {
                etPassword.setError("Incorrect password. Please use your new password.");
                etPassword.requestFocus();
            }
            Toast.makeText(this, "Incorrect password. Please enter your updated password.", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        if (cbRememberMe != null && cbRememberMe.isChecked()) {
            editor.putBoolean(KEY_REMEMBER_ME, true);
            editor.putString(KEY_SAVED_EMAIL, email);
        } else {
            editor.putBoolean(KEY_REMEMBER_ME, false);
            editor.remove(KEY_SAVED_EMAIL);
        }
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();

        navigateToHome();
    }

    private boolean isRegisteredEmail(String email) {
        SharedPreferences accountPrefs = getSharedPreferences(SignUpActivity.PREFS_ACCOUNT, MODE_PRIVATE);
        String registeredEmail = accountPrefs.getString(SignUpActivity.KEY_REGISTERED_EMAIL, "");
        return !TextUtils.isEmpty(registeredEmail) && registeredEmail.equalsIgnoreCase(email);
    }

    private void navigateToHome() {
        try {
            Intent intent = new Intent(LoginActivity.this, TARGET_HOME_ACTIVITY);
            intent.putExtra(MainActivity.EXTRA_USER_NAME, "Maria");
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e("LoginActivity", "Failed to navigate to MainActivity", e);
        }
    }
}