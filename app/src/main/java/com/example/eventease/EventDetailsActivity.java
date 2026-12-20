package com.example.eventease;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Displays details for any selected or newly created event, shows the matching
 * drawable photo for its category/title, and keeps Edit Event, Manage Guests,
 * and View Budget Tracker inactive for now.
 */
public class EventDetailsActivity extends EventEaseBaseActivity {

    private static final String TAG = "EventDetailsActivity";

    // Adjustable intent extra keys and default values
    public static final String EXTRA_EVENT_TITLE = "extra_event_title";
    public static final String EXTRA_EVENT_CATEGORY = "extra_event_category";
    public static final String EXTRA_EVENT_STATUS = "extra_event_status";
    public static final String EXTRA_EVENT_DATE_TIME = "extra_event_date_time";
    public static final String EXTRA_EVENT_LOCATION = "extra_event_location";
    public static final String EXTRA_EVENT_GUESTS = "extra_event_guests";
    public static final String EXTRA_EVENT_BUDGET = "extra_event_budget";
    public static final String EXTRA_EVENT_SUMMARY = "extra_event_summary";
    public static final String EXTRA_CATEGORY_VIEW_ONLY = "extra_category_view_only";

    private static final String DEFAULT_TITLE = "Birthday Party";
    private static final String DEFAULT_STATUS = "Upcoming";
    private static final String DEFAULT_DATE_TIME = "12 Dec 2026 · 7:00 PM";
    private static final String DEFAULT_LOCATION = "Venue name, City";
    private static final String DEFAULT_GUESTS = "30";

