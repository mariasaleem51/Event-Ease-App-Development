package com.example.eventease;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

/**
 * My Events screen displaying MainActivity events and newly created events.
 * Opens EventDetailsActivity on "View Details" click while keeping filters,
 * Edit, Delete, and Home active.
 */
public class AllEventsActivity extends AppCompatActivity {

    public static final String EXTRA_USER_NAME = "extra_user_name";

    // Adjustable default detail values when card item lacks separate fields
    private static final String DEFAULT_DETAIL_LOCATION = "Venue name, City";
    private static final String DEFAULT_DETAIL_GUESTS = "30";

    private TextView chipAllEvents;
    private TextView chipUpcomingEvents;
    private TextView chipCompletedEvents;
    private LinearLayout containerMyEventsCards;
    private View navHome;

    private String activeFilter = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EventEaseThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_events);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        bindViews();
        setupFilters();
        setupBottomNav();
        loadEventsFromFirebase();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEventsFromFirebase();
    }

    private void loadEventsFromFirebase() {
        EventsListStore.loadFromPreferences(this);
        renderCards();
        FirebaseEventsHelper.fetchEvents(this, items -> renderCards());
    }

    private void bindViews() {
        chipAllEvents = findViewById(R.id.chipAllEvents);
        chipUpcomingEvents = findViewById(R.id.chipUpcomingEvents);
        chipCompletedEvents = findViewById(R.id.chipCompletedEvents);
        containerMyEventsCards = findViewById(R.id.containerMyEventsCards);
        navHome = findViewById(R.id.navHome);
    }

    private void setupFilters() {
        if (chipAllEvents != null) {
            chipAllEvents.setOnClickListener(v -> {
                activeFilter = "All";
                updateFilterStyles();
                renderCards();
            });
        }
        if (chipUpcomingEvents != null) {
            chipUpcomingEvents.setOnClickListener(v -> {
                activeFilter = "Upcoming";
                updateFilterStyles();
                renderCards();
            });
        }
        if (chipCompletedEvents != null) {
            chipCompletedEvents.setOnClickListener(v -> {
                activeFilter = "Completed";
                updateFilterStyles();
                renderCards();
            });
        }
        updateFilterStyles();
    }

    private void updateFilterStyles() {
        setChipStyle(chipAllEvents, "All".equals(activeFilter));
        setChipStyle(chipUpcomingEvents, "Upcoming".equals(activeFilter));
        setChipStyle(chipCompletedEvents, "Completed".equals(activeFilter));
    }

    private void setChipStyle(TextView chip, boolean selected) {
        if (chip == null) {
            return;
        }
        chip.setBackgroundColor(selected ? Color.parseColor("#6A35E8") : Color.WHITE);
        chip.setTextColor(selected ? Color.WHITE : Color.parseColor("#4B4A5E"));
        chip.setTypeface(chip.getTypeface(), selected ? Typeface.BOLD : Typeface.NORMAL);
    }

    private void setupBottomNav() {
        if (navHome != null) {
            navHome.setOnClickListener(v -> finish());
        }
    }

    private void renderCards() {
        if (containerMyEventsCards == null) {
            return;
        }
        containerMyEventsCards.removeAllViews();

        float d = getResources().getDisplayMetrics().density;
        int cardPad = Math.round(14 * d);
        int cardGap = Math.round(12 * d);

        List<EventsListStore.EventCardItem> items = EventsListStore.getAllItems();
        for (EventsListStore.EventCardItem event : items) {
            if (!"All".equals(activeFilter) && !activeFilter.equalsIgnoreCase(event.status)) {
                continue;
            }

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundResource(R.drawable.bg_card_rounded);
            card.setPadding(cardPad, cardPad, cardPad, cardPad);

            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            cardLp.bottomMargin = cardGap;
            card.setLayoutParams(cardLp);

            LinearLayout topRow = new LinearLayout(this);
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setGravity(Gravity.CENTER_VERTICAL);

            // Date Box with Day and clean Month abbreviation
            LinearLayout dateBox = new LinearLayout(this);
            dateBox.setOrientation(LinearLayout.VERTICAL);
            dateBox.setGravity(Gravity.CENTER);
            dateBox.setBackgroundResource(R.drawable.bg_date_box_purple);
            int boxSize = Math.round(52 * d);
            dateBox.setLayoutParams(new LinearLayout.LayoutParams(boxSize, boxSize));

            TextView tvDay = new TextView(this);
            tvDay.setText(event.day != null ? event.day : "15");
            tvDay.setTextColor(Color.parseColor("#6A35E8"));
            tvDay.setTextSize(15f);
            tvDay.setTypeface(tvDay.getTypeface(), Typeface.BOLD);

            TextView tvMonth = new TextView(this);
            tvMonth.setText(FirebaseEventsHelper.getCleanMonthName(event.month));
            tvMonth.setTextColor(Color.parseColor("#6A35E8"));
            tvMonth.setTextSize(10.5f);
            tvMonth.setTypeface(tvMonth.getTypeface(), Typeface.BOLD);

            dateBox.addView(tvDay);
            dateBox.addView(tvMonth);

            LinearLayout infoCol = new LinearLayout(this);
            infoCol.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            );
            infoLp.leftMargin = Math.round(12 * d);
            infoLp.rightMargin = Math.round(8 * d);
            infoCol.setLayoutParams(infoLp);

            TextView tvTitle = new TextView(this);
            tvTitle.setText(event.title);
            tvTitle.setTextColor(Color.parseColor("#181826"));
            tvTitle.setTextSize(16f);
            tvTitle.setTypeface(tvTitle.getTypeface(), Typeface.BOLD);

            TextView tvSub = new TextView(this);
            tvSub.setText(buildEventSubtitle(event.day, event.month, event.timeAndGuests));
            tvSub.setTextColor(Color.parseColor("#6B6A7E"));
            tvSub.setTextSize(12.5f);

            infoCol.addView(tvTitle);
            infoCol.addView(tvSub);

            TextView tvBadge = new TextView(this);
            boolean isCompleted = "Completed".equalsIgnoreCase(event.status);
            tvBadge.setText(isCompleted ? "Completed" : "Upcoming");
            tvBadge.setTextSize(11.5f);
            tvBadge.setTypeface(tvBadge.getTypeface(), Typeface.BOLD);
            tvBadge.setTextColor(isCompleted ? Color.parseColor("#138A36") : Color.parseColor("#6A35E8"));
            tvBadge.setBackgroundResource(isCompleted ? R.drawable.bg_badge_completed : R.drawable.bg_badge_upcoming);
            int bPadH = Math.round(10 * d);
            int bPadV = Math.round(4 * d);
            tvBadge.setPadding(bPadH, bPadV, bPadH, bPadV);

            topRow.addView(dateBox);
            topRow.addView(infoCol);
            topRow.addView(tvBadge);

            LinearLayout actionRow = new LinearLayout(this);
            actionRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            actLp.topMargin = Math.round(12 * d);
            actionRow.setLayoutParams(actLp);

            // View Details opens EventDetailsActivity with the selected event's details
            Button btnViewDetails = new Button(this);
            btnViewDetails.setText("View Details");
            btnViewDetails.setAllCaps(false);
            btnViewDetails.setTextSize(12f);
            btnViewDetails.setTextColor(Color.WHITE);
            btnViewDetails.setBackgroundResource(R.drawable.bg_button_primary);
            LinearLayout.LayoutParams detLp = new LinearLayout.LayoutParams(
                    0, Math.round(38 * d), 1.2f
            );
            detLp.rightMargin = Math.round(8 * d);
            btnViewDetails.setLayoutParams(detLp);
            btnViewDetails.setOnClickListener(v -> {
                Intent detailsIntent = new Intent(AllEventsActivity.this, EventDetailsActivity.class);
                detailsIntent.putExtra(EventDetailsActivity.EXTRA_EVENT_TITLE, event.title);
                detailsIntent.putExtra(EventDetailsActivity.EXTRA_EVENT_STATUS, event.status);

                FirebaseEventsHelper.EventDateInfo dateInfo = FirebaseEventsHelper.parseEventDate(event.day, event.month, event.timeAndGuests);
                String timePart = event.timeAndGuests.contains("·") ? event.timeAndGuests.split("·")[0].trim() : "6:00 PM";
                String formattedDateTime = dateInfo.formattedDate + " · " + timePart;

                detailsIntent.putExtra(EventDetailsActivity.EXTRA_EVENT_DATE_TIME, formattedDateTime);
                detailsIntent.putExtra(EventDetailsActivity.EXTRA_EVENT_LOCATION, DEFAULT_DETAIL_LOCATION);
                detailsIntent.putExtra(EventDetailsActivity.EXTRA_EVENT_GUESTS, extractGuestCount(event.timeAndGuests));
                String eventBudget = (event.budget != null && !event.budget.trim().isEmpty())
                        ? event.budget
                        : EventsListStore.getCategoryDefaultBudget(event.title);
                detailsIntent.putExtra(EventDetailsActivity.EXTRA_EVENT_BUDGET, eventBudget);
                startActivity(detailsIntent);
            });

            Button btnEdit = new Button(this);
            btnEdit.setText("Edit");
            btnEdit.setAllCaps(false);
            btnEdit.setTextSize(12f);
            btnEdit.setTextColor(Color.parseColor("#2B2A3C"));
            btnEdit.setBackgroundResource(R.drawable.bg_button_secondary);
            LinearLayout.LayoutParams editLp = new LinearLayout.LayoutParams(
                    0, Math.round(38 * d), 0.9f
            );
            editLp.rightMargin = Math.round(8 * d);
            btnEdit.setLayoutParams(editLp);
            btnEdit.setOnClickListener(v -> {
                Intent editIntent = new Intent(AllEventsActivity.this, EditEventActivity.class);
                editIntent.putExtra(EditEventActivity.EXTRA_EVENT_ID, event.id);
                editIntent.putExtra(EditEventActivity.EXTRA_EVENT_TITLE, event.title);
                editIntent.putExtra(EditEventActivity.EXTRA_EVENT_DAY, event.day);
                editIntent.putExtra(EditEventActivity.EXTRA_EVENT_MONTH, event.month);
                editIntent.putExtra(EditEventActivity.EXTRA_EVENT_SUBTITLE, event.timeAndGuests);
                editIntent.putExtra(EditEventActivity.EXTRA_EVENT_STATUS, event.status);
                startActivity(editIntent);
            });

            Button btnDelete = new Button(this);
            btnDelete.setText("Delete");
            btnDelete.setAllCaps(false);
            btnDelete.setTextSize(12f);
            btnDelete.setTextColor(Color.parseColor("#C6432B"));
            btnDelete.setBackgroundResource(R.drawable.bg_button_secondary);
            btnDelete.setLayoutParams(new LinearLayout.LayoutParams(
                    0, Math.round(38 * d), 0.9f
            ));
            btnDelete.setOnClickListener(v -> {
                FirebaseEventsHelper.deleteEvent(event.id);
                Toast.makeText(this, "Deleted: " + event.title, Toast.LENGTH_SHORT).show();
                renderCards();
            });

            actionRow.addView(btnViewDetails);
            actionRow.addView(btnEdit);
            actionRow.addView(btnDelete);

            card.addView(topRow);
            card.addView(actionRow);
            containerMyEventsCards.addView(card);
        }
    }

    private String buildEventSubtitle(String day, String month, String timeAndGuests) {
        String monthName = month;
        if (month != null) {
            month = month.trim();
            if ("01".equals(month) || "1".equals(month)) monthName = "Jan";
            else if ("02".equals(month) || "2".equals(month)) monthName = "Feb";
            else if ("03".equals(month) || "3".equals(month)) monthName = "Mar";
            else if ("04".equals(month) || "4".equals(month)) monthName = "Apr";
            else if ("05".equals(month) || "5".equals(month)) monthName = "May";
            else if ("06".equals(month) || "6".equals(month)) monthName = "Jun";
            else if ("07".equals(month) || "7".equals(month)) monthName = "Jul";
            else if ("08".equals(month) || "8".equals(month)) monthName = "Aug";
            else if ("09".equals(month) || "9".equals(month)) monthName = "Sep";
            else if ("10".equals(month)) monthName = "Oct";
            else if ("11".equals(month)) monthName = "Nov";
            else if ("12".equals(month)) monthName = "Dec";
        }
        StringBuilder sb = new StringBuilder();
        if (day != null && !day.trim().isEmpty()) {
            if (monthName != null && !monthName.trim().isEmpty()) {
                sb.append(monthName.trim()).append(" ");
            }
            sb.append(day.trim());
        }
        if (timeAndGuests != null && !timeAndGuests.trim().isEmpty()) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append(timeAndGuests.trim());
        }
        return sb.toString();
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