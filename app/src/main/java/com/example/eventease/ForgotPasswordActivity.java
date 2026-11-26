package com.example.eventease; // Must match your project's package name

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Forgot Password screen for EventEase.
 * Pre-fills the email if the user tapped "Resend" on CheckEmailActivity,
 * validates the user's email, and opens CheckEmailActivity when "Send Reset Link" is clicked.
 */
public class ForgotPasswordActivity extends AppCompatActivity {

    // Adjustable flag: true closes ForgotPasswordActivity when moving to CheckEmailActivity
    private static final boolean FINISH_ON_SEND = true;

    private EditText etResetEmail;
    private Button btnSendResetLink;
    private TextView tvBackToLogin;
    private ImageButton btnBackArrow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        // Hide default action bar since our layout has its own top header
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Bind views from activity_forgot_password.xml
        etResetEmail = findViewById(R.id.etResetEmail);
        btnSendResetLink = findViewById(R.id.btnSendResetLink);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);
        btnBackArrow = findViewById(R.id.btnBackArrow);

        // Pre-fill email if passed back from CheckEmailActivity when user taps "Resend"
        String prefillEmail = getIntent().getStringExtra(CheckEmailActivity.EXTRA_USER_EMAIL);
        if (!TextUtils.isEmpty(prefillEmail) && etResetEmail != null) {
            etResetEmail.setText(prefillEmail);
            etResetEmail.setSelection(prefillEmail.length());
        }

        // Link "Send Reset Link" button to CheckEmailActivity
        if (btnSendResetLink != null) {
            btnSendResetLink.setOnClickListener(view -> handleSendResetLink());
        }

        // Link top-left back arrow and "‹ Back to Login" text back to LoginActivity
        if (btnBackArrow != null) {
            btnBackArrow.setOnClickListener(view -> finish());
        }
        if (tvBackToLogin != null) {
            tvBackToLogin.setOnClickListener(view -> finish());
        }
    }

    /**
     * Validates the email input and opens CheckEmailActivity with the email address.
     */
    private void handleSendResetLink() {
        String email = etResetEmail != null ? etResetEmail.getText().toString().trim() : "";

        if (TextUtils.isEmpty(email)) {
            if (etResetEmail != null) {
                etResetEmail.setError("Please enter your email");
                etResetEmail.requestFocus();
            }
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            if (etResetEmail != null) {
                etResetEmail.setError("Please enter a valid email address");
                etResetEmail.requestFocus();
            }
            return;
        }

        // Launch CheckEmailActivity and pass the user's email address
        Intent intent = new Intent(ForgotPasswordActivity.this, CheckEmailActivity.class);
        intent.putExtra(CheckEmailActivity.EXTRA_USER_EMAIL, email);
        startActivity(intent);

        if (FINISH_ON_SEND) {
            finish();
        }
    }
}