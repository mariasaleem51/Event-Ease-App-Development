package com.example.eventease;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;

import java.util.HashMap;
import java.util.Map;

/**
 * Helper class for writing EventEase records to Firebase Realtime Database
 * under ROOT_NODE ("eventease_records").
 */
public class RealtimeDbHelper {

    private static final String TAG = "RealtimeDbHelper";

    // Adjustable parameters: Realtime Database URL, root node path, and app identifier
    public static final String DATABASE_URL = "https://eventease-f5502-default-rtdb.firebaseio.com";
    public static final String ROOT_NODE = "eventease_records";
    public static final String APP_NAME = "EventEase";

    private final DatabaseReference databaseRef;

    public interface SaveCallback {
        void onSuccess(String key);
        void onFailure(Exception error);
    }

    /**
     * Ensures FirebaseApp is initialized and connects to DATABASE_URL at ROOT_NODE.
     *
     * @param context Application or Activity context
     */
    public RealtimeDbHelper(@NonNull Context context) {
        if (FirebaseApp.getApps(context.getApplicationContext()).isEmpty()) {
            FirebaseApp.initializeApp(context.getApplicationContext());
        }
        FirebaseDatabase database = FirebaseDatabase.getInstance(DATABASE_URL);
        this.databaseRef = database.getReference(ROOT_NODE);
    }

    /**
     * Saves an event record (action, email, app, timestamp) under a unique push key
     * inside ROOT_NODE ("eventease_records").
     *
     * @param action   Adjustable parameter: event action such as "google_login_success"
     * @param email    Adjustable parameter: user email address
     * @param callback Optional callback notified on success or failure
     */
    public void saveRecord(String action, String email, @Nullable SaveCallback callback) {
        DatabaseReference entryRef = databaseRef.push();
        String entryKey = entryRef.getKey();

        // Store non-sensitive metadata and server timestamp (never raw passwords)
        Map<String, Object> record = new HashMap<>();
        record.put("action", action);
        record.put("email", email);
        record.put("app", APP_NAME);
        record.put("timestamp", ServerValue.TIMESTAMP);

        Log.d(TAG, "Writing record to " + ROOT_NODE + "/" + entryKey + " for email: " + email);

        entryRef.setValue(record)
                .addOnSuccessListener(unused -> {
                    Log.d(TAG, "Saved record with key: " + entryKey);
                    if (callback != null) {
                        callback.onSuccess(entryKey);
                    }
                })
                .addOnFailureListener(e -> {
                    String reason = (e != null && e.getMessage() != null) ? e.getMessage() : String.valueOf(e);
                    Log.e(TAG, "Failed to save record (" + reason + ")", e);
                    if (callback != null) {
                        callback.onFailure(e);
                    }
                });
    }
}