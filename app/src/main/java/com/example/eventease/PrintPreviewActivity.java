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
 * Print Preview Activity displaying the A4 document layout for printing event receipts,
 * paper settings, and system print trigger.
 */
public class PrintPreviewActivity extends AppCompatActivity {

    public static final String EXTRA_EVENT_TITLE = "extra_event_title";
    public static final String EXTRA_EVENT_DATE_TIME = "extra_event_date_time";
    public static final String EXTRA_EVENT_LOCATION = "extra_event_location";
    public static final String EXTRA_EVENT_GUESTS = "extra_event_guests";
    public static final String EXTRA_EVENT_BUDGET = "extra_event_budget";

    private FrameLayout btnBackPrintPreview;
    private TextView tvPrintReceiptNo;
    private TextView tvPrintReceiptDate;
    private TextView tvPrintEventMeta;
    private TextView tvPrintVenueMeta;
    private LinearLayout containerPrintItems;
    private TextView tvPrintTotal;
    private TextView tvPrintAdvance;
    private TextView tvPrintBalance;
    private Button btnPrintConfirm;
    private Button btnPrintCancel;

    private String eventTitle = "Birthday Party";
    private String eventDateTime = "12 Dec 2026 · 7:00 PM";
    private String eventLocation = "Venue Name, City";
    private String eventGuests = "30";
    private int totalBudget = 50000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_print_preview);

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
        renderPreviewData();
    }

    private void bindViews() {
        btnBackPrintPreview = findViewById(R.id.btnBackPrintPreview);
        tvPrintReceiptNo = findViewById(R.id.tvPrintReceiptNo);
        tvPrintReceiptDate = findViewById(R.id.tvPrintReceiptDate);
        tvPrintEventMeta = findViewById(R.id.tvPrintEventMeta);
        tvPrintVenueMeta = findViewById(R.id.tvPrintVenueMeta);
        containerPrintItems = findViewById(R.id.containerPrintItems);
        tvPrintTotal = findViewById(R.id.tvPrintTotal);
        tvPrintAdvance = findViewById(R.id.tvPrintAdvance);
        tvPrintBalance = findViewById(R.id.tvPrintBalance);
        btnPrintConfirm = findViewById(R.id.btnPrintConfirm);
        btnPrintCancel = findViewById(R.id.btnPrintCancel);
    }

    private void setupActions() {
        if (btnBackPrintPreview != null) {
            btnBackPrintPreview.setOnClickListener(v -> finish());
        }

        if (btnPrintCancel != null) {
            btnPrintCancel.setOnClickListener(v -> finish());
        }

        if (btnPrintConfirm != null) {
            btnPrintConfirm.setOnClickListener(v -> {
                Intent intent = new Intent(PrintPreviewActivity.this, PrintSuccessActivity.class);
                intent.putExtra(PrintSuccessActivity.EXTRA_EVENT_TITLE, eventTitle);
                intent.putExtra(PrintSuccessActivity.EXTRA_EVENT_DATE_TIME, eventDateTime);
                intent.putExtra(PrintSuccessActivity.EXTRA_EVENT_LOCATION, eventLocation);
                intent.putExtra(PrintSuccessActivity.EXTRA_EVENT_GUESTS, eventGuests);
                intent.putExtra(PrintSuccessActivity.EXTRA_EVENT_BUDGET, String.valueOf(totalBudget));
                startActivity(intent);
                finish();
            });
        }
    }

    private void renderPreviewData() {
        int receiptNum = Math.abs(eventTitle.hashCode() % 9000) + 1000;
        if (tvPrintReceiptNo != null) {
            tvPrintReceiptNo.setText("No. EE-" + String.format(Locale.US, "%04d", receiptNum));
        }

        String currentDateStr = new SimpleDateFormat("dd MMM yyyy", Locale.US).format(new Date());
        if (tvPrintReceiptDate != null) {
            tvPrintReceiptDate.setText("Date: " + currentDateStr);
        }

        String guestsText = eventGuests.endsWith("guests") ? eventGuests : (eventGuests + " guests");
        String dateOnly = eventDateTime.contains("·") ? eventDateTime.split("·")[0].trim() : eventDateTime;

        if (tvPrintEventMeta != null) {
            tvPrintEventMeta.setText("Event: " + eventTitle + ", " + dateOnly + ", " + guestsText);
        }

        if (tvPrintVenueMeta != null) {
            tvPrintVenueMeta.setText("Venue: " + eventLocation);
        }

        List<ExpenseItem> expenses = BudgetStore.getEventExpenses(this, eventTitle, totalBudget);
        int totalSpent = BudgetStore.calculateTotalSpent(expenses);
        int advancePaid = (int) Math.round(totalSpent * 0.60);
        int balanceDue = Math.max(0, totalSpent - advancePaid);

        if (tvPrintTotal != null) {
            tvPrintTotal.setText(String.format(Locale.US, "Rs. %,d", totalSpent));
        }
        if (tvPrintAdvance != null) {
            tvPrintAdvance.setText(String.format(Locale.US, "Rs. %,d", advancePaid));
        }
        if (tvPrintBalance != null) {
            tvPrintBalance.setText(String.format(Locale.US, "Rs. %,d", balanceDue));
        }

        populateItemTable(expenses);
    }

    private void populateItemTable(List<ExpenseItem> expenses) {
        if (containerPrintItems == null) {
            return;
        }
        containerPrintItems.removeAllViews();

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
            tvItemName.setTextSize(13.5f);

            LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            );
            tvItemName.setLayoutParams(nameLp);

            TextView tvItemAmount = new TextView(this);
            tvItemAmount.setText(String.format(Locale.US, "Rs. %,d", item.amount));
            tvItemAmount.setTextColor(Color.parseColor("#181826"));
            tvItemAmount.setTextSize(13.5f);
            tvItemAmount.setTypeface(tvItemAmount.getTypeface(), Typeface.BOLD);

            row.addView(tvItemName);
            row.addView(tvItemAmount);

            containerPrintItems.addView(row);
        }
    }
}