    private ImageButton btnBackEventDetails;
    private ImageView ivEventDetailPhoto;
    private TextView tvDetailEventTitle;
    private TextView tvDetailEventStatus;
    private TextView tvDetailDateTime;
    private TextView tvDetailLocation;
    private TextView tvDetailGuests;
    private TextView tvDetailBudget;
    private TextView tvDetailSummary;
    private Button btnManageGuestsAction;
    private Button btnViewBudgetTrackerAction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_details);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        bindViews();
        populateEventDetails();
        setupInactiveButtons();
        setupShareButton();

        if (btnBackEventDetails != null) {
            btnBackEventDetails.setOnClickListener(v -> finish());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshGuestCountFromStore();
    }

    private void refreshGuestCountFromStore() {
        boolean isCategoryViewOnly = getIntent() != null && getIntent().getBooleanExtra(EXTRA_CATEGORY_VIEW_ONLY, false);
        if (isCategoryViewOnly) return;

        try {
            String currentTitle = tvDetailEventTitle != null ? tvDetailEventTitle.getText().toString() : "";
            if (currentTitle.isEmpty()) {
                currentTitle = getOrDefault(EXTRA_EVENT_TITLE, DEFAULT_TITLE);
            }
            int fallback = 30;
            if (tvDetailGuests != null && tvDetailGuests.getText() != null) {
                try {
                    fallback = Integer.parseInt(tvDetailGuests.getText().toString().replaceAll("[^0-9]", "").trim());
                } catch (Exception ignored) {
                }
            }
            int storeCount = GuestStore.getGuestCount(this, currentTitle, fallback);
            String count = String.valueOf(storeCount);

            if (tvDetailGuests != null) {
                tvDetailGuests.setText(count);
            }
            if (tvDetailDateTime != null) {
                String currentDt = tvDetailDateTime.getText().toString();
                if (currentDt.contains("·")) {
                    String datePart = currentDt.substring(0, currentDt.lastIndexOf("·")).trim();
                    tvDetailDateTime.setText(datePart + " · " + count + " guests");
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void bindViews() {
        btnBackEventDetails = findViewById(R.id.btnBackEventDetails);
        ivEventDetailPhoto = findViewById(R.id.ivEventDetailPhoto);
        tvDetailEventTitle = findViewById(R.id.tvDetailEventTitle);
        tvDetailEventStatus = findViewById(R.id.tvDetailEventStatus);
        tvDetailDateTime = findViewById(R.id.tvDetailDateTime);
        tvDetailLocation = findViewById(R.id.tvDetailLocation);
        tvDetailGuests = findViewById(R.id.tvDetailGuests);
        tvDetailBudget = findViewById(R.id.tvDetailBudget);
        tvDetailSummary = findViewById(R.id.tvDetailSummary);
        btnManageGuestsAction = findViewById(R.id.btnManageGuestsAction);
        btnViewBudgetTrackerAction = findViewById(R.id.btnViewBudgetTrackerAction);
    }

    private void populateEventDetails() {
        String title = getOrDefault(EXTRA_EVENT_TITLE, DEFAULT_TITLE);
        String category = getOrDefault(EXTRA_EVENT_CATEGORY, "");
        boolean isCategoryViewOnly = getIntent() != null && getIntent().getBooleanExtra(EXTRA_CATEGORY_VIEW_ONLY, false);

        if (tvDetailEventTitle != null) {
            tvDetailEventTitle.setText(title);
        }

        if (ivEventDetailPhoto != null) {
            try {
                ivEventDetailPhoto.setImageResource(resolveEventPhotoResId(category, title));
            } catch (Exception e) {
                Log.w(TAG, "Could not apply event drawable", e);
                ivEventDetailPhoto.setImageResource(R.drawable.img_party);
            }
        }

        String rawSummary = getIntent() != null ? getIntent().getStringExtra(EXTRA_EVENT_SUMMARY) : null;
        String summary = (rawSummary != null && !rawSummary.trim().isEmpty()) ? rawSummary.trim() : generateDefaultSummary(title);
        if (tvDetailSummary != null) {
            tvDetailSummary.setText(summary);
        }

        if (isCategoryViewOnly) {
            View rowDateTime = findViewById(R.id.rowDetailDateTime);
            View rowLocation = findViewById(R.id.rowDetailLocation);
            View rowGuests = findViewById(R.id.rowDetailGuests);
            View rowBudget = findViewById(R.id.rowDetailBudget);
            View cardWeather = findViewById(R.id.cardWeatherAlert);
            View btnShare = findViewById(R.id.btnShareEventSummary);
            View cardReceipt = findViewById(R.id.cardEventReceiptAction);

            if (tvDetailEventStatus != null) tvDetailEventStatus.setVisibility(View.GONE);
            if (rowDateTime != null) rowDateTime.setVisibility(View.GONE);
            if (rowLocation != null) rowLocation.setVisibility(View.GONE);
            if (rowGuests != null) rowGuests.setVisibility(View.GONE);
            if (rowBudget != null) rowBudget.setVisibility(View.GONE);
            if (btnManageGuestsAction != null) btnManageGuestsAction.setVisibility(View.GONE);
            if (btnViewBudgetTrackerAction != null) btnViewBudgetTrackerAction.setVisibility(View.GONE);
            if (cardWeather != null) cardWeather.setVisibility(View.GONE);
            if (btnShare != null) btnShare.setVisibility(View.GONE);
            if (cardReceipt != null) cardReceipt.setVisibility(View.GONE);
            return;
        }

        String status = getOrDefault(EXTRA_EVENT_STATUS, DEFAULT_STATUS);
        String dateTime = getOrDefault(EXTRA_EVENT_DATE_TIME, DEFAULT_DATE_TIME);
        String location = getOrDefault(EXTRA_EVENT_LOCATION, DEFAULT_LOCATION);

        FirebaseEventsHelper.EventDateInfo dateInfo = FirebaseEventsHelper.parseEventDate("", "", dateTime);
        String timePart = dateTime.contains("·") ? dateTime.split("·")[0].trim() : "6:00 PM";
        String fullFormattedDateTime = dateInfo.formattedDate + " · " + timePart;
        String autoStatus = FirebaseEventsHelper.calculateAutoStatus(String.valueOf(dateInfo.day), dateInfo.monthStr, dateInfo.formattedDate, status);

        String rawGuests = getIntent() != null ? getIntent().getStringExtra(EXTRA_EVENT_GUESTS) : null;
        String guests = (rawGuests != null && !rawGuests.trim().isEmpty()) ? rawGuests.trim() : extractGuestCount(dateTime);
        String budget = getOrDefault(EXTRA_EVENT_BUDGET, EventsListStore.getCategoryDefaultBudget(title));

        if (tvDetailEventStatus != null) {
            tvDetailEventStatus.setText(autoStatus);
            boolean isComp = "Completed".equalsIgnoreCase(autoStatus);
            tvDetailEventStatus.setTextColor(android.graphics.Color.parseColor(isComp ? "#138A36" : "#6A4CE8"));
            tvDetailEventStatus.setBackgroundResource(isComp ? R.drawable.bg_badge_completed : R.drawable.bg_badge_upcoming);
        }
        if (tvDetailDateTime != null) {
            tvDetailDateTime.setText(fullFormattedDateTime);
        }
        if (tvDetailLocation != null) {
            tvDetailLocation.setText(location);
        }
        if (tvDetailGuests != null) {
            tvDetailGuests.setText(guests);
        }
        if (tvDetailBudget != null) {
            tvDetailBudget.setText(budget);
        }

        setupWeatherAlert(title, location);
    }

    /**
     * Picks the drawable matching the event category or title.
     */
    private int resolveEventPhotoResId(String category, String title) {
        String combined = ((category != null ? category : "") + " " + (title != null ? title : ""))
                .trim()
                .toLowerCase();

        if (combined.contains("wedding") || combined.contains("nikah") || combined.contains("shaadi")) {
            return R.drawable.img_wedding;
        }
        if (combined.contains("birthday") || combined.contains("bday")) {
            return R.drawable.img_birthday;
        }
        if (combined.contains("anniversary") || combined.contains("aniversey")) {
            return R.drawable.img_aniversey;
        }
        if (combined.contains("engagement")) {
            return R.drawable.img_engagement;
        }
        if (combined.contains("graduation") || combined.contains("graduate")) {
            return R.drawable.img_graduation;
        }
        if (combined.contains("corporate") || combined.contains("meetup") || combined.contains("business")) {
            return R.drawable.img_corporate;
        }
        if (combined.contains("party") || combined.contains("gala")) {
            return R.drawable.img_party;
        }
        return R.drawable.img_party;
    }

    private String getOrDefault(String key, String fallback) {
        if (getIntent() != null) {
            String value = getIntent().getStringExtra(key);
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
        }
        return fallback;
    }

    /**
     * Enables Manage Guests & View Budget Tracker buttons.
     */
    private void setupInactiveButtons() {
        if (btnViewBudgetTrackerAction != null) {
            btnViewBudgetTrackerAction.setEnabled(true);
            btnViewBudgetTrackerAction.setClickable(true);
            btnViewBudgetTrackerAction.setAlpha(1.0f);
            btnViewBudgetTrackerAction.setOnClickListener(v -> {
                String eventTitle = tvDetailEventTitle != null ? tvDetailEventTitle.getText().toString() : "Birthday Party";
                String eventBudget = tvDetailBudget != null ? tvDetailBudget.getText().toString() : EventsListStore.getCategoryDefaultBudget(eventTitle);
                Intent intent = new Intent(EventDetailsActivity.this, BudgetDetailsActivity.class);
                intent.putExtra(BudgetDetailsActivity.EXTRA_EVENT_TITLE, eventTitle);
                intent.putExtra(BudgetDetailsActivity.EXTRA_EVENT_BUDGET, eventBudget);
                startActivity(intent);
            });
        }

        if (btnManageGuestsAction != null) {
            btnManageGuestsAction.setEnabled(true);
            btnManageGuestsAction.setClickable(true);
            btnManageGuestsAction.setAlpha(1.0f);
            btnManageGuestsAction.setOnClickListener(v -> {
                Intent intent = new Intent(EventDetailsActivity.this, GuestManagementActivity.class);
                intent.putExtra(GuestManagementActivity.EXTRA_EVENT_TITLE, tvDetailEventTitle != null ? tvDetailEventTitle.getText().toString() : "Birthday Party");
                intent.putExtra(GuestManagementActivity.EXTRA_TOTAL_GUESTS, tvDetailGuests != null ? tvDetailGuests.getText().toString() : "30");
                startActivity(intent);
            });
        }

        View cardReceipt = findViewById(R.id.cardEventReceiptAction);
        if (cardReceipt != null) {
            cardReceipt.setOnClickListener(v -> {
                String eventTitle = tvDetailEventTitle != null ? tvDetailEventTitle.getText().toString() : "Birthday Party";
                String eventDateTime = tvDetailDateTime != null ? tvDetailDateTime.getText().toString() : "12 Dec 2026 · 7:00 PM";
                String eventLocation = tvDetailLocation != null ? tvDetailLocation.getText().toString() : "Venue name, City";
                String eventGuests = tvDetailGuests != null ? tvDetailGuests.getText().toString() : "30";
                String eventBudget = tvDetailBudget != null ? tvDetailBudget.getText().toString() : "Rs. 50,000";

                Intent intent = new Intent(EventDetailsActivity.this, EventReceiptActivity.class);
                intent.putExtra(EventReceiptActivity.EXTRA_EVENT_TITLE, eventTitle);
                intent.putExtra(EventReceiptActivity.EXTRA_EVENT_DATE_TIME, eventDateTime);
                intent.putExtra(EventReceiptActivity.EXTRA_EVENT_LOCATION, eventLocation);
                intent.putExtra(EventReceiptActivity.EXTRA_EVENT_GUESTS, eventGuests);
                intent.putExtra(EventReceiptActivity.EXTRA_EVENT_BUDGET, eventBudget);
                startActivity(intent);
            });
        }
    }

    private void setupWeatherAlert(String title, String location) {
        TextView tvWeatherIcon = findViewById(R.id.tvWeatherIcon);
        TextView tvWeatherStatus = findViewById(R.id.tvWeatherStatus);

        String combined = ((title != null ? title : "") + " " + (location != null ? location : "")).toLowerCase();
        if (combined.contains("lawn") || combined.contains("outdoor") || combined.contains("monal") || combined.contains("garden")) {
            if (tvWeatherIcon != null) tvWeatherIcon.setText("🌤️");
            if (tvWeatherStatus != null) tvWeatherStatus.setText("Partly Cloudy & 21°C. Outdoor setup looks great!");
        } else if (combined.contains("wedding") || combined.contains("marquee")) {
            if (tvWeatherIcon != null) tvWeatherIcon.setText("☀️");
            if (tvWeatherStatus != null) tvWeatherStatus.setText("Clear Skies & 24°C expected. Pleasant evening!");
        } else {
            if (tvWeatherIcon != null) tvWeatherIcon.setText("☀️");
            if (tvWeatherStatus != null) tvWeatherStatus.setText("Clear Weather Expected. No rain warnings!");
        }
    }

    private void setupShareButton() {
        Button btnShare = findViewById(R.id.btnShareEventSummary);
        if (btnShare != null) {
            btnShare.setOnClickListener(v -> {
                String title = tvDetailEventTitle != null ? tvDetailEventTitle.getText().toString() : "Event";
                String dateTime = tvDetailDateTime != null ? tvDetailDateTime.getText().toString() : "";
                String location = tvDetailLocation != null ? tvDetailLocation.getText().toString() : "";
                String guests = tvDetailGuests != null ? tvDetailGuests.getText().toString() : "";
                String budget = tvDetailBudget != null ? tvDetailBudget.getText().toString() : "";
                String status = tvDetailEventStatus != null ? tvDetailEventStatus.getText().toString() : "";

                String shareText = "🎉 *Event Summary - EventEase*\n\n"
                        + "📌 *Event:* " + title + "\n"
                        + "📅 *Date & Time:* " + dateTime + "\n"
                        + "📍 *Location:* " + location + "\n"
                        + "👥 *Guests:* " + guests + " guests\n"
                        + "💰 *Budget:* " + budget + "\n"
                        + "🏷️ *Status:* " + status + "\n\n"
                        + "Shared via *EventEase App* 🌟";

                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Event Summary: " + title);
                shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
                startActivity(Intent.createChooser(shareIntent, "Share Event Summary via"));
            });
        }
    }

    private String generateDefaultSummary(String title) {
        if (title == null) return "Special event celebration with catering, stage decor, and guest reception.";
        String t = title.toLowerCase();

        if (t.contains("wedding") || t.contains("nikah") || t.contains("shaadi")) {
            return "Grand wedding reception featuring royal stage decor, multi-course buffet, photography, and guest reception.";
        }
        if (t.contains("birthday") || t.contains("bday")) {
            return "Special birthday celebration with cake cutting ceremony, music setup, floral decoration, and guest catering.";
        }
        if (t.contains("engagement")) {
            return "Ring ceremony celebration featuring floral stage backdrops, intimate family dinner, and photography sessions.";
        }
        if (t.contains("corporate") || t.contains("business")) {
            return "Business meetup & networking event with presentation AV setup, executive lunch, and guest seating.";
        }
        if (t.contains("party") || t.contains("gala")) {
            return "High-energy party celebration featuring DJ sound system, light effects, dance area, and refreshments.";
        }
        if (t.contains("anniversary")) {
            return "Anniversary dinner party featuring candle-light dining, floral table arrangements, and photo memory albums.";
        }
        if (t.contains("graduation")) {
            return "Graduation celebration party featuring photo booth backdrops, student reception dinner, and music.";
        }
        return "Special event celebration with catering, stage decor, photography, and guest reception.";
    }

    private String extractGuestCount(String text) {
        if (text == null) return "30";
        if (text.contains("guests")) {
            String sub = text.substring(0, text.indexOf("guests")).trim();
            String[] parts = sub.split("[^0-9]+");
            for (int i = parts.length - 1; i >= 0; i--) {
                if (!parts[i].isEmpty()) {
                    return parts[i];
                }
            }
        }
        String digits = text.replaceAll("[^0-9]", "").trim();
        return digits.isEmpty() ? "30" : digits;
    }
}