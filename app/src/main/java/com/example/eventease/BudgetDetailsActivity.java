package com.example.eventease;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;
import java.util.Locale;

/**
 * Event-specific Budget Tracker Activity showing individual allocated budget,
 * spent vs remaining amounts, progress bars, and distinct category breakdown rows.
 */
public class BudgetDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_EVENT_TITLE = "extra_event_title";
    public static final String EXTRA_EVENT_BUDGET = "extra_event_budget";

    private FrameLayout btnBackBudgetTracker;
    private TextView tvBudgetTrackerTitle;
    private TextView tvTotalBudgetAmount;
    private TextView tvBudgetPercentagePill;
    private ProgressBar pbBudgetProgress;
    private TextView tvSpentAmountVal;
    private TextView tvRemainingAmountVal;
    private LinearLayout containerExpenseRows;

    private String eventTitle = "Overall Budget";
    private int totalBudget = 50000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget_details);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        if (getIntent() != null) {
            String titleExtra = getIntent().getStringExtra(EXTRA_EVENT_TITLE);
            if (titleExtra != null && !titleExtra.trim().isEmpty()) {
                eventTitle = titleExtra.trim();
            }
            String budgetExtra = getIntent().getStringExtra(EXTRA_EVENT_BUDGET);
            if (budgetExtra != null && !budgetExtra.trim().isEmpty()) {
                totalBudget = BudgetStore.parseBudgetAmount(budgetExtra, -1);
            }
        }
        if (totalBudget <= 0) {
            totalBudget = BudgetStore.getEventBudget(this, eventTitle, -1);
        }

        bindViews();
        setupActions();
        renderBudgetSummary();
    }

    @Override
    protected void onResume() {
        super.onResume();
        renderBudgetSummary();
    }

    private void bindViews() {
        btnBackBudgetTracker = findViewById(R.id.btnBackBudgetTracker);
        tvBudgetTrackerTitle = findViewById(R.id.tvBudgetTrackerTitle);
        tvTotalBudgetAmount = findViewById(R.id.tvTotalBudgetAmount);
        tvBudgetPercentagePill = findViewById(R.id.tvBudgetPercentagePill);
        pbBudgetProgress = findViewById(R.id.pbBudgetProgress);
        tvSpentAmountVal = findViewById(R.id.tvSpentAmountVal);
        tvRemainingAmountVal = findViewById(R.id.tvRemainingAmountVal);
        containerExpenseRows = findViewById(R.id.containerExpenseRows);

        if (tvBudgetTrackerTitle != null && eventTitle != null && !eventTitle.isEmpty() && !"Overall Budget".equalsIgnoreCase(eventTitle)) {
            tvBudgetTrackerTitle.setText(eventTitle + " Budget");
        }
    }

    private void setupActions() {
        if (btnBackBudgetTracker != null) {
            btnBackBudgetTracker.setOnClickListener(v -> finish());
        }
    }

    private void renderBudgetSummary() {
        if (totalBudget <= 0) {
            totalBudget = BudgetStore.getEventBudget(this, eventTitle, -1);
        }
        List<ExpenseItem> expenses = BudgetStore.getEventExpenses(this, eventTitle, totalBudget);
        if (totalBudget <= 0) {
            totalBudget = BudgetStore.getEventBudget(this, eventTitle, 50000);
        }

        int spentAmount = BudgetStore.calculateTotalSpent(expenses);
        int remainingAmount = Math.max(0, totalBudget - spentAmount);
        int percentage = totalBudget > 0 ? (int) Math.round((spentAmount * 100.0) / totalBudget) : 0;

        if (tvTotalBudgetAmount != null) {
            tvTotalBudgetAmount.setText(String.format(Locale.US, "Rs. %,d", totalBudget));
        }
        if (tvSpentAmountVal != null) {
            tvSpentAmountVal.setText(String.format(Locale.US, "Rs. %,d", spentAmount));
        }
        if (tvRemainingAmountVal != null) {
            tvRemainingAmountVal.setText(String.format(Locale.US, "Rs. %,d", remainingAmount));
        }
        if (tvBudgetPercentagePill != null) {
            tvBudgetPercentagePill.setText(percentage + "%");
        }
        if (pbBudgetProgress != null) {
            pbBudgetProgress.setProgress(Math.min(percentage, 100));
        }

        populateExpenseRows(expenses, totalBudget);
    }

    private void populateExpenseRows(List<ExpenseItem> expenses, int totalBudget) {
        if (containerExpenseRows == null) {
            return;
        }
        containerExpenseRows.removeAllViews();

        float density = getResources().getDisplayMetrics().density;
        int iconBoxSize = Math.round(42 * density);
        int rowPaddingVertical = Math.round(10 * density);

        for (int i = 0; i < expenses.size(); i++) {
            ExpenseItem item = expenses.get(i);

            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setOrientation(LinearLayout.VERTICAL);
            rowLayout.setPadding(0, rowPaddingVertical, 0, rowPaddingVertical);

            // Top row with Icon, Title, and Amount
            LinearLayout topRow = new LinearLayout(this);
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setGravity(Gravity.CENTER_VERTICAL);

            // Category Icon box
            FrameLayout iconBox = new FrameLayout(this);
            iconBox.setLayoutParams(new LinearLayout.LayoutParams(iconBoxSize, iconBoxSize));
            applyCategoryIconStyle(iconBox, item.category);

            // Title
            TextView tvTitle = new TextView(this);
            tvTitle.setText(item.title != null ? item.title : item.category);
            tvTitle.setTextColor(Color.parseColor("#181826"));
            tvTitle.setTextSize(15f);
            tvTitle.setTypeface(tvTitle.getTypeface(), Typeface.BOLD);
            LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            );
            titleLp.leftMargin = Math.round(12 * density);
            titleLp.rightMargin = Math.round(8 * density);
            tvTitle.setLayoutParams(titleLp);

            // Amount
            TextView tvAmount = new TextView(this);
            tvAmount.setText(String.format(Locale.US, "Rs. %,d", item.amount));
            tvAmount.setTextColor(Color.parseColor("#807F94"));
            tvAmount.setTextSize(13f);

            topRow.addView(iconBox);
            topRow.addView(tvTitle);
            topRow.addView(tvAmount);

            // Progress bar for category share
            ProgressBar pbRow = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            LinearLayout.LayoutParams pbLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    Math.round(8 * density)
            );
            pbLp.topMargin = Math.round(8 * density);
            pbRow.setLayoutParams(pbLp);
            pbRow.setMax(totalBudget > 0 ? totalBudget : 100);
            pbRow.setProgress(item.amount);
            pbRow.setProgressTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#7B3FE4")));
            pbRow.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#EFE9FF")));

            rowLayout.addView(topRow);
            rowLayout.addView(pbRow);

            containerExpenseRows.addView(rowLayout);

            // Divider line between items
            if (i < expenses.size() - 1) {
                View divider = new View(this);
                LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        Math.round(1 * density)
                );
                divLp.topMargin = Math.round(8 * density);
                divLp.bottomMargin = Math.round(4 * density);
                divider.setLayoutParams(divLp);
                divider.setBackgroundColor(Color.parseColor("#F1EFFB"));
                containerExpenseRows.addView(divider);
            }
        }
    }

    private void applyCategoryIconStyle(FrameLayout iconBox, String category) {
        if (iconBox == null) return;
        ImageView iconView = new ImageView(this);
        int iconSize = Math.round(20 * getResources().getDisplayMetrics().density);
        FrameLayout.LayoutParams iconLp = new FrameLayout.LayoutParams(iconSize, iconSize);
        iconLp.gravity = Gravity.CENTER;
        iconView.setLayoutParams(iconLp);

        String cat = category != null ? category.toLowerCase() : "";
        if (cat.contains("venue")) {
            iconBox.setBackgroundResource(R.drawable.bg_pill_active);
            iconView.setImageResource(android.R.drawable.ic_menu_mylocation);
            iconView.setColorFilter(Color.parseColor("#7B3FE4"));
        } else if (cat.contains("food") || cat.contains("catering")) {
            iconBox.setBackgroundResource(R.drawable.bg_date_box_orange);
            iconView.setImageResource(android.R.drawable.ic_menu_compass);
            iconView.setColorFilter(Color.parseColor("#E07A22"));
        } else if (cat.contains("decor")) {
            iconBox.setBackgroundResource(R.drawable.bg_badge_completed);
            iconView.setImageResource(android.R.drawable.btn_star_big_on);
            iconView.setColorFilter(Color.parseColor("#D8436B"));
        } else {
            iconBox.setBackgroundResource(R.drawable.bg_button_secondary);
            iconView.setImageResource(android.R.drawable.ic_menu_agenda);
            iconView.setColorFilter(Color.parseColor("#6E6D80"));
        }
        iconBox.addView(iconView);
    }
}