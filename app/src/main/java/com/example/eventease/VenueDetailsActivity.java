package com.example.eventease;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

/**
 * Venue Details Screen displaying full capacity, pricing, description, location,
 * photo preview, and "Use This Venue" button that prefills CreateEventActivity.
 */
public class VenueDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_VENUE_ID = "extra_venue_id";
    public static final String EXTRA_VENUE_NAME = "extra_venue_name";
    public static final String EXTRA_VENUE_LOCATION = "extra_venue_location";
    public static final String EXTRA_VENUE_CAPACITY = "extra_venue_capacity";
    public static final String EXTRA_VENUE_PRICE = "extra_venue_price";
    public static final String EXTRA_VENUE_DESC = "extra_venue_desc";
    public static final String EXTRA_VENUE_IMAGE = "extra_venue_image";

    private FrameLayout btnBackVenueDetails;
    private ImageView ivVenueDetailsPhoto;
    private TextView tvVenueDetailsImgLabel;
    private TextView tvVenueDetailsName;
    private TextView tvVenueDetailsSubLoc;
    private TextView tvVenueDetailsCapacity;
    private TextView tvVenueDetailsPrice;
    private TextView tvVenueDetailsDescription;
    private TextView tvVenueDetailsFullLocation;
    private Button btnUseThisVenue;

    private String venueId = "v1";
    private String venueName = "Rose Garden Banquet";
    private String venueLocation = "Bahria Town, Rawalpindi";
    private int venueCapacity = 250;
    private int venuePrice = 85000;
    private String venueDescription = "Spacious banquet hall suitable for weddings, birthdays and family events.";
    private String venueImageName = "rose_garden";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_venue_details);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        readIntentExtras();
        bindViews();
        setupActions();
        renderVenueData();
    }

    private void readIntentExtras() {
        Intent intent = getIntent();
        if (intent != null) {
            if (intent.hasExtra(EXTRA_VENUE_ID)) venueId = intent.getStringExtra(EXTRA_VENUE_ID);
            if (intent.hasExtra(EXTRA_VENUE_NAME)) venueName = intent.getStringExtra(EXTRA_VENUE_NAME);
            if (intent.hasExtra(EXTRA_VENUE_LOCATION)) venueLocation = intent.getStringExtra(EXTRA_VENUE_LOCATION);
            if (intent.hasExtra(EXTRA_VENUE_CAPACITY)) venueCapacity = intent.getIntExtra(EXTRA_VENUE_CAPACITY, 250);
            if (intent.hasExtra(EXTRA_VENUE_PRICE)) venuePrice = intent.getIntExtra(EXTRA_VENUE_PRICE, 85000);
            if (intent.hasExtra(EXTRA_VENUE_DESC)) venueDescription = intent.getStringExtra(EXTRA_VENUE_DESC);
            if (intent.hasExtra(EXTRA_VENUE_IMAGE)) venueImageName = intent.getStringExtra(EXTRA_VENUE_IMAGE);
        }
    }

    private void bindViews() {
        btnBackVenueDetails = findViewById(R.id.btnBackVenueDetails);
        ivVenueDetailsPhoto = findViewById(R.id.ivVenueDetailsPhoto);
        tvVenueDetailsImgLabel = findViewById(R.id.tvVenueDetailsImgLabel);
        tvVenueDetailsName = findViewById(R.id.tvVenueDetailsName);
        tvVenueDetailsSubLoc = findViewById(R.id.tvVenueDetailsSubLoc);
        tvVenueDetailsCapacity = findViewById(R.id.tvVenueDetailsCapacity);
        tvVenueDetailsPrice = findViewById(R.id.tvVenueDetailsPrice);
        tvVenueDetailsDescription = findViewById(R.id.tvVenueDetailsDescription);
        tvVenueDetailsFullLocation = findViewById(R.id.tvVenueDetailsFullLocation);
        btnUseThisVenue = findViewById(R.id.btnUseThisVenue);
    }

    private void setupActions() {
        if (btnBackVenueDetails != null) {
            btnBackVenueDetails.setOnClickListener(v -> finish());
        }

        if (btnUseThisVenue != null) {
            btnUseThisVenue.setOnClickListener(v -> {
                String fullLocation = venueName + ", " + venueLocation;
                Intent intent = new Intent(VenueDetailsActivity.this, CreateEventActivity.class);
                intent.putExtra("extra_prefill_location", fullLocation);
                intent.putExtra("extra_prefill_guests", String.valueOf(venueCapacity));
                intent.putExtra("extra_prefill_budget", String.valueOf(venuePrice));
                startActivity(intent);
            });
        }
    }

    private void renderVenueData() {
        if (tvVenueDetailsName != null) tvVenueDetailsName.setText(venueName);
        if (tvVenueDetailsSubLoc != null) tvVenueDetailsSubLoc.setText(venueLocation);
        if (tvVenueDetailsCapacity != null) tvVenueDetailsCapacity.setText(venueCapacity + " Guests");
        if (tvVenueDetailsPrice != null) tvVenueDetailsPrice.setText(String.format(Locale.US, "Rs. %,d", venuePrice));
        if (tvVenueDetailsDescription != null) tvVenueDetailsDescription.setText(venueDescription);
        if (tvVenueDetailsFullLocation != null) tvVenueDetailsFullLocation.setText(venueName + ", " + venueLocation);

        int imgResId = 0;
        if (venueImageName != null && !venueImageName.trim().isEmpty()) {
            imgResId = getResources().getIdentifier(venueImageName.trim(), "drawable", getPackageName());
        }

        if (imgResId != 0) {
            if (ivVenueDetailsPhoto != null) {
                ivVenueDetailsPhoto.setImageResource(imgResId);
                ivVenueDetailsPhoto.setVisibility(View.VISIBLE);
            }
            if (tvVenueDetailsImgLabel != null) {
                tvVenueDetailsImgLabel.setVisibility(View.GONE);
            }
        } else {
            if (ivVenueDetailsPhoto != null) {
                ivVenueDetailsPhoto.setVisibility(View.GONE);
            }
            if (tvVenueDetailsImgLabel != null) {
                tvVenueDetailsImgLabel.setVisibility(View.VISIBLE);
            }
        }
    }
}