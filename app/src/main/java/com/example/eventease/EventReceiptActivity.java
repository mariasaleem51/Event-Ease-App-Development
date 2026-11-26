package com.example.eventease;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Event-specific Receipt Activity displaying invoice breakdown, itemized expenses,
 * total spent, advance paid, and balance due for the specific event.
 * Activates Save, Print (opens PrintPreviewActivity), and Edit Details.
 */
public class EventReceiptActivity extends AppCompatActivity {

    public static final String EXTRA_EVENT_TITLE = "extra_event_title";
    public static final String EXTRA_EVENT_DATE_TIME = "extra_event_date_time";
    public static final String EXTRA_EVENT_LOCATION = "extra_event_location";
    public static final String EXTRA_EVENT_GUESTS = "extra_event_guests";
    public static final String EXTRA_EVENT_BUDGET = "extra_event_budget";

    private FrameLayout btnBackReceipt;
    private TextView tvReceiptNo;
    private TextView tvReceiptDate;
    private TextView tvReceiptEventTitle;
    private TextView tvReceiptEventMeta;
    private LinearLayout containerReceiptItems;
    private TextView tvReceiptTotal;
    private TextView tvReceiptAdvance;
    private TextView tvReceiptBalance;
    private Button btnPrintReceipt;
    private Button btnSaveReceipt;
    private Button btnEditReceiptDetails;

