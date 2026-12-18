package com.example.eventease;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

/**
 * Create Event screen linking form inputs to EventItem and FirebaseEventsHelper.
 */
public class CreateEventActivity extends AppCompatActivity {

    private static final String TAG = "CreateEventActivity";
    public static final String EXTRA_USER_NAME = "extra_user_name";

    // Adjustable category list and default values
    public static final String[] CATEGORIES = new String[]{
            "Birthday",
            "Wedding",
            "Engagement",
            "Anniversary",
            "Graduation",
            "Party",
            "Corporate Event"
    };

    private static final String DEFAULT_DAY = "15";
    private static final String DEFAULT_MONTH = "DEC";
    private static final String DEFAULT_TIME = "6:00 PM";
    private static final String DEFAULT_GUESTS = "50 guests";
    private static final String DEFAULT_STATUS = "Upcoming";

    private ImageButton btnBackCreateEvent;
    private EditText etEventName;
    private ChipGroup containerEventCategories;
    private EditText etEventDate;
    private EditText etEventTime;
    private EditText etEventLocation;
    private EditText etExpectedGuests;
    private EditText etEstimatedBudget;
    private Button btnSaveEvent;

    private String selectedCategory = CATEGORIES[0];
    private String userName = "Maria";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_event);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        if (getIntent() != null && getIntent().getStringExtra(EXTRA_USER_NAME) != null) {
            userName = getIntent().getStringExtra(EXTRA_USER_NAME);
        }

        bindViews();
        setupCategoryChips();
        setupActions();
        handlePrefillData();
    }

    private void handlePrefillData() {
        if (getIntent() == null) return;

        String prefillTitle = getIntent().getStringExtra("extra_prefill_title");
        if (prefillTitle != null && etEventName != null) {
            etEventName.setText(prefillTitle);
        }

        String prefillCategory = getIntent().getStringExtra("extra_prefill_category");
        if (prefillCategory != null) {
            for (String cat : CATEGORIES) {
                if (cat.equalsIgnoreCase(prefillCategory)) {
                    selectedCategory = cat;
                    break;
                }
            }
            updateChipsStyle();
        }

        String prefillGuests = getIntent().getStringExtra("extra_prefill_guests");
        if (prefillGuests != null && etExpectedGuests != null) {
            etExpectedGuests.setText(prefillGuests);
        }

        String prefillBudget = getIntent().getStringExtra("extra_prefill_budget");
        if (prefillBudget != null && etEstimatedBudget != null) {
            etEstimatedBudget.setText(prefillBudget);
        }

        String prefillLocation = getIntent().getStringExtra("extra_prefill_location");
        if (prefillLocation != null && etEventLocation != null) {
            etEventLocation.setText(prefillLocation);
        }
    }

    private void bindViews() {
        btnBackCreateEvent = findViewById(R.id.btnBackCreateEvent);
        etEventName = findViewById(R.id.etEventName);
        containerEventCategories = findViewById(R.id.containerEventCategories);
        etEventDate = findViewById(R.id.etEventDate);
        etEventTime = findViewById(R.id.etEventTime);
        etEventLocation = findViewById(R.id.etEventLocation);
        etExpectedGuests = findViewById(R.id.etExpectedGuests);
        etEstimatedBudget = findViewById(R.id.etEstimatedBudget);
        btnSaveEvent = findViewById(R.id.btnSaveEvent);
    }

    private void setupCategoryChips() {
        if (containerEventCategories == null) {
            return;
        }
        containerEventCategories.removeAllViews();

        for (int i = 0; i < CATEGORIES.length; i++) {
            String category = CATEGORIES[i];
            Chip chip = new Chip(this);
            chip.setText(category);
            chip.setCheckable(true);
            chip.setClickable(true);
            chip.setChecked(i == 0);
            if (i == 0) {
                selectedCategory = category;
            }
            applyChipStyle(chip, chip.isChecked());

            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    selectedCategory = category;
                    updateChipsStyle();
                }
            });

            containerEventCategories.addView(chip);
        }
    }

    private void updateChipsStyle() {
        if (containerEventCategories == null) {
            return;
        }
        for (int i = 0; i < containerEventCategories.getChildCount(); i++) {
            if (containerEventCategories.getChildAt(i) instanceof Chip) {
                Chip chip = (Chip) containerEventCategories.getChildAt(i);
                applyChipStyle(chip, chip.getText().toString().equals(selectedCategory));
            }
        }
    }

    private void applyChipStyle(Chip chip, boolean selected) {
        chip.setTextColor(selected ? Color.WHITE : Color.parseColor("#262538"));
        chip.setChipBackgroundColor(
                ColorStateList.valueOf(selected ? Color.parseColor("#7B3FE4") : Color.parseColor("#F1EFFB"))
        );
    }

    private void setupActions() {
        if (btnBackCreateEvent != null) {
            btnBackCreateEvent.setOnClickListener(v -> finish());
        }

        if (btnSaveEvent != null) {
            btnSaveEvent.setOnClickListener(v -> saveEventViaHelper());
        }
    }

    /**
     * Creates an EventItem from form inputs and saves it through FirebaseEventsHelper.
     */
    private void saveEventViaHelper() {
        try {
            String rawTitle = etEventName != null ? etEventName.getText().toString().trim() : "";
            String title = rawTitle.isEmpty() ? (selectedCategory + " Event") : rawTitle;

            String rawDate = etEventDate != null ? etEventDate.getText().toString().trim() : "";
            String rawTime = etEventTime != null ? etEventTime.getText().toString().trim() : "";
            String timePart = rawTime.isEmpty() ? DEFAULT_TIME : rawTime;

            String location = etEventLocation != null ? etEventLocation.getText().toString().trim() : "";
            String rawGuests = etExpectedGuests != null ? etExpectedGuests.getText().toString().trim() : "";
            String guestsPart = rawGuests.isEmpty()
                    ? DEFAULT_GUESTS
                    : (rawGuests.endsWith("guests") ? rawGuests : rawGuests + " guests");

            int guestCount = 50;
            try {
                String cleanGuests = guestsPart.replaceAll("[^0-9]", "").trim();
                if (!cleanGuests.isEmpty()) {
                    guestCount = Integer.parseInt(cleanGuests);
                }
            } catch (Exception ignored) {
            }

            GuestStore.getGuests(this, title, guestCount);

            String rawBudget = etEstimatedBudget != null ? etEstimatedBudget.getText().toString().trim() : "";
            int parsedBudget = BudgetStore.parseBudgetAmount(rawBudget, -1);
            if (parsedBudget <= 0) {
                parsedBudget = BudgetStore.getDefaultBudgetForTitle(title);
            }
            String budget = String.format(java.util.Locale.US, "Rs. %,d", parsedBudget);
            BudgetStore.saveEventBudget(this, title, parsedBudget);

            FirebaseEventsHelper.EventDateInfo dateInfo = FirebaseEventsHelper.parseEventDate("", "", rawDate);
            String day = String.format(java.util.Locale.US, "%02d", dateInfo.day);
            String month = dateInfo.monthStr.toUpperCase();
            String formattedFullDate = dateInfo.formattedDate;

            String timeAndGuests = timePart + " · " + guestsPart;

            EventItem item = new EventItem(
                    null,
                    title,
                    selectedCategory,
                    formattedFullDate,
                    day,
                    month,
                    timePart,
                    location,
                    guestsPart,
                    budget,
                    timeAndGuests,
                    DEFAULT_STATUS
            );

            FirebaseEventsHelper.saveEvent(this, item);
            SoundEffectsHelper.playSuccessTring(this);
            Toast.makeText(this, "Saved: " + title, Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(CreateEventActivity.this, AllEventsActivity.class);
            intent.putExtra(AllEventsActivity.EXTRA_USER_NAME, userName);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e(TAG, "Error saving event", e);
            Toast.makeText(this, "Could not save event", Toast.LENGTH_SHORT).show();
        }
    }
}