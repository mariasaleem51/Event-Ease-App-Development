package com.example.eventease;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Dedicated screen opened when tapping "Edit" on a My Events card.
 */
public class EditEventActivity extends AppCompatActivity {

    public static final String EXTRA_EVENT_ID = "extra_event_id";
    public static final String EXTRA_EVENT_TITLE = "extra_event_title";
    public static final String EXTRA_EVENT_DAY = "extra_event_day";
    public static final String EXTRA_EVENT_MONTH = "extra_event_month";
    public static final String EXTRA_EVENT_SUBTITLE = "extra_event_subtitle";
    public static final String EXTRA_EVENT_STATUS = "extra_event_status";

    private ImageButton btnBackEditEvent;
    private EditText etEditEventTitle;
    private EditText etEditEventSubtitle;
    private EditText etEditEventDay;
    private EditText etEditEventMonth;
    private Button btnUpdateEvent;

    private String eventId;
    private String eventStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_event);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        btnBackEditEvent = findViewById(R.id.btnBackEditEvent);
        etEditEventTitle = findViewById(R.id.etEditEventTitle);
        etEditEventSubtitle = findViewById(R.id.etEditEventSubtitle);
        etEditEventDay = findViewById(R.id.etEditEventDay);
        etEditEventMonth = findViewById(R.id.etEditEventMonth);
        btnUpdateEvent = findViewById(R.id.btnUpdateEvent);

        if (getIntent() != null) {
            eventId = getIntent().getStringExtra(EXTRA_EVENT_ID);
            eventStatus = getIntent().getStringExtra(EXTRA_EVENT_STATUS);
            if (eventStatus == null || eventStatus.isEmpty()) {
                eventStatus = "Upcoming";
            }
            if (etEditEventTitle != null) {
                etEditEventTitle.setText(getIntent().getStringExtra(EXTRA_EVENT_TITLE));
            }
            if (etEditEventSubtitle != null) {
                etEditEventSubtitle.setText(getIntent().getStringExtra(EXTRA_EVENT_SUBTITLE));
            }
            if (etEditEventDay != null) {
                etEditEventDay.setText(getIntent().getStringExtra(EXTRA_EVENT_DAY));
            }
            if (etEditEventMonth != null) {
                etEditEventMonth.setText(getIntent().getStringExtra(EXTRA_EVENT_MONTH));
            }
        }

        if (btnBackEditEvent != null) {
            btnBackEditEvent.setOnClickListener(v -> finish());
        }

        if (btnUpdateEvent != null) {
            btnUpdateEvent.setOnClickListener(v -> {
                String title = etEditEventTitle != null ? etEditEventTitle.getText().toString().trim() : "";
                if (title.isEmpty()) {
                    title = "Updated Event";
                }
                String subtitle = etEditEventSubtitle != null ? etEditEventSubtitle.getText().toString().trim() : "";
                if (subtitle.isEmpty()) {
                    subtitle = "6:00 PM · 50 guests";
                }
                String day = etEditEventDay != null ? etEditEventDay.getText().toString().trim() : "";
                if (day.isEmpty()) {
                    day = "15";
                }
                String month = etEditEventMonth != null ? etEditEventMonth.getText().toString().trim() : "";
                if (month.isEmpty()) {
                    month = "DEC";
                }

                String id = eventId != null ? eventId : "evt_edited";
                String timePart = subtitle.contains("·") ? subtitle.split("·")[0].trim() : subtitle;
                String guestsPart = subtitle.contains("·") ? subtitle.split("·")[1].trim() : "50 guests";

                EventItem item = new EventItem(
                        id,
                        title,
                        "Event",
                        day + "/" + month,
                        day,
                        month.toUpperCase(),
                        timePart,
                        "",
                        guestsPart,
                        "",
                        subtitle,
                        eventStatus
                );

                FirebaseEventsHelper.updateEvent(this, item);

                Toast.makeText(this, "Updated: " + title, Toast.LENGTH_SHORT).show();
                finish();
            });
        }
    }
}