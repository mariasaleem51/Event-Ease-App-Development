package com.example.eventease;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;
import java.util.Locale;

/**
 * Screen 2: Displays Recommended AI Plans matching user event preferences.
 * Uses exact 3-plan weighted algorithm from EventEaseAiRepository.
 */
public class AiRecommendedPlansActivity extends AppCompatActivity {

    public static final String EXTRA_EVENT = "extra_event";
    public static final String EXTRA_THEME = "extra_theme";
    public static final String EXTRA_VENUE = "extra_venue";

    private View btnBackAiRecommended;
    private TextView tvPillType;
    private TextView tvPillTheme;
    private TextView tvPillVenue;
    private LinearLayout containerRecommendedPlansCards;
    private Button btnChangePreferences;

    private String selectedEvent = "Birthday";
    private String selectedTheme = "Floral";
    private String selectedVenue = "Outdoor";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_recommended_plans);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        readIntentExtras();
        bindViews();
        setupNavigation();
        renderPreferencePills();
        renderPlanCards();
    }

    private void readIntentExtras() {
        Intent intent = getIntent();
        if (intent != null) {
            if (intent.hasExtra(EXTRA_EVENT)) selectedEvent = intent.getStringExtra(EXTRA_EVENT);
            if (intent.hasExtra(EXTRA_THEME)) selectedTheme = intent.getStringExtra(EXTRA_THEME);
            if (intent.hasExtra(EXTRA_VENUE)) selectedVenue = intent.getStringExtra(EXTRA_VENUE);
        }
    }

    private void bindViews() {
        btnBackAiRecommended = findViewById(R.id.btnBackAiRecommended);
        tvPillType = findViewById(R.id.tvPillType);
        tvPillTheme = findViewById(R.id.tvPillTheme);
        tvPillVenue = findViewById(R.id.tvPillVenue);
        containerRecommendedPlansCards = findViewById(R.id.containerRecommendedPlansCards);
        btnChangePreferences = findViewById(R.id.btnChangePreferences);
    }

    private void setupNavigation() {
        if (btnBackAiRecommended != null) {
            btnBackAiRecommended.setOnClickListener(v -> finish());
        }
        if (btnChangePreferences != null) {
            btnChangePreferences.setOnClickListener(v -> finish());
        }
    }

    private void renderPreferencePills() {
        if (tvPillType != null) tvPillType.setText(selectedEvent);
        if (tvPillTheme != null) tvPillTheme.setText(selectedTheme);
        if (tvPillVenue != null) tvPillVenue.setText(selectedVenue);
    }

    private void renderPlanCards() {
        if (containerRecommendedPlansCards == null) return;
        containerRecommendedPlansCards.removeAllViews();

        float d = getResources().getDisplayMetrics().density;
        int pad = Math.round(16 * d);
        int cardGap = Math.round(14 * d);

        EventEaseAiRepository repository = EventEaseAiRepository.getInstance(this);
        List<EventEaseAiRepository.RecommendationResult> recommendations =
                repository.getRecommendations(selectedEvent, selectedTheme, selectedVenue);

        for (EventEaseAiRepository.RecommendationResult rec : recommendations) {
            EventEaseAiRepository.PlanDetails plan = rec.details;
            if (plan == null) continue;

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundResource(R.drawable.bg_card_rounded);
            card.setPadding(pad, pad, pad, pad);

            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            cardLp.bottomMargin = cardGap;
            card.setLayoutParams(cardLp);

            // Row 1: Match Badge on left, Match % on right
            LinearLayout topRow = new LinearLayout(this);
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setGravity(Gravity.CENTER_VERTICAL);

            TextView tvMatchBadge = new TextView(this);
            tvMatchBadge.setText(rec.matchTag);
            tvMatchBadge.setTextSize(11.5f);
            tvMatchBadge.setTypeface(tvMatchBadge.getTypeface(), Typeface.BOLD);
            tvMatchBadge.setTextColor(Color.parseColor(rec.tagColor));

            int badgeBg = R.drawable.bg_badge_completed;
            if ("Good match".equalsIgnoreCase(rec.matchTag)) badgeBg = R.drawable.bg_pill_active;
            else if ("Fair match".equalsIgnoreCase(rec.matchTag)) badgeBg = R.drawable.bg_badge_upcoming;
            tvMatchBadge.setBackgroundResource(badgeBg);

            int bPadH = Math.round(12 * d);
            int bPadV = Math.round(4 * d);
            tvMatchBadge.setPadding(bPadH, bPadV, bPadH, bPadV);

            LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            );
            badgeLp.weight = 1;
            tvMatchBadge.setLayoutParams(badgeLp);

            TextView tvPercent = new TextView(this);
            tvPercent.setText(rec.matchPercent + "%");
            tvPercent.setTextColor(Color.parseColor("#7B3FE4"));
            tvPercent.setTextSize(18f);
            tvPercent.setTypeface(tvPercent.getTypeface(), Typeface.BOLD);

            topRow.addView(tvMatchBadge);
            topRow.addView(tvPercent);

            // Row 2: Title
            TextView tvTitle = new TextView(this);
            tvTitle.setText(plan.planName);
            tvTitle.setTextColor(Color.parseColor("#181826"));
            tvTitle.setTextSize(16.5f);
            tvTitle.setTypeface(tvTitle.getTypeface(), Typeface.BOLD);
            LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            );
            titleLp.topMargin = Math.round(8 * d);
            tvTitle.setLayoutParams(titleLp);

            // Row 3: Description
            TextView tvSub = new TextView(this);
            tvSub.setText(plan.description);
            tvSub.setTextColor(Color.parseColor("#6E6D80"));
            tvSub.setTextSize(12.5f);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            );
            subLp.topMargin = Math.round(4 * d);
            tvSub.setLayoutParams(subLp);

            // Row 4: Cost text:
            // "About Rs. {cost_per_guest} per guest (about Rs. {cost_per_guest * typical_guests} for {typical_guests} guests) (Estimated)"
            int totalCost = plan.cost_per_guest * plan.typical_guests;
            String costText = String.format(Locale.US,
                    "About Rs. %,d per guest (about Rs. %,d for %d guests) (Estimated)",
                    plan.cost_per_guest, totalCost, plan.typical_guests);

            TextView tvCost = new TextView(this);
            tvCost.setText(costText);
            tvCost.setTextColor(Color.parseColor("#555466"));
            tvCost.setTextSize(12.5f);
            tvCost.setTypeface(tvCost.getTypeface(), Typeface.BOLD);
            LinearLayout.LayoutParams costLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            );
            costLp.topMargin = Math.round(10 * d);
            tvCost.setLayoutParams(costLp);

            // Row 5: View plan ->
            TextView tvViewPlan = new TextView(this);
            tvViewPlan.setText("View plan →");
            tvViewPlan.setTextColor(Color.parseColor("#7B3FE4"));
            tvViewPlan.setTextSize(13.5f);
            tvViewPlan.setTypeface(tvViewPlan.getTypeface(), Typeface.BOLD);
            LinearLayout.LayoutParams viewLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            );
            viewLp.topMargin = Math.round(8 * d);
            viewLp.gravity = Gravity.END;
            tvViewPlan.setLayoutParams(viewLp);

            card.addView(topRow);
            card.addView(tvTitle);
            card.addView(tvSub);
            card.addView(tvCost);
            card.addView(tvViewPlan);

            // Tapping card opens Screen 3 (AiPlanDetailsActivity)
            card.setOnClickListener(v -> {
                Intent detailsIntent = new Intent(AiRecommendedPlansActivity.this, AiPlanDetailsActivity.class);
                detailsIntent.putExtra(AiPlanDetailsActivity.EXTRA_PLAN_NAME, plan.planName);
                detailsIntent.putExtra(AiPlanDetailsActivity.EXTRA_MATCH_PERCENT, rec.matchPercent + "%");
                detailsIntent.putExtra(AiPlanDetailsActivity.EXTRA_SELECTED_EVENT, selectedEvent);
                detailsIntent.putExtra(AiPlanDetailsActivity.EXTRA_SELECTED_THEME, selectedTheme);
                detailsIntent.putExtra(AiPlanDetailsActivity.EXTRA_SELECTED_VENUE, selectedVenue);
                startActivity(detailsIntent);
            });

            containerRecommendedPlansCards.addView(card);
        }

        // Footer Text
        TextView tvFooter = new TextView(this);
        tvFooter.setText("Match % is the model's confidence from practice data. Prices are estimates.");
        tvFooter.setTextColor(Color.parseColor("#807F94"));
        tvFooter.setTextSize(11.5f);
        tvFooter.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams footerLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        footerLp.topMargin = Math.round(12 * d);
        footerLp.bottomMargin = Math.round(12 * d);
        tvFooter.setLayoutParams(footerLp);

        containerRecommendedPlansCards.addView(tvFooter);
    }
}