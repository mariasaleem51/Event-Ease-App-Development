package com.example.eventease;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Displays event names cleanly when the user taps "More" on the home dashboard,
 * omitting extra category/schedule subtitle lines.
 */
public class MoreCategoriesActivity extends AppCompatActivity {

    private static final String TAG = "MoreCategoriesActivity";
    public static final String EXTRA_USER_NAME = "extra_user_name";

    // Adjustable parameters: event names and badge/icon colors (no category/detail text shown)
    private static final boolean SHOW_SUBTITLE_TEXT = false;
    private static final String[][] EVENT_ITEMS = {
            {"Birthday Party", "#FCE4EC", "#D8436B"},
            {"Wedding", "#FFEAD8", "#E07A22"},
            {"Engagement", "#FFF3C4", "#C8961E"},
            {"Party", "#EFE9FF", "#7B3FE4"},
            {"Corporate", "#E3F2FD", "#1E88E5"},
            {"Graduation Party", "#E8F5E9", "#2E7D32"},
            {"Anniversary Dinner", "#FCE4EC", "#C2185B"}
    };

    private LinearLayout containerAllEvents;
    private Button btnBackFromMore;
    private TextView tvMoreTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_more_categories);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        btnBackFromMore = findViewById(R.id.btnBackFromMore);
        tvMoreTitle = findViewById(R.id.tvMoreTitle);
        containerAllEvents = findViewById(R.id.containerAllEvents);

        String userName = getIntent() != null ? getIntent().getStringExtra(EXTRA_USER_NAME) : null;
        if (tvMoreTitle != null) {
            if (userName != null && !userName.trim().isEmpty()) {
                tvMoreTitle.setText(userName + "'s Events");
            } else {
                tvMoreTitle.setText("Events");
            }
        }

        if (btnBackFromMore != null) {
            btnBackFromMore.setOnClickListener(view -> finish());
        }

        populateEventCards();
    }

    /**
     * Builds and adds a card row showing only the event name for each item.
     */
    private void populateEventCards() {
        if (containerAllEvents == null) {
            return;
        }
        containerAllEvents.removeAllViews();

        float density = getResources().getDisplayMetrics().density;
        int marginBottom = Math.round(10 * density);
        int padding = Math.round(14 * density);
        int badgeSize = Math.round(46 * density);
        int iconSize = Math.round(20 * density);

        for (String[] item : EVENT_ITEMS) {
            String eventName = item.length > 0 ? item[0] : "Event";
            int badgeBgColor = safeParseColor(item.length > 1 ? item[1] : "#EFE9FF", Color.parseColor("#EFE9FF"));
            int accentColor = safeParseColor(item.length > 2 ? item[2] : "#7B3FE4", Color.parseColor("#7B3FE4"));

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setBackgroundColor(Color.WHITE);
            card.setPadding(padding, padding, padding, padding);

            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            cardParams.bottomMargin = marginBottom;
            card.setLayoutParams(cardParams);

            LinearLayout badge = new LinearLayout(this);
            badge.setGravity(Gravity.CENTER);
            badge.setBackgroundColor(badgeBgColor);
            badge.setLayoutParams(new LinearLayout.LayoutParams(badgeSize, badgeSize));

            ImageView icon = new ImageView(this);
            icon.setImageResource(android.R.drawable.ic_menu_my_calendar);
            icon.setColorFilter(accentColor);
            icon.setLayoutParams(new LinearLayout.LayoutParams(iconSize, iconSize));
            badge.addView(icon);

            LinearLayout textColumn = new LinearLayout(this);
            textColumn.setOrientation(LinearLayout.VERTICAL);
            textColumn.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams textColParams = new LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
            );
            textColParams.setMarginStart(Math.round(12 * density));
            textColumn.setLayoutParams(textColParams);

            TextView tvEventName = new TextView(this);
            tvEventName.setText(eventName);
            tvEventName.setTextColor(Color.parseColor("#181826"));
            tvEventName.setTextSize(16f);
            tvEventName.setTypeface(tvEventName.getTypeface(), Typeface.BOLD);
            textColumn.addView(tvEventName);

            if (SHOW_SUBTITLE_TEXT) {
                TextView tvSubtitle = new TextView(this);
                tvSubtitle.setText(eventName);
                tvSubtitle.setTextColor(Color.parseColor("#6E6D80"));
                tvSubtitle.setTextSize(12f);
                textColumn.addView(tvSubtitle);
            }

            card.addView(badge);
            card.addView(textColumn);

            card.setClickable(true);
            card.setFocusable(true);
            card.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(MoreCategoriesActivity.this, EventDetailsActivity.class);
                intent.putExtra(EventDetailsActivity.EXTRA_EVENT_TITLE, eventName);
                intent.putExtra(EventDetailsActivity.EXTRA_EVENT_CATEGORY, eventName);
                intent.putExtra(EventDetailsActivity.EXTRA_EVENT_STATUS, "Upcoming");
                intent.putExtra(EventDetailsActivity.EXTRA_EVENT_DATE_TIME, "15 Dec 2026 · 7:00 PM");
                intent.putExtra(EventDetailsActivity.EXTRA_EVENT_LOCATION, "Islamabad Event Hall, City");
                intent.putExtra(EventDetailsActivity.EXTRA_EVENT_GUESTS, eventName.toLowerCase().contains("wedding") ? "200" : "50");
                intent.putExtra(EventDetailsActivity.EXTRA_EVENT_BUDGET, EventsListStore.getCategoryDefaultBudget(eventName));
                startActivity(intent);
            });

            containerAllEvents.addView(card);
        }
    }

    /**
     * Parses a hex color safely and returns fallbackColor if invalid.
     */
    private int safeParseColor(String hex, int fallbackColor) {
        try {
            return Color.parseColor(hex);
        } catch (IllegalArgumentException ex) {
            Log.w(TAG, "Invalid color hex: " + hex + ", using fallback", ex);
            return fallbackColor;
        }
    }
}