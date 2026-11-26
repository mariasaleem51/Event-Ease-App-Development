package com.example.eventease;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Screen matching the Save Receipt design with selectable format chips,
 * interactive storage location cards, and Save Here action leading to ReceiptSavedActivity.
 */
public class SaveReceiptActivity extends AppCompatActivity {

    public static final String EXTRA_RECEIPT_NO = "extra_receipt_no";
    public static final String EXTRA_EVENT_TITLE = "extra_event_title";
    public static final String EXTRA_EVENT_DATE_TIME = "extra_event_date_time";
    public static final String EXTRA_EVENT_LOCATION = "extra_event_location";
    public static final String EXTRA_EVENT_GUESTS = "extra_event_guests";
    public static final String EXTRA_EVENT_BUDGET = "extra_event_budget";

    private FrameLayout btnBackSaveReceipt;
    private EditText etSaveFileName;
    private TextView chipFormatPdf;
    private TextView chipFormatJpg;

    private LinearLayout optionDownloads;
    private LinearLayout optionDocuments;
    private LinearLayout optionGoogleDrive;
    private LinearLayout optionSdCard;

    private ImageView imgCheckDownloads;
    private ImageView imgCheckDocuments;
    private ImageView imgCheckGoogleDrive;
    private ImageView imgCheckSdCard;

    private Button btnSaveHere;
    private Button btnCancelSave;

    private String selectedFormat = "pdf";
    private String selectedLocationPath = "Phone storage / Downloads";

