package com.example.eventease;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Screen for updating user account password.
 * Saves new password in SharedPreferences so it is required on Login page.
 */
public class ChangePasswordActivity extends AppCompatActivity {

    public static final String KEY_REGISTERED_PASSWORD = "registered_password";

    private View btnBackChangePass;
    private EditText etCurrentPassword;
    private EditText etNewPassword;
    private EditText etConfirmNewPassword;
    private Button btnSavePassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        bindViews();
        setupListeners();
    }

    private void bindViews() {
        btnBackChangePass = findViewById(R.id.btnBackChangePass);
        etCurrentPassword = findViewById(R.id.etCurrentPassword);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmNewPassword = findViewById(R.id.etConfirmNewPassword);
        btnSavePassword = findViewById(R.id.btnSavePassword);
    }

    private void setupListeners() {
        if (btnBackChangePass != null) {
            btnBackChangePass.setOnClickListener(v -> finish());
        }

        if (btnSavePassword != null) {
            btnSavePassword.setOnClickListener(v -> handleSavePassword());
        }
    }

    private void handleSavePassword() {
        String currentPass = etCurrentPassword != null ? etCurrentPassword.getText().toString().trim() : "";
        String newPass = etNewPassword != null ? etNewPassword.getText().toString().trim() : "";
        String confirmPass = etConfirmNewPassword != null ? etConfirmNewPassword.getText().toString().trim() : "";

        if (TextUtils.isEmpty(currentPass)) {
            if (etCurrentPassword != null) {
                etCurrentPassword.setError("Current password is required");
                etCurrentPassword.requestFocus();
            }
            return;
        }

        if (TextUtils.isEmpty(newPass)) {
            if (etNewPassword != null) {
                etNewPassword.setError("New password is required");
                etNewPassword.requestFocus();
            }
            return;
        }

        if (newPass.length() < 6) {
            if (etNewPassword != null) {
                etNewPassword.setError("New password must be at least 6 characters");
                etNewPassword.requestFocus();
            }
            return;
        }

        if (!newPass.equals(confirmPass)) {
            if (etConfirmNewPassword != null) {
                etConfirmNewPassword.setError("Passwords do not match");
                etConfirmNewPassword.requestFocus();
            }
            return;
        }

        // Save updated password in SharedPreferences
        SharedPreferences accountPrefs = getSharedPreferences(SignUpActivity.PREFS_ACCOUNT, MODE_PRIVATE);
        accountPrefs.edit().putString(KEY_REGISTERED_PASSWORD, newPass).apply();

        Toast.makeText(this, "Password updated! Please use your new password for login.", Toast.LENGTH_LONG).show();
        finish();
    }
}