package com.example.eventease;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.DateFormatSymbols;
import java.util.Calendar;
import java.util.List;

/**
 * CalendarActivity displaying a full interactive calendar for 2026 and 2027.
 * Users can move forward/backward month by month, select dates, view scheduled events,
 * and add new events for specific dates.
 */
public class CalendarActivity extends AppCompatActivity {

    private static final String[] MONTH_NAMES = new DateFormatSymbols().getMonths();

    private View btnBackCalendar;
    private View btnPrevMonth;
    private View btnNextMonth;
    private TextView tvMonthYearTitle;
    private GridLayout gridCalendarDays;
    private TextView tvSelectedDateHeader;
    private LinearLayout containerSelectedDateEvents;
    private Button btnAddEventForDate;

    private int currentYear = 2026;
    private int currentMonth = 0; // 0 = January
    private int selectedDay = 12;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        bindViews();
        setupNavigation();
        renderCalendar();
    }

    @Override
    protected void onResume() {
        super.onResume();
        EventsListStore.loadFromPreferences(this);
        renderCalendar();
    }

    private void bindViews() {
        btnBackCalendar = findViewById(R.id.btnBackCalendar);
        btnPrevMonth = findViewById(R.id.btnPrevMonth);
        btnNextMonth = findViewById(R.id.btnNextMonth);
        tvMonthYearTitle = findViewById(R.id.tvMonthYearTitle);
        gridCalendarDays = findViewById(R.id.gridCalendarDays);
        tvSelectedDateHeader = findViewById(R.id.tvSelectedDateHeader);
        containerSelectedDateEvents = findViewById(R.id.containerSelectedDateEvents);
        btnAddEventForDate = findViewById(R.id.btnAddEventForDate);
    }

    private void setupNavigation() {
        if (btnBackCalendar != null) {
            btnBackCalendar.setOnClickListener(v -> finish());
        }

        if (btnPrevMonth != null) {
            btnPrevMonth.setOnClickListener(v -> {
                currentMonth--;
                if (currentMonth < 0) {
                    currentMonth = 11;
                    currentYear--;
                }
                renderCalendar();
            });
        }

        if (btnNextMonth != null) {
            btnNextMonth.setOnClickListener(v -> {
                currentMonth++;
                if (currentMonth > 11) {
                    currentMonth = 0;
                    currentYear++;
                }
                renderCalendar();
            });
        }

        if (btnAddEventForDate != null) {
            btnAddEventForDate.setOnClickListener(v -> {
                Intent intent = new Intent(CalendarActivity.this, CreateEventActivity.class);
                intent.putExtra("selected_day", String.valueOf(selectedDay));
                intent.putExtra("selected_month", getShortMonthName(currentMonth));
                intent.putExtra("selected_year", String.valueOf(currentYear));
                startActivity(intent);
            });
        }
    }

    private void renderCalendar() {
        if (tvMonthYearTitle != null) {
            tvMonthYearTitle.setText(MONTH_NAMES[currentMonth] + " " + currentYear);
        }

        if (gridCalendarDays == null) return;
        gridCalendarDays.removeAllViews();

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.YEAR, currentYear);
        cal.set(Calendar.MONTH, currentMonth);
        cal.set(Calendar.DAY_OF_MONTH, 1);

        int firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1; // 0-indexed (Sun=0)
        int maxDaysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

        float density = getResources().getDisplayMetrics().density;
        int cellSize = Math.round(42 * density);

        // Add empty offset cells for days before the 1st
        for (int i = 0; i < firstDayOfWeek; i++) {
            TextView emptyView = new TextView(this);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = cellSize;
            params.columnSpec = GridLayout.spec(i, 1f);
            emptyView.setLayoutParams(params);
            gridCalendarDays.addView(emptyView);
        }

        // Add day cells 1..maxDays
        for (int day = 1; day <= maxDaysInMonth; day++) {
            final int dayNum = day;
            int colIndex = (firstDayOfWeek + day - 1) % 7;

            TextView dayTv = new TextView(this);
            dayTv.setText(String.valueOf(dayNum));
            dayTv.setGravity(Gravity.CENTER);
            dayTv.setTextSize(14f);
            dayTv.setClickable(true);
            dayTv.setFocusable(true);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = cellSize;
            params.columnSpec = GridLayout.spec(colIndex, 1f);
            params.setMargins(2, 2, 2, 2);
            dayTv.setLayoutParams(params);

            boolean isSelected = (dayNum == selectedDay);
            if (isSelected) {
                dayTv.setBackgroundResource(R.drawable.bg_chip_selected);
                dayTv.setTextColor(Color.WHITE);
                dayTv.setTypeface(dayTv.getTypeface(), Typeface.BOLD);
            } else {
                dayTv.setBackgroundResource(R.drawable.bg_pill_active);
                dayTv.setTextColor(Color.parseColor("#181826"));
            }

            dayTv.setOnClickListener(v -> {
                selectedDay = dayNum;
                renderCalendar();
            });

            gridCalendarDays.addView(dayTv);
        }

        renderSelectedDateEvents();
    }

    private void renderSelectedDateEvents() {
        String shortMonth = getShortMonthName(currentMonth);

        if (tvSelectedDateHeader != null) {
            tvSelectedDateHeader.setText("Events on " + shortMonth + " " + selectedDay + ", " + currentYear);
        }

        if (containerSelectedDateEvents == null) return;
        containerSelectedDateEvents.removeAllViews();

        float d = getResources().getDisplayMetrics().density;
        int pad = Math.round(12 * d);

        List<EventsListStore.EventCardItem> allEvents = EventsListStore.getAllItems();
        boolean found = false;

        for (EventsListStore.EventCardItem event : allEvents) {
            boolean matchesDay = String.valueOf(selectedDay).equals(event.day.trim());
            boolean matchesMonth = shortMonth.equalsIgnoreCase(event.month.trim());

            if (matchesDay && matchesMonth) {
                found = true;

                LinearLayout eventCard = new LinearLayout(this);
                eventCard.setOrientation(LinearLayout.HORIZONTAL);
                eventCard.setGravity(Gravity.CENTER_VERTICAL);
                eventCard.setBackgroundResource(R.drawable.bg_pill_active);
                eventCard.setPadding(pad, pad, pad, pad);

                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                lp.bottomMargin = Math.round(8 * d);
                eventCard.setLayoutParams(lp);

                LinearLayout infoCol = new LinearLayout(this);
                infoCol.setOrientation(LinearLayout.VERTICAL);
                LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                );
                infoCol.setLayoutParams(infoLp);

                TextView tvTitle = new TextView(this);
                tvTitle.setText(event.title);
                tvTitle.setTextColor(Color.parseColor("#181826"));
                tvTitle.setTextSize(14.5f);
                tvTitle.setTypeface(tvTitle.getTypeface(), Typeface.BOLD);

                TextView tvSub = new TextView(this);
                tvSub.setText(event.timeAndGuests);
                tvSub.setTextColor(Color.parseColor("#6E6D80"));
                tvSub.setTextSize(12f);

                infoCol.addView(tvTitle);
                infoCol.addView(tvSub);

                TextView tvBadge = new TextView(this);
                tvBadge.setText(event.status);
                tvBadge.setTextSize(11f);
                tvBadge.setTypeface(tvBadge.getTypeface(), Typeface.BOLD);
                tvBadge.setTextColor(Color.parseColor("#7B3FE4"));
                tvBadge.setBackgroundResource(R.drawable.bg_badge_upcoming);
                tvBadge.setPadding(Math.round(8 * d), Math.round(4 * d), Math.round(8 * d), Math.round(4 * d));

                eventCard.addView(infoCol);
                eventCard.addView(tvBadge);
                containerSelectedDateEvents.addView(eventCard);
            }
        }

        if (!found) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText("No events scheduled for this date.");
            tvEmpty.setTextColor(Color.parseColor("#807F94"));
            tvEmpty.setTextSize(13f);
            tvEmpty.setPadding(0, Math.round(8 * d), 0, Math.round(8 * d));
            containerSelectedDateEvents.addView(tvEmpty);
        }
    }

    private String getShortMonthName(int monthIndex) {
        String[] shortMonths = new DateFormatSymbols().getShortMonths();
        if (monthIndex >= 0 && monthIndex < shortMonths.length) {
            return shortMonths[monthIndex].toUpperCase();
        }
        return "DEC";
    }
}