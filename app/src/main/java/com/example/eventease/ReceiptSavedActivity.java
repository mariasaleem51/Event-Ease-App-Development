package com.example.eventease;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Receipt Saved Activity displaying confirmation, saved location, file name,
 * and options to View Receipt or return Back to Event.
 */
public class ReceiptSavedActivity extends AppCompatActivity {

    public static final String EXTRA_EVENT_TITLE = "extra_event_title";
    public static final String EXTRA_EVENT_DATE_TIME = "extra_event_date_time";
    public static final String EXTRA_EVENT_LOCATION = "extra_event_location";
    public static final String EXTRA_EVENT_GUESTS = "extra_event_guests";
    public static final String EXTRA_EVENT_BUDGET = "extra_event_budget";
    public static final String EXTRA_STORAGE_LOCATION = "extra_storage_location";
    public static final String EXTRA_FILE_NAME = "extra_file_name";

    private TextView tvSavedLocationPath;
    private TextView tvSavedFileName;
    private Button btnViewSavedReceipt;
    private Button btnBackToEventSaved;

    private String eventTitle = "Birthday Party";
    private String eventDateTime = "12 Dec 2026 · 7:00 PM";
    private String eventLocation = "Venue Name, City";
    private String eventGuests = "30";
    private String totalBudget = "50000";
    private String storageLocation = "Phone storage / Downloads";
    private String fileName = "EventEase_Receipt_EE0001.pdf";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receipt_saved);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        if (getIntent() != null) {
            String titleExtra = getIntent().getStringExtra(EXTRA_EVENT_TITLE);
            if (titleExtra != null && !titleExtra.trim().isEmpty()) {
                eventTitle = titleExtra.trim();
            }
            String dtExtra = getIntent().getStringExtra(EXTRA_EVENT_DATE_TIME);
            if (dtExtra != null && !dtExtra.trim().isEmpty()) {
                eventDateTime = dtExtra.trim();
            }
            String locExtra = getIntent().getStringExtra(EXTRA_EVENT_LOCATION);
            if (locExtra != null && !locExtra.trim().isEmpty()) {
                eventLocation = locExtra.trim();
            }
            String guestsExtra = getIntent().getStringExtra(EXTRA_EVENT_GUESTS);
            if (guestsExtra != null && !guestsExtra.trim().isEmpty()) {
                eventGuests = guestsExtra.trim();
            }
            String budgetExtra = getIntent().getStringExtra(EXTRA_EVENT_BUDGET);
            if (budgetExtra != null && !budgetExtra.trim().isEmpty()) {
                totalBudget = budgetExtra.trim();
            }
            String storageExtra = getIntent().getStringExtra(EXTRA_STORAGE_LOCATION);
            if (storageExtra != null && !storageExtra.trim().isEmpty()) {
                storageLocation = storageExtra.trim();
            }
            String fileExtra = getIntent().getStringExtra(EXTRA_FILE_NAME);
            if (fileExtra != null && !fileExtra.trim().isEmpty()) {
                fileName = fileExtra.trim();
            }
        }

        bindViews();
        setupActions();
    }

    private void bindViews() {
        tvSavedLocationPath = findViewById(R.id.tvSavedLocationPath);
        tvSavedFileName = findViewById(R.id.tvSavedFileName);
        btnViewSavedReceipt = findViewById(R.id.btnViewSavedReceipt);
        btnBackToEventSaved = findViewById(R.id.btnBackToEventSaved);

        if (tvSavedLocationPath != null) {
            tvSavedLocationPath.setText(storageLocation);
        }
        if (tvSavedFileName != null) {
            tvSavedFileName.setText(fileName);
        }
    }

    private void setupActions() {
        if (btnViewSavedReceipt != null) {
            btnViewSavedReceipt.setOnClickListener(v -> {
                Intent intent = new Intent(ReceiptSavedActivity.this, ViewReceiptPhotoActivity.class);
                intent.putExtra(ViewReceiptPhotoActivity.EXTRA_EVENT_TITLE, eventTitle);
                intent.putExtra(ViewReceiptPhotoActivity.EXTRA_EVENT_DATE_TIME, eventDateTime);
                intent.putExtra(ViewReceiptPhotoActivity.EXTRA_EVENT_LOCATION, eventLocation);
                intent.putExtra(ViewReceiptPhotoActivity.EXTRA_EVENT_GUESTS, eventGuests);
                intent.putExtra(ViewReceiptPhotoActivity.EXTRA_EVENT_BUDGET, totalBudget);
                startActivity(intent);
            });
        }

        if (btnBackToEventSaved != null) {
            btnBackToEventSaved.setOnClickListener(v -> {
                Intent intent = new Intent(ReceiptSavedActivity.this, EventDetailsActivity.class);
                intent.putExtra(EventDetailsActivity.EXTRA_EVENT_TITLE, eventTitle);
                intent.putExtra(EventDetailsActivity.EXTRA_EVENT_DATE_TIME, eventDateTime);
                intent.putExtra(EventDetailsActivity.EXTRA_EVENT_LOCATION, eventLocation);
                intent.putExtra(EventDetailsActivity.EXTRA_EVENT_GUESTS, eventGuests);
                intent.putExtra(EventDetailsActivity.EXTRA_EVENT_BUDGET, totalBudget);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }
    }
}