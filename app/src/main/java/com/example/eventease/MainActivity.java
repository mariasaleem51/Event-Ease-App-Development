package com.example.eventease;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import java.util.List;

/**
 * MainActivity featuring smooth sliding ViewPager2 navigation.
 * - Home screen features enhanced logo, oval button styling, and only "More" category is clickable.
 * - Budget section is removed from Home screen as requested.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final String GREETING_NAME = "Maria";
    public static final String EXTRA_USER_NAME = "extra_user_name";

    private ViewPager2 viewPagerMain;

    // Bottom navigation views
    private View navHome;
    private View navEvents;
    private View navAiPlan;
    private View navVenues;
    private View navProfile;

    private FrameLayout frameNavHome;
    private FrameLayout frameNavEvents;
    private FrameLayout frameNavAiPlan;
    private FrameLayout frameNavVenues;
    private FrameLayout frameNavProfile;

    private ImageView icNavHome;
    private ImageView icNavEvents;
    private ImageView icNavAiPlan;
    private ImageView icNavVenues;
    private ImageView icNavProfile;

    private TextView tvNavHome;
    private TextView tvNavEvents;
    private TextView tvNavAiPlan;
    private TextView tvNavVenues;
    private TextView tvNavProfile;

    // Filter for Events Page
    private String eventsFilter = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        bindBottomNavViews();
        setupViewPager();
        setupBottomNavClicks();

        EventsListStore.loadFromPreferences(this);
        GuestStore.syncAllEventsGuestsToFirebase(this);
        BudgetStore.syncAllEventsBudgetsToFirebase(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        EventsListStore.loadFromPreferences(this);
        if (viewPagerMain != null && viewPagerMain.getAdapter() != null) {
            viewPagerMain.getAdapter().notifyDataSetChanged();
        }
    }

    private void bindBottomNavViews() {
        viewPagerMain = findViewById(R.id.viewPagerMain);

        navHome = findViewById(R.id.navHome);
        navEvents = findViewById(R.id.navEvents);
        navAiPlan = findViewById(R.id.navAiPlan);
        navVenues = findViewById(R.id.navVenues);
        navProfile = findViewById(R.id.navProfile);

        frameNavHome = findViewById(R.id.frameNavHome);
        frameNavEvents = findViewById(R.id.frameNavEvents);
        frameNavAiPlan = findViewById(R.id.frameNavAiPlan);
        frameNavVenues = findViewById(R.id.frameNavVenues);
        frameNavProfile = findViewById(R.id.frameNavProfile);

        icNavHome = findViewById(R.id.icNavHome);
        icNavEvents = findViewById(R.id.icNavEvents);
        icNavAiPlan = findViewById(R.id.icNavAiPlan);
        icNavVenues = findViewById(R.id.icNavVenues);
        icNavProfile = findViewById(R.id.icNavProfile);

        tvNavHome = findViewById(R.id.tvNavHome);
        tvNavEvents = findViewById(R.id.tvNavEvents);
        tvNavAiPlan = findViewById(R.id.tvNavAiPlan);
        tvNavVenues = findViewById(R.id.tvNavVenues);
        tvNavProfile = findViewById(R.id.tvNavProfile);
    }

    private void setupViewPager() {
        if (viewPagerMain == null) return;

        MainPagerAdapter adapter = new MainPagerAdapter();
        viewPagerMain.setAdapter(adapter);

        viewPagerMain.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                updateBottomNavSelection(position);
            }
        });
    }

    private void setupBottomNavClicks() {
        if (navHome != null) {
            navHome.setOnClickListener(v -> viewPagerMain.setCurrentItem(0, true));
        }
        if (navEvents != null) {
            navEvents.setOnClickListener(v -> viewPagerMain.setCurrentItem(1, true));
        }
        if (navAiPlan != null) {
            navAiPlan.setOnClickListener(v -> viewPagerMain.setCurrentItem(2, true));
        }
        if (navVenues != null) {
            navVenues.setOnClickListener(v -> viewPagerMain.setCurrentItem(3, true));
        }
        if (navProfile != null) {
            navProfile.setOnClickListener(v -> viewPagerMain.setCurrentItem(4, true));
        }
    }

    private void updateBottomNavSelection(int selectedIndex) {
        setTabState(frameNavHome, icNavHome, tvNavHome, selectedIndex == 0);
        setTabState(frameNavEvents, icNavEvents, tvNavEvents, selectedIndex == 1);
        setTabState(frameNavAiPlan, icNavAiPlan, tvNavAiPlan, selectedIndex == 2);
        setTabState(frameNavVenues, icNavVenues, tvNavVenues, selectedIndex == 3);
        setTabState(frameNavProfile, icNavProfile, tvNavProfile, selectedIndex == 4);
    }

    private void setTabState(FrameLayout frame, ImageView icon, TextView label, boolean active) {
        if (frame != null) {
            frame.setBackgroundResource(active ? R.drawable.bg_pill_active : 0);
        }
        if (icon != null) {
            icon.setColorFilter(active ? Color.parseColor("#7B3FE4") : Color.parseColor("#6E6D80"));
        }
        if (label != null) {
            label.setTextColor(active ? Color.parseColor("#7B3FE4") : Color.parseColor("#6E6D80"));
            label.setTypeface(label.getTypeface(), active ? Typeface.BOLD : Typeface.NORMAL);
        }
    }

    private void openScreen(Class<?> targetActivity) {
        try {
            Intent intent = new Intent(MainActivity.this, targetActivity);
            intent.putExtra(EXTRA_USER_NAME, GREETING_NAME);
            startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Failed to open " + targetActivity.getSimpleName(), e);
        }
    }

    /**
     * ViewPager2 Adapter managing the 5 sliding pages.
     */
    private class MainPagerAdapter extends RecyclerView.Adapter<MainPagerAdapter.PageViewHolder> {

        @Override
        public int getItemCount() {
            return 5;
        }

        @Override
        public int getItemViewType(int position) {
            return position;
        }

        @NonNull
        @Override
        public PageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            int layoutId;
            switch (viewType) {
                case 1:
                    layoutId = R.layout.layout_page_events;
                    break;
                case 2:
                    layoutId = R.layout.layout_page_ai_plan;
                    break;
                case 3:
                    layoutId = R.layout.layout_page_venues;
                    break;
                case 4:
                    layoutId = R.layout.layout_page_profile;
                    break;
                case 0:
                default:
                    layoutId = R.layout.layout_page_home;
                    break;
            }
            View view = LayoutInflater.from(parent.getContext()).inflate(layoutId, parent, false);
            return new PageViewHolder(view, viewType);
        }

        @Override
        public void onBindViewHolder(@NonNull PageViewHolder holder, int position) {
            holder.bind(position);
        }

        class PageViewHolder extends RecyclerView.ViewHolder {
            final int viewType;

            PageViewHolder(@NonNull View itemView, int viewType) {
                super(itemView);
                this.viewType = viewType;
            }

            void bind(int position) {
                switch (position) {
                    case 0:
                        bindHomePage(itemView);
                        break;
                    case 1:
                        bindEventsPage(itemView);
                        break;
                    case 2:
                    case 3:
                    case 4:
                        break;
                }
            }
        }
    }

    // --- Page 0: Home Page Binding ---
    private void bindHomePage(View view) {
        TextView tvGreeting = view.findViewById(R.id.tvGreeting);
        if (tvGreeting != null) {
            tvGreeting.setText("Hello, " + GREETING_NAME);
        }

        Button btnCreateNewEvent = view.findViewById(R.id.btnCreateNewEvent);
        if (btnCreateNewEvent != null) {
            btnCreateNewEvent.setOnClickListener(v -> openScreen(CreateEventActivity.class));
        }

        TextView tvSeeAll = view.findViewById(R.id.tvSeeAll);
        if (tvSeeAll != null) {
            tvSeeAll.setOnClickListener(v -> viewPagerMain.setCurrentItem(1, true));
        }

        // Only "More" category is clickable
        View layoutCategoryMore = view.findViewById(R.id.layoutCategoryMore);
        if (layoutCategoryMore != null) {
            layoutCategoryMore.setOnClickListener(v -> openScreen(MoreCategoriesActivity.class));
        }
    }

    // --- Page 1: Events Page Binding ---
    private void bindEventsPage(View view) {
        Button btnAddEvent = view.findViewById(R.id.btnAddEventFromEventsPage);
        if (btnAddEvent != null) {
            btnAddEvent.setOnClickListener(v -> openScreen(CreateEventActivity.class));
        }

        TextView chipAll = view.findViewById(R.id.chipPageAllEvents);
        TextView chipUpcoming = view.findViewById(R.id.chipPageUpcomingEvents);
        TextView chipCompleted = view.findViewById(R.id.chipPageCompletedEvents);

        if (chipAll != null) {
            chipAll.setOnClickListener(v -> {
                eventsFilter = "All";
                updatePageFilterChips(chipAll, chipUpcoming, chipCompleted);
                renderEventsPageCards(view);
            });
        }
        if (chipUpcoming != null) {
            chipUpcoming.setOnClickListener(v -> {
                eventsFilter = "Upcoming";
                updatePageFilterChips(chipAll, chipUpcoming, chipCompleted);
                renderEventsPageCards(view);
            });
        }
        if (chipCompleted != null) {
            chipCompleted.setOnClickListener(v -> {
                eventsFilter = "Completed";
                updatePageFilterChips(chipAll, chipUpcoming, chipCompleted);
                renderEventsPageCards(view);
            });
        }

        updatePageFilterChips(chipAll, chipUpcoming, chipCompleted);
        renderEventsPageCards(view);

        FirebaseEventsHelper.fetchEvents(this, items -> renderEventsPageCards(view));
    }

    private void updatePageFilterChips(TextView chipAll, TextView chipUpcoming, TextView chipCompleted) {
        setPageChipStyle(chipAll, "All".equals(eventsFilter));
        setPageChipStyle(chipUpcoming, "Upcoming".equals(eventsFilter));
        setPageChipStyle(chipCompleted, "Completed".equals(eventsFilter));
    }

    private void setPageChipStyle(TextView chip, boolean selected) {
        if (chip == null) return;
        chip.setBackgroundResource(selected ? R.drawable.bg_chip_selected : R.drawable.bg_chip_unselected);
        chip.setTextColor(selected ? Color.WHITE : Color.parseColor("#4B4A5E"));
        chip.setTypeface(chip.getTypeface(), selected ? Typeface.BOLD : Typeface.NORMAL);
    }

    private void renderEventsPageCards(View view) {
        LinearLayout container = view.findViewById(R.id.containerPageEventsCards);
        if (container == null) return;
        container.removeAllViews();

        float d = getResources().getDisplayMetrics().density;
        int cardPad = Math.round(14 * d);
        int cardGap = Math.round(12 * d);

        List<EventsListStore.EventCardItem> items = EventsListStore.getAllItems();
        for (EventsListStore.EventCardItem event : items) {
            if (!"All".equals(eventsFilter) && !eventsFilter.equalsIgnoreCase(event.status)) {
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

            // Icon Badge Container replacing date box
            FrameLayout iconBox = new FrameLayout(this);
            iconBox.setBackgroundResource(R.drawable.bg_logo_container);
            int boxSize = Math.round(46 * d);
            iconBox.setLayoutParams(new LinearLayout.LayoutParams(boxSize, boxSize));

            ImageView ivIcon = new ImageView(this);
            int iconSize = Math.round(26 * d);
            FrameLayout.LayoutParams iconLp = new FrameLayout.LayoutParams(iconSize, iconSize);
            iconLp.gravity = Gravity.CENTER;
            ivIcon.setLayoutParams(iconLp);
            ivIcon.setImageResource(R.drawable.ic_eventease_star_logo);
            ivIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            ivIcon.setContentDescription("Event Logo");

            iconBox.addView(ivIcon);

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
            tvBadge.setTextColor(isCompleted ? Color.parseColor("#138A36") : Color.parseColor("#7B3FE4"));
            tvBadge.setBackgroundResource(isCompleted ? R.drawable.bg_badge_completed : R.drawable.bg_badge_upcoming);
            int bPadH = Math.round(10 * d);
            int bPadV = Math.round(4 * d);
            tvBadge.setPadding(bPadH, bPadV, bPadH, bPadV);

            topRow.addView(iconBox);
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
                Intent detailsIntent = new Intent(MainActivity.this, EventDetailsActivity.class);
                detailsIntent.putExtra(EventDetailsActivity.EXTRA_EVENT_TITLE, event.title);
                detailsIntent.putExtra(EventDetailsActivity.EXTRA_EVENT_STATUS, event.status);
                detailsIntent.putExtra(
                        EventDetailsActivity.EXTRA_EVENT_DATE_TIME,
                        event.day + " " + event.month + " · " + event.timeAndGuests
                );
                detailsIntent.putExtra(EventDetailsActivity.EXTRA_EVENT_LOCATION, "Venue name, City");
                detailsIntent.putExtra(EventDetailsActivity.EXTRA_EVENT_GUESTS, "30");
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
                Intent editIntent = new Intent(MainActivity.this, EditEventActivity.class);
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
                renderEventsPageCards(view);
            });

            actionRow.addView(btnViewDetails);
            actionRow.addView(btnEdit);
            actionRow.addView(btnDelete);

            card.addView(topRow);
            card.addView(actionRow);
            container.addView(card);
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
}