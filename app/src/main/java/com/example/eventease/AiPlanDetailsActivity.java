package com.example.eventease;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Screen 3: Complete AI Plan Details Screen displaying fit reasons,
 * color dots, decoration ideas, food menu, budget split, and checklist.
 * Has "Create Event with this Plan" button that prefills CreateEventActivity.
 */
public class AiPlanDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_PLAN_NAME = "extra_plan_name";
    public static final String EXTRA_MATCH_PERCENT = "extra_match_percent";
    public static final String EXTRA_SELECTED_EVENT = "extra_selected_event";
    public static final String EXTRA_SELECTED_THEME = "extra_selected_theme";
    public static final String EXTRA_SELECTED_VENUE = "extra_selected_venue";

    private View btnBackAiDetails;
    private TextView tvHeroMatchTag;
    private TextView tvHeroPlanTitle;
    private View dotColor1;
    private View dotColor2;
    private View dotColor3;

    private LinearLayout containerWhyFits;
    private LinearLayout containerDecoration;
    private LinearLayout containerFood;
    private LinearLayout containerBudgetSplit;
    private LinearLayout containerChecklist;
    private Button btnCreateEventWithPlan;

    private String planName = "";
    private String matchPercent = "95%";
    private String selectedEvent = "Birthday";
    private String selectedTheme = "Floral";
    private String selectedVenue = "Outdoor";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_plan_details);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        readIntentExtras();
        bindViews();
        setupNavigation();
        renderPlanDetails();
    }

    private void readIntentExtras() {
        Intent intent = getIntent();
        if (intent != null) {
            if (intent.hasExtra(EXTRA_PLAN_NAME)) planName = intent.getStringExtra(EXTRA_PLAN_NAME);
            if (intent.hasExtra(EXTRA_MATCH_PERCENT)) matchPercent = intent.getStringExtra(EXTRA_MATCH_PERCENT);
            if (intent.hasExtra(EXTRA_SELECTED_EVENT)) selectedEvent = intent.getStringExtra(EXTRA_SELECTED_EVENT);
            if (intent.hasExtra(EXTRA_SELECTED_THEME)) selectedTheme = intent.getStringExtra(EXTRA_SELECTED_THEME);
            if (intent.hasExtra(EXTRA_SELECTED_VENUE)) selectedVenue = intent.getStringExtra(EXTRA_SELECTED_VENUE);
        }
    }

    private void bindViews() {
        btnBackAiDetails = findViewById(R.id.btnBackAiDetails);
        tvHeroMatchTag = findViewById(R.id.tvHeroMatchTag);
        tvHeroPlanTitle = findViewById(R.id.tvHeroPlanTitle);

        dotColor1 = findViewById(R.id.dotColor1);
        dotColor2 = findViewById(R.id.dotColor2);
        dotColor3 = findViewById(R.id.dotColor3);

        containerWhyFits = findViewById(R.id.containerWhyFits);
        containerDecoration = findViewById(R.id.containerDecoration);
        containerFood = findViewById(R.id.containerFood);
        containerBudgetSplit = findViewById(R.id.containerBudgetSplit);
        containerChecklist = findViewById(R.id.containerChecklist);
        btnCreateEventWithPlan = findViewById(R.id.btnCreateEventWithPlan);
    }

    private void setupNavigation() {
        if (btnBackAiDetails != null) {
            btnBackAiDetails.setOnClickListener(v -> finish());
        }
    }

    private void renderPlanDetails() {
        EventEaseAiRepository repository = EventEaseAiRepository.getInstance(this);
        EventEaseAiRepository.PlanDetails plan = repository.getPlansMap().get(planName);

        if (plan == null) {
            // Fallback first plan in repository
            if (!repository.getPlansMap().isEmpty()) {
                plan = repository.getPlansMap().values().iterator().next();
            }
        }

        if (plan == null) return;

        final EventEaseAiRepository.PlanDetails finalPlan = plan;

        // Hero Card
        if (tvHeroMatchTag != null) {
            tvHeroMatchTag.setText("Match " + matchPercent + " · " + plan.event_type + " · " + plan.typical_guests + " guests");
        }

        if (tvHeroPlanTitle != null) {
            tvHeroPlanTitle.setText(plan.planName);
        }

        // Color Dots
        List<String> colours = plan.colours;
        if (colours != null) {
            if (colours.size() > 0 && dotColor1 != null) setDotColor(dotColor1, colours.get(0));
            if (colours.size() > 1 && dotColor2 != null) setDotColor(dotColor2, colours.get(1));
            if (colours.size() > 2 && dotColor3 != null) setDotColor(dotColor3, colours.get(2));
        }

        // Section 1: Why this plan fits you
        if (containerWhyFits != null) {
            containerWhyFits.removeAllViews();
            float d = getResources().getDisplayMetrics().density;

            boolean eventMatch = plan.event_type != null && plan.event_type.equalsIgnoreCase(selectedEvent);
            boolean themeMatch = plan.theme != null && plan.theme.equalsIgnoreCase(selectedTheme);
            boolean venueMatch = plan.venue_type != null && plan.venue_type.equalsIgnoreCase(selectedVenue);

            addFitReasonRow(containerWhyFits, (eventMatch ? "✔" : "✘") + " Event: " + plan.event_type, eventMatch, d);
            addFitReasonRow(containerWhyFits, (themeMatch ? "✔" : "✘") + " Theme: " + plan.theme, themeMatch, d);
            addFitReasonRow(containerWhyFits, (venueMatch ? "✔" : "✘") + " Venue: " + plan.venue_type, venueMatch, d);
        }

        // Section 2: Decoration Ideas
        if (containerDecoration != null && plan.decoration != null) {
            containerDecoration.removeAllViews();
            float d = getResources().getDisplayMetrics().density;
            for (String item : plan.decoration) {
                addBulletRow(containerDecoration, "✦ " + item, d);
            }
        }

        // Section 3: Food Menu
        if (containerFood != null && plan.food != null) {
            containerFood.removeAllViews();
            float d = getResources().getDisplayMetrics().density;
            for (String item : plan.food) {
                addBulletRow(containerFood, "🍴 " + item, d);
            }
        }

        // Section 4: Budget Distribution (Rs. = round(cost_per_guest * typical_guests * percent / 100, to nearest 1000))
        if (containerBudgetSplit != null && plan.budget_split != null) {
            containerBudgetSplit.removeAllViews();
            float d = getResources().getDisplayMetrics().density;

            int totalCost = plan.cost_per_guest * plan.typical_guests;
            Map<String, Integer> split = plan.budget_split;

            String[] categories = new String[]{"Venue", "Food", "Decoration", "Other"};
            for (String cat : categories) {
                int percent = split.containsKey(cat) ? split.get(cat) : 25;
                long estCatCost = Math.round((totalCost * (percent / 100.0)) / 1000.0) * 1000;
                String amtStr = String.format(Locale.US, "Rs. %,d (Estimated)", estCatCost);

                addBudgetRow(containerBudgetSplit, cat + " (" + percent + "%)", amtStr, d);
            }
        }

        // Section 5: Preparation Checklist
        if (containerChecklist != null && plan.checklist != null) {
            containerChecklist.removeAllViews();
            float d = getResources().getDisplayMetrics().density;
            for (String item : plan.checklist) {
                addBulletRow(containerChecklist, "✔ " + item, d);
            }
        }

        // Button: Create Event with this Plan
        if (btnCreateEventWithPlan != null) {
            btnCreateEventWithPlan.setOnClickListener(v -> {
                String category = finalPlan.event_type;
                if ("Corporate".equalsIgnoreCase(category)) {
                    category = "Corporate Event";
                }

                Intent createIntent = new Intent(AiPlanDetailsActivity.this, CreateEventActivity.class);
                createIntent.putExtra("extra_prefill_title", finalPlan.planName);
                createIntent.putExtra("extra_prefill_category", category);
                createIntent.putExtra("extra_prefill_guests", String.valueOf(finalPlan.typical_guests));
                createIntent.putExtra("extra_prefill_budget", String.valueOf(finalPlan.cost_per_guest * finalPlan.typical_guests));
                startActivity(createIntent);
            });
        }
    }

    private void setDotColor(View view, String hexColor) {
        try {
            GradientDrawable drawable = new GradientDrawable();
            drawable.setShape(GradientDrawable.OVAL);
            drawable.setColor(Color.parseColor(hexColor));
            view.setBackground(drawable);
        } catch (Exception ignored) {
        }
    }

    private void addFitReasonRow(LinearLayout container, String text, boolean isMatch, float density) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.parseColor(isMatch ? "#138A36" : "#C6432B"));
        tv.setTextSize(13.5f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.topMargin = Math.round(6 * density);
        tv.setLayoutParams(lp);
        container.addView(tv);
    }

    private void addBulletRow(LinearLayout container, String text, float density) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.parseColor("#555466"));
        tv.setTextSize(13.5f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.topMargin = Math.round(6 * density);
        tv.setLayoutParams(lp);
        container.addView(tv);
    }

    private void addBudgetRow(LinearLayout container, String label, String amountStr, float density) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        TextView tvLabel = new TextView(this);
        tvLabel.setText(label);
        tvLabel.setTextColor(Color.parseColor("#6E6D80"));
        tvLabel.setTextSize(13f);
        LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        );
        tvLabel.setLayoutParams(labelLp);

        TextView tvAmt = new TextView(this);
        tvAmt.setText(amountStr);
        tvAmt.setTextColor(Color.parseColor("#181826"));
        tvAmt.setTextSize(13.5f);
        tvAmt.setTypeface(tvAmt.getTypeface(), android.graphics.Typeface.BOLD);

        row.addView(tvLabel);
        row.addView(tvAmt);

        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        rowLp.topMargin = Math.round(6 * density);
        row.setLayoutParams(rowLp);

        container.addView(row);
    }
}