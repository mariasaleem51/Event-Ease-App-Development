package com.example.eventease;

import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Sample activity demonstrating how to initialize RealtimeDbHelper with Context
 * and write an event record under eventease_records.
 */
public class ExampleActivity extends AppCompatActivity {

    private static final String TAG = "ExampleActivity";

    // Adjustable parameters: default action name, user email, and layout resource
    private static final String DEFAULT_ACTION = "example_activity_opened";
    private static final String DEFAULT_EMAIL = "mariasaleem615@gmail.com";
    private static final int LAYOUT_RES_ID = R.layout.activity_main;

    private RealtimeDbHelper realtimeDbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(LAYOUT_RES_ID);

        // Pass Activity context (this) to RealtimeDbHelper constructor
        realtimeDbHelper = new RealtimeDbHelper(this);

        // Write a sample record when ExampleActivity opens
        storeActivityInFirebase(DEFAULT_ACTION, DEFAULT_EMAIL);
    }

    /**
     * Writes a record under eventease_records via RealtimeDbHelper.
     *
     * @param actionName Adjustable parameter: event name string
     * @param userEmail  Adjustable parameter: user email string
     */
    private void storeActivityInFirebase(String actionName, String userEmail) {
        if (realtimeDbHelper == null) {
            Log.e(TAG, "RealtimeDbHelper is not initialized");
            return;
        }

        realtimeDbHelper.saveRecord(actionName, userEmail, new RealtimeDbHelper.SaveCallback() {
            @Override
            public void onSuccess(String key) {
                Log.d(TAG, "Saved record in ExampleActivity with key: " + key);
            }

            @Override
            public void onFailure(Exception error) {
                String msg = (error != null && error.getMessage() != null) ? error.getMessage() : "Unknown error";
                Log.e(TAG, "Failed to save record in ExampleActivity: " + msg, error);
            }
        });
    }
}