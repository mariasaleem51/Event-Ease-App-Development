package com.example.eventease;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Dedicated Activity displaying ONLY the receipt document image/card
 * without any action buttons at the bottom.
 */
public class ViewReceiptPhotoActivity extends AppCompatActivity {

    public static final String EXTRA_EVENT_TITLE = "extra_event_title";
    public static final String EXTRA_EVENT_DATE_TIME = "extra_event_date_time";
    public static final String EXTRA_EVENT_LOCATION = "extra_event_location";
    public static final String EXTRA_EVENT_GUESTS = "extra_event_guests";
    public static final String EXTRA_EVENT_BUDGET = "extra_event_budget";
    public static final String EXTRA_RECEIPT_NO = "extra_receipt_no";

    private FrameLayout btnBackPhotoView;
    private TextView tvPhotoReceiptNo;
    private TextView tvPhotoReceiptDate;
    private TextView tvPhotoEventTitle;
    private TextView tvPhotoEventMeta;
    private LinearLayout containerPhotoItems;
    private TextView tvPhotoTotal;
    private TextView tvPhotoAdvance;
    private TextView tvPhotoBalance;

    private String eventTitle = "Birthday Party";
    private String eventDateTime = "12 Dec 2026 · 7:00 PM";
    private String eventLocation = "Venue Name, City";
    private String eventGuests = "30";
    private int totalBudget = 50000;
    private String customReceiptNo = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_receipt_photo);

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
            String rNoExtra = getIntent().getStringExtra(EXTRA_RECEIPT_NO);
            if (rNoExtra != null && !rNoExtra.trim().isEmpty()) {
                customReceiptNo = rNoExtra.trim();
            }
        }

        bindViews();
        setupActions();
        renderReceiptPhotoData();
    }

    private void bindViews() {
        btnBackPhotoView = findViewById(R.id.btnBackPhotoView);
        tvPhotoReceiptNo = findViewById(R.id.tvPhotoReceiptNo);
        tvPhotoReceiptDate = findViewById(R.id.tvPhotoReceiptDate);
        tvPhotoEventTitle = findViewById(R.id.tvPhotoEventTitle);
        tvPhotoEventMeta = findViewById(R.id.tvPhotoEventMeta);
        containerPhotoItems = findViewById(R.id.containerPhotoItems);
        tvPhotoTotal = findViewById(R.id.tvPhotoTotal);
        tvPhotoAdvance = findViewById(R.id.tvPhotoAdvance);
        tvPhotoBalance = findViewById(R.id.tvPhotoBalance);
    }

    private void setupActions() {
        if (btnBackPhotoView != null) {
            btnBackPhotoView.setOnClickListener(v -> finish());
        }
    }

    private void renderReceiptPhotoData() {
        int receiptNum = Math.abs(eventTitle.hashCode() % 9000) + 1000;
        String rNumText = customReceiptNo != null ? customReceiptNo : ("EE-" + String.format(Locale.US, "%04d", receiptNum));
        if (!rNumText.startsWith("No. ")) {
            rNumText = "No. " + rNumText;
        }

        if (tvPhotoReceiptNo != null) {
            tvPhotoReceiptNo.setText(rNumText);
        }

        String currentDateStr = new SimpleDateFormat("dd MMM yyyy", Locale.US).format(new Date());
        if (tvPhotoReceiptDate != null) {
            tvPhotoReceiptDate.setText("Date: " + currentDateStr);
        }

        if (tvPhotoEventTitle != null) {
            tvPhotoEventTitle.setText(eventTitle);
        }

        String guestsText = eventGuests.endsWith("guests") ? eventGuests : (eventGuests + " guests");
        String metaText = eventDateTime + " · " + guestsText + " · " + eventLocation;
        if (tvPhotoEventMeta != null) {
            tvPhotoEventMeta.setText(metaText);
        }

        List<ExpenseItem> expenses = BudgetStore.getEventExpenses(this, eventTitle, totalBudget);
        int totalSpent = BudgetStore.calculateTotalSpent(expenses);
        int advancePaid = (int) Math.round(totalSpent * 0.60);
        int balanceDue = Math.max(0, totalSpent - advancePaid);

        if (tvPhotoTotal != null) {
            tvPhotoTotal.setText(String.format(Locale.US, "Rs. %,d", totalSpent));
        }
        if (tvPhotoAdvance != null) {
            tvPhotoAdvance.setText(String.format(Locale.US, "Rs. %,d", advancePaid));
        }
        if (tvPhotoBalance != null) {
            tvPhotoBalance.setText(String.format(Locale.US, "Rs. %,d", balanceDue));
        }

        populateItemTable(expenses);
    }

    private void populateItemTable(List<ExpenseItem> expenses) {
        if (containerPhotoItems == null) {
            return;
        }
        containerPhotoItems.removeAllViews();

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

            containerPhotoItems.addView(row);
        }
    }
}