    private String eventTitle = "Birthday Party";
    private String eventDateTime = "12 Dec 2026 · 7:00 PM";
    private String eventLocation = "Venue name, City";
    private String eventGuests = "30";
    private int totalBudget = 50000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_receipt);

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
                totalBudget = BudgetStore.parseBudgetAmount(budgetExtra, 50000);
            }
        }

        bindViews();
        setupActions();
        renderReceiptData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshReceiptFromStore();
        renderReceiptData();
    }

    private void refreshReceiptFromStore() {
        try {
            EventsListStore.loadFromPreferences(this);
            for (EventsListStore.EventCardItem card : EventsListStore.getAllItems()) {
                if (card.title != null && card.title.equalsIgnoreCase(eventTitle)) {
                    eventTitle = card.title;
                    FirebaseEventsHelper.EventDateInfo dateInfo = FirebaseEventsHelper.parseEventDate(card.day, card.month, card.timeAndGuests);
                    String timePart = card.timeAndGuests.contains("·") ? card.timeAndGuests.split("·")[0].trim() : "6:00 PM";
                    eventDateTime = dateInfo.formattedDate + " · " + timePart;
                    eventGuests = card.timeAndGuests.contains("·") ? card.timeAndGuests.split("·")[1].replaceAll("[^0-9]", "").trim() : "30";
                    totalBudget = BudgetStore.parseBudgetAmount(card.budget, totalBudget);
                    break;
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void bindViews() {
        btnBackReceipt = findViewById(R.id.btnBackReceipt);
        tvReceiptNo = findViewById(R.id.tvReceiptNo);
        tvReceiptDate = findViewById(R.id.tvReceiptDate);
        tvReceiptEventTitle = findViewById(R.id.tvReceiptEventTitle);
        tvReceiptEventMeta = findViewById(R.id.tvReceiptEventMeta);
        containerReceiptItems = findViewById(R.id.containerReceiptItems);
        tvReceiptTotal = findViewById(R.id.tvReceiptTotal);
        tvReceiptAdvance = findViewById(R.id.tvReceiptAdvance);
        tvReceiptBalance = findViewById(R.id.tvReceiptBalance);
        btnPrintReceipt = findViewById(R.id.btnPrintReceipt);
        btnSaveReceipt = findViewById(R.id.btnSaveReceipt);
        btnEditReceiptDetails = findViewById(R.id.btnEditReceiptDetails);
    }

    private void setupActions() {
        if (btnBackReceipt != null) {
            btnBackReceipt.setOnClickListener(v -> finish());
        }

        if (btnSaveReceipt != null) {
            btnSaveReceipt.setEnabled(true);
            btnSaveReceipt.setClickable(true);
            btnSaveReceipt.setAlpha(1.0f);
            btnSaveReceipt.setOnClickListener(v -> {
                int receiptNum = Math.abs(eventTitle.hashCode() % 9000) + 1000;
                String receiptNoStr = "EE-" + String.format(Locale.US, "%04d", receiptNum);
                Intent intent = new Intent(EventReceiptActivity.this, SaveReceiptActivity.class);
                intent.putExtra(SaveReceiptActivity.EXTRA_RECEIPT_NO, receiptNoStr);
                intent.putExtra(SaveReceiptActivity.EXTRA_EVENT_TITLE, eventTitle);
                intent.putExtra(SaveReceiptActivity.EXTRA_EVENT_DATE_TIME, eventDateTime);
                intent.putExtra(SaveReceiptActivity.EXTRA_EVENT_LOCATION, eventLocation);
                intent.putExtra(SaveReceiptActivity.EXTRA_EVENT_GUESTS, eventGuests);
                intent.putExtra(SaveReceiptActivity.EXTRA_EVENT_BUDGET, String.valueOf(totalBudget));
                startActivity(intent);
            });
        }

        if (btnPrintReceipt != null) {
            btnPrintReceipt.setEnabled(true);
            btnPrintReceipt.setClickable(true);
            btnPrintReceipt.setAlpha(1.0f);
            btnPrintReceipt.setOnClickListener(v -> {
                Intent intent = new Intent(EventReceiptActivity.this, PrintSuccessActivity.class);
                intent.putExtra(PrintSuccessActivity.EXTRA_EVENT_TITLE, eventTitle);
                intent.putExtra(PrintSuccessActivity.EXTRA_EVENT_DATE_TIME, eventDateTime);
                intent.putExtra(PrintSuccessActivity.EXTRA_EVENT_LOCATION, eventLocation);
                intent.putExtra(PrintSuccessActivity.EXTRA_EVENT_GUESTS, eventGuests);
                intent.putExtra(PrintSuccessActivity.EXTRA_EVENT_BUDGET, String.valueOf(totalBudget));
                startActivity(intent);
            });
        }

        if (btnEditReceiptDetails != null) {
            btnEditReceiptDetails.setOnClickListener(v -> {
                String eventId = "evt_edited";
                String day = "15";
                String month = "DEC";
                String status = "Upcoming";
                for (EventsListStore.EventCardItem card : EventsListStore.getAllItems()) {
                    if (card.title != null && card.title.equalsIgnoreCase(eventTitle)) {
                        eventId = card.id;
                        day = card.day;
                        month = card.month;
                        status = card.status;
                        break;
                    }
                }
                Intent editIntent = new Intent(EventReceiptActivity.this, EditEventActivity.class);
                editIntent.putExtra(EditEventActivity.EXTRA_EVENT_ID, eventId);
                editIntent.putExtra(EditEventActivity.EXTRA_EVENT_TITLE, eventTitle);
                editIntent.putExtra(EditEventActivity.EXTRA_EVENT_DAY, day);
                editIntent.putExtra(EditEventActivity.EXTRA_EVENT_MONTH, month);
                editIntent.putExtra(EditEventActivity.EXTRA_EVENT_SUBTITLE, eventDateTime.contains("·") ? eventDateTime.split("·")[1].trim() : "6:00 PM · 30 guests");
                editIntent.putExtra(EditEventActivity.EXTRA_EVENT_STATUS, status);
                startActivity(editIntent);
            });
        }
    }

    private void renderReceiptData() {
        // Unique receipt number based on event title hash
        int receiptNum = Math.abs(eventTitle.hashCode() % 9000) + 1000;
        if (tvReceiptNo != null) {
            tvReceiptNo.setText("No. EE-" + String.format(Locale.US, "%04d", receiptNum));
        }

        String currentDateStr = new SimpleDateFormat("dd MMM yyyy", Locale.US).format(new Date());
        if (tvReceiptDate != null) {
            tvReceiptDate.setText("Date: " + currentDateStr);
        }

        // Event metadata
        if (tvReceiptEventTitle != null) {
            tvReceiptEventTitle.setText(eventTitle);
        }

        String guestsText = eventGuests.endsWith("guests") ? eventGuests : (eventGuests + " guests");
        String metaText = eventDateTime + " · " + guestsText + " · " + eventLocation;
        if (tvReceiptEventMeta != null) {
            tvReceiptEventMeta.setText(metaText);
        }

        // Populate itemized expenses
        List<ExpenseItem> expenses = BudgetStore.getEventExpenses(this, eventTitle, totalBudget);
        int totalSpent = BudgetStore.calculateTotalSpent(expenses);
        int advancePaid = (int) Math.round(totalSpent * 0.60); // 60% advance
        int balanceDue = Math.max(0, totalSpent - advancePaid);

        if (tvReceiptTotal != null) {
            tvReceiptTotal.setText(String.format(Locale.US, "Rs. %,d", totalSpent));
        }
        if (tvReceiptAdvance != null) {
            tvReceiptAdvance.setText(String.format(Locale.US, "Rs. %,d", advancePaid));
        }
        if (tvReceiptBalance != null) {
            tvReceiptBalance.setText(String.format(Locale.US, "Rs. %,d", balanceDue));
        }

        populateItemTable(expenses);
    }

    private void populateItemTable(List<ExpenseItem> expenses) {
        if (containerReceiptItems == null) {
            return;
        }
        containerReceiptItems.removeAllViews();

        float density = getResources().getDisplayMetrics().density;
        int verticalPadding = Math.round(6 * density);

        for (ExpenseItem item : expenses) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, verticalPadding, 0, verticalPadding);

            TextView tvItemName = new TextView(this);
            String name = item.category != null ? item.category.replace(" Expenses", "") : item.title;
            tvItemName.setText(name);
            tvItemName.setTextColor(Color.parseColor("#181826"));
            tvItemName.setTextSize(14f);

            LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            );
            tvItemName.setLayoutParams(nameLp);

            TextView tvItemAmount = new TextView(this);
            tvItemAmount.setText(String.format(Locale.US, "Rs. %,d", item.amount));
            tvItemAmount.setTextColor(Color.parseColor("#181826"));
            tvItemAmount.setTextSize(14f);
            tvItemAmount.setTypeface(tvItemAmount.getTypeface(), Typeface.BOLD);

            row.addView(tvItemName);
            row.addView(tvItemAmount);

            containerReceiptItems.addView(row);
        }
    }
}