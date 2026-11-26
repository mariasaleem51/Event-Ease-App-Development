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

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Print Success Activity showing "Print Successfully" banner with green tick icon,
 * exact receipt document, and Save Receipt action linking to SaveReceiptActivity.
 */
public class PrintSuccessActivity extends AppCompatActivity {

    public static final String EXTRA_EVENT_TITLE = "extra_event_title";
    public static final String EXTRA_EVENT_DATE_TIME = "extra_event_date_time";
    public static final String EXTRA_EVENT_LOCATION = "extra_event_location";
    public static final String EXTRA_EVENT_GUESTS = "extra_event_guests";
    public static final String EXTRA_EVENT_BUDGET = "extra_event_budget";

    private FrameLayout btnBackPrintSuccess;
    private TextView tvSuccessReceiptNo;
    private TextView tvSuccessReceiptDate;
    private TextView tvSuccessEventTitle;
    private TextView tvSuccessEventMeta;
    private LinearLayout containerSuccessItems;
    private TextView tvSuccessTotal;
    private TextView tvSuccessAdvance;
    private TextView tvSuccessBalance;
    private Button btnSaveFromSuccess;

    private String eventTitle = "Birthday Party";
    private String eventDateTime = "12 Dec 2026 · 7:00 PM";
    private String eventLocation = "Venue Name, City";
    private String eventGuests = "30";
    private int totalBudget = 50000;
    private String receiptNoStr = "0001";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_print_success);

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
        renderSuccessData();
    }

    private void bindViews() {
        btnBackPrintSuccess = findViewById(R.id.btnBackPrintSuccess);
        tvSuccessReceiptNo = findViewById(R.id.tvSuccessReceiptNo);
        tvSuccessReceiptDate = findViewById(R.id.tvSuccessReceiptDate);
        tvSuccessEventTitle = findViewById(R.id.tvSuccessEventTitle);
        tvSuccessEventMeta = findViewById(R.id.tvSuccessEventMeta);
        containerSuccessItems = findViewById(R.id.containerSuccessItems);
        tvSuccessTotal = findViewById(R.id.tvSuccessTotal);
        tvSuccessAdvance = findViewById(R.id.tvSuccessAdvance);
        tvSuccessBalance = findViewById(R.id.tvSuccessBalance);
        btnSaveFromSuccess = findViewById(R.id.btnSaveFromSuccess);
    }

    private void setupActions() {
        if (btnBackPrintSuccess != null) {
            btnBackPrintSuccess.setOnClickListener(v -> finish());
        }

        if (btnSaveFromSuccess != null) {
            btnSaveFromSuccess.setOnClickListener(v -> {
                Intent intent = new Intent(PrintSuccessActivity.this, SaveReceiptActivity.class);
                intent.putExtra(SaveReceiptActivity.EXTRA_RECEIPT_NO, receiptNoStr);
                startActivity(intent);
            });
        }
    }

    private void renderSuccessData() {
        int receiptNum = Math.abs(eventTitle.hashCode() % 9000) + 1000;
        receiptNoStr = "EE-" + String.format(Locale.US, "%04d", receiptNum);
        if (tvSuccessReceiptNo != null) {
            tvSuccessReceiptNo.setText("No. " + receiptNoStr);
        }

        String currentDateStr = new SimpleDateFormat("dd MMM yyyy", Locale.US).format(new Date());
        if (tvSuccessReceiptDate != null) {
            tvSuccessReceiptDate.setText("Date: " + currentDateStr);
        }

        if (tvSuccessEventTitle != null) {
            tvSuccessEventTitle.setText(eventTitle);
        }

        String guestsText = eventGuests.endsWith("guests") ? eventGuests : (eventGuests + " guests");
        String metaText = eventDateTime + " · " + guestsText + " · " + eventLocation;
        if (tvSuccessEventMeta != null) {
            tvSuccessEventMeta.setText(metaText);
        }

        List<ExpenseItem> expenses = BudgetStore.getEventExpenses(this, eventTitle, totalBudget);
        int totalSpent = BudgetStore.calculateTotalSpent(expenses);
        int advancePaid = (int) Math.round(totalSpent * 0.60);
        int balanceDue = Math.max(0, totalSpent - advancePaid);

        if (tvSuccessTotal != null) {
            tvSuccessTotal.setText(String.format(Locale.US, "Rs. %,d", totalSpent));
        }
        if (tvSuccessAdvance != null) {
            tvSuccessAdvance.setText(String.format(Locale.US, "Rs. %,d", advancePaid));
        }
        if (tvSuccessBalance != null) {
            tvSuccessBalance.setText(String.format(Locale.US, "Rs. %,d", balanceDue));
        }

        populateItemTable(expenses);
    }

    private void populateItemTable(List<ExpenseItem> expenses) {
        if (containerSuccessItems == null) {
            return;
        }
        containerSuccessItems.removeAllViews();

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

            containerSuccessItems.addView(row);
        }
    }
}