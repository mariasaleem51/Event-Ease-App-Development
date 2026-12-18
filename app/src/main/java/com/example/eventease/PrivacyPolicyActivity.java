package com.example.eventease;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Screen displaying EventEase Privacy Policy terms and data security information.
 */
public class PrivacyPolicyActivity extends AppCompatActivity {

    private View btnBackPrivacy;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_privacy_policy);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        btnBackPrivacy = findViewById(R.id.btnBackPrivacy);
        if (btnBackPrivacy != null) {
            btnBackPrivacy.setOnClickListener(v -> finish());
        }
    }
}