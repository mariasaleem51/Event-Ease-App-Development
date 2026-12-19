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
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Sign-up screen for EventEase that works completely without Firebase.
 * Validates user input, saves registered account info in SharedPreferences,
 * and opens LoginActivity with the registered email pre-filled.
 */
public class SignUpActivity extends AppCompatActivity {

    private static final String TAG = "SignUpActivity";

    // Adjustable parameters: SharedPreferences name, stored keys, and minimum password length
    public static final String PREFS_ACCOUNT = "EventEaseAccountPrefs";
    public static final String KEY_REGISTERED_EMAIL = "registered_email";
    public static final String KEY_REGISTERED_NAME = "registered_name";
    public static final String KEY_REGISTERED_PHONE = "registered_phone";
    public static final String KEY_REGISTERED_PHOTO_URI = "registered_photo_uri";
    private static final int MIN_PASSWORD_LENGTH = 6;

    private ScrollView scrollViewSignUp;
    private ImageButton btnBack;
    private EditText etFullName;
    private EditText etEmail;
    private EditText etPhone;
    private EditText etPassword;
    private EditText etConfirmPassword;
    private Button btnSignUp;
    private TextView tvLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Bind views from activity_sign_up.xml
        scrollViewSignUp = findViewById(R.id.scrollViewSignUp);
        btnBack = findViewById(R.id.btnBack);
        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnSignUp = findViewById(R.id.btnSignUp);
        tvLogin = findViewById(R.id.tvLogin);

        styleLoginLinkText();

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (tvLogin != null) {
            tvLogin.setOnClickListener(v -> openLoginScreen(null));
        }

        if (btnSignUp != null) {
            btnSignUp.setOnClickListener(v -> {
                Log.d(TAG, "Sign Up button clicked (local mode without Firebase)");
                attemptSignUp();
            });
        }
    }

    /**
     * Styles the word "Login" in bold purple inside "Already have an account? Login".
     */
    private void styleLoginLinkText() {
        if (tvLogin == null) {
            return;
        }
        String fullText = "Already have an account? Login";
        String target = "Login";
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
            tvLogin.setText(spannable);
        }
    }

    /**
     * Scrolls to a field with a validation error and displays a clear error message.
     */
    private void showFieldError(EditText field, String message) {
        if (field == null) {
            return;
        }
        field.setError(message);
        field.requestFocus();
        if (scrollViewSignUp != null) {
            scrollViewSignUp.post(() -> scrollViewSignUp.smoothScrollTo(0, Math.max(0, field.getTop() - 40)));
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    /**
     * Validates all sign-up inputs, saves account details locally in SharedPreferences,
     * and navigates to LoginActivity.
     */
    private void attemptSignUp() {
        String fullName = etFullName != null ? etFullName.getText().toString().trim() : "";
        String email = etEmail != null ? etEmail.getText().toString().trim().toLowerCase() : "";
        String phone = etPhone != null ? etPhone.getText().toString().trim() : "";
        String password = etPassword != null ? etPassword.getText().toString() : "";
        String confirmPassword = etConfirmPassword != null ? etConfirmPassword.getText().toString() : "";

        if (TextUtils.isEmpty(fullName)) {
            showFieldError(etFullName, "Full name is required");
            return;
        }

        if (TextUtils.isEmpty(email)) {
            showFieldError(etEmail, "Email is required");
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showFieldError(etEmail, "Enter a valid email address");
            return;
        }

        if (TextUtils.isEmpty(phone)) {
            showFieldError(etPhone, "Phone number is required");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            showFieldError(etPassword, "Password is required");
            return;
        }

        if (password.length() < MIN_PASSWORD_LENGTH) {
            showFieldError(etPassword, "Password must be at least " + MIN_PASSWORD_LENGTH + " characters");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showFieldError(etConfirmPassword, "Passwords do not match");
            return;
        }

        // Save registered account details locally in SharedPreferences without Firebase
        SharedPreferences.Editor editor = getSharedPreferences(PREFS_ACCOUNT, MODE_PRIVATE).edit();
        editor.putString(KEY_REGISTERED_NAME, fullName);
        editor.putString(KEY_REGISTERED_EMAIL, email);
        editor.putString(KEY_REGISTERED_PHONE, phone);
        editor.apply();

        Toast.makeText(this, "Account created! Please log in.", Toast.LENGTH_SHORT).show();
        openLoginScreen(email);
    }

    /**
     * Opens LoginActivity and passes the newly registered email if available.
     *
     * @param prefillEmail Adjustable parameter: registered email to pre-fill on LoginActivity
     */
    private void openLoginScreen(String prefillEmail) {
        Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
        if (!TextUtils.isEmpty(prefillEmail)) {
            intent.putExtra(LoginActivity.EXTRA_PREFILL_EMAIL, prefillEmail);
        }
        startActivity(intent);
        finish();
    }
}