    private String eventTitle = "Birthday Party";
    private String eventDateTime = "12 Dec 2026 · 7:00 PM";
    private String eventLocation = "Venue Name, City";
    private String eventGuests = "30";
    private String totalBudget = "50000";
    private String receiptNoStr = "EE0001";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_save_receipt);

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
            String numExtra = getIntent().getStringExtra(EXTRA_RECEIPT_NO);
            if (numExtra != null && !numExtra.trim().isEmpty()) {
                receiptNoStr = numExtra.replace("No. ", "").replace("EE-", "EE").replace("-", "");
            }
        }

        bindViews();
        setupFormatSelection();
        setupLocationSelection();
        setupActions();
    }

    private void bindViews() {
        btnBackSaveReceipt = findViewById(R.id.btnBackSaveReceipt);
        etSaveFileName = findViewById(R.id.etSaveFileName);
        chipFormatPdf = findViewById(R.id.chipFormatPdf);
        chipFormatJpg = findViewById(R.id.chipFormatJpg);

        optionDownloads = findViewById(R.id.optionDownloads);
        optionDocuments = findViewById(R.id.optionDocuments);
        optionGoogleDrive = findViewById(R.id.optionGoogleDrive);
        optionSdCard = findViewById(R.id.optionSdCard);

        imgCheckDownloads = findViewById(R.id.imgCheckDownloads);
        imgCheckDocuments = findViewById(R.id.imgCheckDocuments);
        imgCheckGoogleDrive = findViewById(R.id.imgCheckGoogleDrive);
        imgCheckSdCard = findViewById(R.id.imgCheckSdCard);

        btnSaveHere = findViewById(R.id.btnSaveHere);
        btnCancelSave = findViewById(R.id.btnCancelSave);

        if (etSaveFileName != null) {
            etSaveFileName.setText("EventEase_Receipt_" + receiptNoStr);
        }
    }

    private void setupFormatSelection() {
        updateFormatChips();

        if (chipFormatPdf != null) {
            chipFormatPdf.setOnClickListener(v -> {
                selectedFormat = "pdf";
                updateFormatChips();
            });
        }

        if (chipFormatJpg != null) {
            chipFormatJpg.setOnClickListener(v -> {
                selectedFormat = "jpg";
                updateFormatChips();
            });
        }
    }

    private void updateFormatChips() {
        if ("pdf".equalsIgnoreCase(selectedFormat)) {
            if (chipFormatPdf != null) {
                chipFormatPdf.setBackgroundResource(R.drawable.bg_pill_purple);
                chipFormatPdf.setTextColor(Color.WHITE);
            }
            if (chipFormatJpg != null) {
                chipFormatJpg.setBackgroundResource(R.drawable.bg_pill_gray_border);
                chipFormatJpg.setTextColor(Color.parseColor("#3D3C52"));
            }
        } else {
            if (chipFormatPdf != null) {
                chipFormatPdf.setBackgroundResource(R.drawable.bg_pill_gray_border);
                chipFormatPdf.setTextColor(Color.parseColor("#3D3C52"));
            }
            if (chipFormatJpg != null) {
                chipFormatJpg.setBackgroundResource(R.drawable.bg_pill_purple);
                chipFormatJpg.setTextColor(Color.WHITE);
            }
        }
    }

    private void setupLocationSelection() {
        updateLocationCards();

        if (optionDownloads != null) {
            optionDownloads.setOnClickListener(v -> {
                selectedLocationPath = "Phone storage / Downloads";
                updateLocationCards();
            });
        }

        if (optionDocuments != null) {
            optionDocuments.setOnClickListener(v -> {
                selectedLocationPath = "Phone storage / Documents";
                updateLocationCards();
            });
        }

        if (optionGoogleDrive != null) {
            optionGoogleDrive.setOnClickListener(v -> {
                selectedLocationPath = "Online storage / Google Drive";
                updateLocationCards();
            });
        }

        if (optionSdCard != null) {
            optionSdCard.setOnClickListener(v -> {
                selectedLocationPath = "External storage / SD Card";
                updateLocationCards();
            });
        }
    }

    private void updateLocationCards() {
        setCardState(optionDownloads, imgCheckDownloads, selectedLocationPath.contains("Downloads"));
        setCardState(optionDocuments, imgCheckDocuments, selectedLocationPath.contains("Documents"));
        setCardState(optionGoogleDrive, imgCheckGoogleDrive, selectedLocationPath.contains("Drive"));
        setCardState(optionSdCard, imgCheckSdCard, selectedLocationPath.contains("SD Card"));
    }

    private void setCardState(LinearLayout card, ImageView checkImg, boolean isSelected) {
        if (card != null) {
            card.setBackgroundResource(isSelected ? R.drawable.bg_card_selected_purple : R.drawable.bg_card_unselected_border);
        }
        if (checkImg != null) {
            checkImg.setVisibility(isSelected ? View.VISIBLE : View.GONE);
        }
    }

    private void setupActions() {
        if (btnBackSaveReceipt != null) {
            btnBackSaveReceipt.setOnClickListener(v -> finishToEventDetails());
        }

        if (btnCancelSave != null) {
            btnCancelSave.setOnClickListener(v -> finishToEventDetails());
        }

        if (btnSaveHere != null) {
            btnSaveHere.setOnClickListener(v -> {
                String rawName = etSaveFileName != null ? etSaveFileName.getText().toString().trim() : ("EventEase_Receipt_" + receiptNoStr);
                if (!rawName.toLowerCase().endsWith("." + selectedFormat)) {
                    rawName = rawName + "." + selectedFormat;
                }

                Intent intent = new Intent(SaveReceiptActivity.this, ReceiptSavedActivity.class);
                intent.putExtra(ReceiptSavedActivity.EXTRA_EVENT_TITLE, eventTitle);
                intent.putExtra(ReceiptSavedActivity.EXTRA_EVENT_DATE_TIME, eventDateTime);
                intent.putExtra(ReceiptSavedActivity.EXTRA_EVENT_LOCATION, eventLocation);
                intent.putExtra(ReceiptSavedActivity.EXTRA_EVENT_GUESTS, eventGuests);
                intent.putExtra(ReceiptSavedActivity.EXTRA_EVENT_BUDGET, totalBudget);
                intent.putExtra(ReceiptSavedActivity.EXTRA_STORAGE_LOCATION, selectedLocationPath);
                intent.putExtra(ReceiptSavedActivity.EXTRA_FILE_NAME, rawName);
                startActivity(intent);
                finish();
            });
        }
    }

    private void finishToEventDetails() {
        Intent intent = new Intent(SaveReceiptActivity.this, EventDetailsActivity.class);
        intent.putExtra(EventDetailsActivity.EXTRA_EVENT_TITLE, eventTitle);
        intent.putExtra(EventDetailsActivity.EXTRA_EVENT_DATE_TIME, eventDateTime);
        intent.putExtra(EventDetailsActivity.EXTRA_EVENT_LOCATION, eventLocation);
        intent.putExtra(EventDetailsActivity.EXTRA_EVENT_GUESTS, eventGuests);
        intent.putExtra(EventDetailsActivity.EXTRA_EVENT_BUDGET, totalBudget);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}