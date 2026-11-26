package com.example.eventease; // Must match your project's package name

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Confirmation screen shown after a password reset link is sent[cite: 9].
 * Displays the target email address[cite: 9], opens ForgotPasswordActivity when "Resend" is tapped,
 * and returns to LoginActivity when "Back to Login" is tapped[cite: 9].
 */
public class CheckEmailActivity extends AppCompatActivity {

    // Intent extra key used to pass the user's email between ForgotPasswordActivity and CheckEmailActivity
    public static final String EXTRA_USER_EMAIL = "extra_user_email";

    // Adjustable behavior flags and styling constants
    private static final boolean PREFILL_EMAIL_ON_RESEND = true;
    private static final boolean FINISH_ON_RESEND = true;
    private static final String DEFAULT_EMAIL = "you@email.com";
    private static final int ACCENT_PURPLE = Color.parseColor("#7B3FE4");

    private TextView tvSentToEmail;
    private Button btnBackToLogin;
    private TextView tvResendPrompt;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_check_email);

        // Hide default action bar for a clean layout matching the design[cite: 9]
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Bind views from activity_check_email.xml
        tvSentToEmail = findViewById(R.id.tvSentToEmail);
        btnBackToLogin = findViewById(R.id.btnBackToLogin);
        tvResendPrompt = findViewById(R.id.tvResendPrompt);

        // Retrieve email passed from ForgotPasswordActivity[cite: 8]
        String passedEmail = getIntent().getStringExtra(EXTRA_USER_EMAIL);
        userEmail = TextUtils.isEmpty(passedEmail) ? DEFAULT_EMAIL : passedEmail.trim();

        // Display the email address in the subtitle[cite: 9]
        updateEmailMessage(userEmail);

        // Highlight "Resend" in purple bold text[cite: 9]
        styleResendText();

        // Navigate back to LoginActivity when "Back to Login" is clicked[cite: 9]
        if (btnBackToLogin != null) {
            btnBackToLogin.setOnClickListener(view -> navigateBackToLogin());
        }

        // Open ForgotPasswordActivity when "Resend" is clicked[cite: 8, 9]
        if (tvResendPrompt != null) {
            tvResendPrompt.setOnClickListener(view -> openForgotPasswordScreen());
        }
    }

    /**
     * Updates the subtitle text with the email address that received the reset link[cite: 9].
     */
    private void updateEmailMessage(String email) {
        if (tvSentToEmail != null) {
            String message = "We sent a password reset link to\n" + email;
            tvSentToEmail.setText(message);
        }
    }

    /**
     * Styles "Resend" inside "Didn't get it? Resend" in purple bold text[cite: 9].
     */
    private void styleResendText() {
        if (tvResendPrompt == null) {
            return;
        }
        String fullText = "Didn't get it? Resend";
        String target = "Resend";
        int startIndex = fullText.indexOf(target);

        if (startIndex >= 0) {
            SpannableString spannable = new SpannableString(fullText);
            int endIndex = startIndex + target.length();
            spannable.setSpan(
                    new ForegroundColorSpan(ACCENT_PURPLE),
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
            tvResendPrompt.setText(spannable);
        }
    }

    /**
     * Opens ForgotPasswordActivity so the user can resend or update their email[cite: 8, 9].
     */
    private void openForgotPasswordScreen() {
        Intent intent = new Intent(CheckEmailActivity.this, ForgotPasswordActivity.class);

        // Optionally pre-fill the email input on ForgotPasswordActivity (skip if only default placeholder is used)
        if (PREFILL_EMAIL_ON_RESEND && !TextUtils.isEmpty(userEmail) && !DEFAULT_EMAIL.equals(userEmail)) {
            intent.putExtra(EXTRA_USER_EMAIL, userEmail);
        }

        startActivity(intent);

        if (FINISH_ON_RESEND) {
            finish();
        }
    }

    /**
     * Returns to LoginActivity and clears intermediate reset screens from the back stack.
     */
    private void navigateBackToLogin() {
        Intent intent = new Intent(CheckEmailActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}