package com.example.eventease;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * MainActivity featuring smooth sliding ViewPager2 navigation.
 * - Home screen features enhanced logo and oval button styling.
 * - AI Plan features the 3-screen Plan Recommender workflow matching AI specs.
 * - Venues screen displays 30 real Islamabad venues with search & filter.
 * - Profile screen displays user details, real-time Dark Mode toggle, Change Password screen,
 *   and Privacy Policy.
 */
public class MainActivity extends EventEaseBaseActivity {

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

    // Selections for AI Plan Page (Screen 1)
    private String aiSelectedType = "Birthday";
    private String aiSelectedTheme = "Floral";
    private String aiSelectedVenue = "Outdoor";

    // Filter & Search for Venues Page
    private String venueFilter = "All";
    private String venueSearchQuery = "";

    // Filter & Search for Vendors Tab Page
    private String vendorTabFilter = "All";
    private String vendorTabSearchQuery = "";

    // Activity Result Launchers for Profile Photo
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<String> cameraPermissionLauncher;
    private Uri tempCameraUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EventEaseThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        try {
            if (getSupportActionBar() != null) {
                getSupportActionBar().hide();
            }
        } catch (Exception ignored) {}

        bindBottomNavViews();
        setupViewPager();
        setupBottomNavClicks();
        setupPhotoLaunchers();

        java.util.concurrent.Executors.newSingleThreadExecutor().execute(() -> {
            try {
                EventsListStore.loadFromPreferences(MainActivity.this);
                GuestStore.syncAllEventsGuestsToFirebase(MainActivity.this);
                BudgetStore.syncAllEventsBudgetsToFirebase(MainActivity.this);
            } catch (Exception e) {
                Log.w(TAG, "Store sync error", e);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        java.util.concurrent.Executors.newSingleThreadExecutor().execute(() -> {
            try {
                EventsListStore.loadFromPreferences(MainActivity.this);
            } catch (Exception e) {
                Log.w(TAG, "Resume error", e);
            }
        });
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

        if (tvNavHome != null) tvNavHome.setText(EventEaseLanguageHelper.tr(this, "Home"));
        if (tvNavEvents != null) tvNavEvents.setText(EventEaseLanguageHelper.tr(this, "Events"));
        if (tvNavAiPlan != null) tvNavAiPlan.setText(EventEaseLanguageHelper.tr(this, "AI Plan"));
        if (tvNavVenues != null) tvNavVenues.setText(EventEaseLanguageHelper.tr(this, "Venues"));
        if (tvNavProfile != null) tvNavProfile.setText(EventEaseLanguageHelper.tr(this, "Profile"));
    }

    private void setupViewPager() {
        if (viewPagerMain == null) return;

        MainPagerAdapter adapter = new MainPagerAdapter();
        viewPagerMain.setAdapter(adapter);
        viewPagerMain.setOffscreenPageLimit(4);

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
            navHome.setOnClickListener(v -> {
                SoundEffectsHelper.playTouchSound(MainActivity.this, v);
                viewPagerMain.setCurrentItem(0, true);
            });
        }
        if (navEvents != null) {
            navEvents.setOnClickListener(v -> {
                SoundEffectsHelper.playTouchSound(MainActivity.this, v);
                viewPagerMain.setCurrentItem(1, true);
            });
        }
        if (navAiPlan != null) {
            navAiPlan.setOnClickListener(v -> {
                SoundEffectsHelper.playTouchSound(MainActivity.this, v);
                viewPagerMain.setCurrentItem(2, true);
            });
        }
        if (navVenues != null) {
            navVenues.setOnClickListener(v -> {
                SoundEffectsHelper.playTouchSound(MainActivity.this, v);
                viewPagerMain.setCurrentItem(3, true);
            });
        }
        if (navProfile != null) {
            navProfile.setOnClickListener(v -> {
                SoundEffectsHelper.playTouchSound(MainActivity.this, v);
                viewPagerMain.setCurrentItem(4, true);
            });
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
                        itemView.post(() -> bindEventsPage(itemView));
                        break;
                    case 2:
                        itemView.post(() -> bindAiPlanPage(itemView));
                        break;
                    case 3:
                        itemView.post(() -> bindVenuesPage(itemView));
                        break;
                    case 4:
                        itemView.post(() -> bindProfilePage(itemView));
                        break;
                }
            }
        }
    }

    // --- Page 0: Home Page Binding ---
    private void bindHomePage(View view) {
        TextView tvGreeting = view.findViewById(R.id.tvGreeting);
        if (tvGreeting != null) {
            tvGreeting.setText(EventEaseLanguageHelper.tr(this, "Hello, ") + GREETING_NAME);
        }

        ImageView ivHomeAvatar = view.findViewById(R.id.ivHomeProfileAvatar);
        if (ivHomeAvatar != null) {
            loadProfilePhotoIntoImageView(ivHomeAvatar);
        }

        View btnProfileTop = view.findViewById(R.id.btnProfileTop);
        if (btnProfileTop != null) {
            btnProfileTop.setOnClickListener(v -> viewPagerMain.setCurrentItem(4, true));
        }

        Button btnCreateNewEvent = view.findViewById(R.id.btnCreateNewEvent);
        if (btnCreateNewEvent != null) {
            btnCreateNewEvent.setText(EventEaseLanguageHelper.tr(this, "Create New Event"));
            btnCreateNewEvent.setOnClickListener(v -> openScreen(CreateEventActivity.class));
        }

        TextView tvSeeAll = view.findViewById(R.id.tvSeeAll);
        if (tvSeeAll != null) {
            tvSeeAll.setText(EventEaseLanguageHelper.tr(this, "See All"));
            tvSeeAll.setOnClickListener(v -> viewPagerMain.setCurrentItem(1, true));
        }

        updateCountdownTimer(view);

        // Home Banner for Vendor Marketplace -> Opens VendorMarketplaceActivity
        View cardHomeVendorMarketplace = view.findViewById(R.id.cardHomeVendorMarketplace);
        if (cardHomeVendorMarketplace != null) {
            TextView tvVendorCardTitle = view.findViewById(R.id.tvVendorCardTitle);
            if (tvVendorCardTitle != null) tvVendorCardTitle.setText(EventEaseLanguageHelper.tr(this, "Vendor Marketplace"));

            TextView tvVendorCardSub = view.findViewById(R.id.tvVendorCardSub);
            if (tvVendorCardSub != null) tvVendorCardSub.setText(EventEaseLanguageHelper.tr(this, "Photographers, Caterers & Decorators"));

            TextView tvVendorCardExplore = view.findViewById(R.id.tvVendorCardExplore);
            if (tvVendorCardExplore != null) tvVendorCardExplore.setText(EventEaseLanguageHelper.tr(this, "Explore ❯"));

            cardHomeVendorMarketplace.setOnClickListener(v -> openScreen(VendorMarketplaceActivity.class));
        }

        // Category "More" -> Opens MoreCategoriesActivity
        View layoutCategoryMore = view.findViewById(R.id.layoutCategoryMore);
        if (layoutCategoryMore != null) {
            layoutCategoryMore.setOnClickListener(v -> openScreen(MoreCategoriesActivity.class));
        }
    }

    private void updateCountdownTimer(View view) {
        TextView tvTitle = view.findViewById(R.id.tvCountdownTitle);
        TextView tvTimer = view.findViewById(R.id.tvCountdownTimer);
        View cardCountdown = view.findViewById(R.id.cardCountdownTimer);
        if (tvTimer == null || cardCountdown == null) return;

        List<EventsListStore.EventCardItem> items = EventsListStore.getAllItems();
        EventsListStore.EventCardItem nextUpcoming = null;

        for (EventsListStore.EventCardItem item : items) {
            if ("Upcoming".equalsIgnoreCase(item.status)) {
                nextUpcoming = item;
                break;
            }
        }

        if (nextUpcoming == null) {
            if (tvTitle != null) tvTitle.setText("No Upcoming Events");
            tvTimer.setText("Tap + to create a new event!");
            return;
        }

        if (tvTitle != null) tvTitle.setText("⏳ " + nextUpcoming.title + " Countdown");

        FirebaseEventsHelper.EventDateInfo dateInfo = FirebaseEventsHelper.parseEventDate(nextUpcoming.day, nextUpcoming.month, "");
        java.util.Calendar target = java.util.Calendar.getInstance();
        target.set(dateInfo.year, dateInfo.monthIndex, dateInfo.day, 19, 0, 0);

        long now = System.currentTimeMillis();
        long diff = target.getTimeInMillis() - now;

        if (diff <= 0) {
            tvTimer.setText("Event Starting Today!");
        } else {
            long days = diff / (1000 * 60 * 60 * 24);
            long hours = (diff / (1000 * 60 * 60)) % 24;
            long mins = (diff / (1000 * 60)) % 60;
            tvTimer.setText(days + " Days · " + String.format(Locale.US, "%02d", hours) + " Hours · " + String.format(Locale.US, "%02d", mins) + " Mins Left");
        }
    }

    // --- Page 1: Events Page Binding ---
    private void bindEventsPage(View view) {
        Button btnAddEvent = view.findViewById(R.id.btnAddEventFromEventsPage);
        if (btnAddEvent != null) {
            btnAddEvent.setText(EventEaseLanguageHelper.tr(this, "Add Event"));
            btnAddEvent.setOnClickListener(v -> openScreen(CreateEventActivity.class));
        }

        TextView chipAll = view.findViewById(R.id.chipPageAllEvents);
        TextView chipUpcoming = view.findViewById(R.id.chipPageUpcomingEvents);
        TextView chipCompleted = view.findViewById(R.id.chipPageCompletedEvents);

        if (chipAll != null) {
            chipAll.setText(EventEaseLanguageHelper.tr(this, "All"));
            chipAll.setOnClickListener(v -> {
                eventsFilter = "All";
                updatePageFilterChips(chipAll, chipUpcoming, chipCompleted);
                renderEventsPageCards(view);
            });
        }
        if (chipUpcoming != null) {
            chipUpcoming.setText(EventEaseLanguageHelper.tr(this, "Upcoming"));
            chipUpcoming.setOnClickListener(v -> {
                eventsFilter = "Upcoming";
                updatePageFilterChips(chipAll, chipUpcoming, chipCompleted);
                renderEventsPageCards(view);
            });
        }
        if (chipCompleted != null) {
            chipCompleted.setText(EventEaseLanguageHelper.tr(this, "Completed"));
            chipCompleted.setOnClickListener(v -> {
                eventsFilter = "Completed";
                updatePageFilterChips(chipAll, chipUpcoming, chipCompleted);
                renderEventsPageCards(view);
            });
        }

        updatePageFilterChips(chipAll, chipUpcoming, chipCompleted);
        renderEventsPageCards(view);

        if (view.getTag(R.id.chipPageAllEvents) == null) {
            view.setTag(R.id.chipPageAllEvents, true);
            FirebaseEventsHelper.fetchEvents(this, items -> runOnUiThread(() -> renderEventsPageCards(view)));
        }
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
        if (view == null) return;
        LinearLayout container = view.findViewById(R.id.containerPageEventsCards);
        if (container == null) return;

        container.post(() -> {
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
            btnViewDetails.setText(EventEaseLanguageHelper.tr(this, "View Details"));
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
            btnEdit.setText(EventEaseLanguageHelper.tr(this, "Edit"));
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
            btnDelete.setText(EventEaseLanguageHelper.tr(this, "Delete"));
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
        });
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

    // --- Page 2: AI Plan Page Binding (Screen 1 - Plan Recommender) ---
    private void bindAiPlanPage(View view) {
        TextView chipTypeBirthday = view.findViewById(R.id.chipAiTypeBirthday);
        TextView chipTypeWedding = view.findViewById(R.id.chipAiTypeWedding);
        TextView chipTypeEngagement = view.findViewById(R.id.chipAiTypeEngagement);
        TextView chipTypeGraduation = view.findViewById(R.id.chipAiTypeGraduation);
        TextView chipTypeCorporate = view.findViewById(R.id.chipAiTypeCorporate);
        TextView chipTypeAnniversary = view.findViewById(R.id.chipAiTypeAnniversary);

        TextView chipThemeElegant = view.findViewById(R.id.chipAiThemeElegant);
        TextView chipThemeFloral = view.findViewById(R.id.chipAiThemeFloral);
        TextView chipThemeMinimal = view.findViewById(R.id.chipAiThemeMinimal);
        TextView chipThemeLuxury = view.findViewById(R.id.chipAiThemeLuxury);

        TextView chipVenueOutdoor = view.findViewById(R.id.chipAiVenueOutdoor);
        TextView chipVenueIndoor = view.findViewById(R.id.chipAiVenueIndoor);

        Button btnRecommend = view.findViewById(R.id.btnRecommendPlans);

        TextView[] typeChips = new TextView[]{
                chipTypeBirthday, chipTypeWedding, chipTypeEngagement,
                chipTypeGraduation, chipTypeCorporate, chipTypeAnniversary
        };

        if (chipTypeBirthday != null) chipTypeBirthday.setOnClickListener(v -> { aiSelectedType = "Birthday"; updateAiTypeChips(typeChips); });
        if (chipTypeWedding != null) chipTypeWedding.setOnClickListener(v -> { aiSelectedType = "Wedding"; updateAiTypeChips(typeChips); });
        if (chipTypeEngagement != null) chipTypeEngagement.setOnClickListener(v -> { aiSelectedType = "Engagement"; updateAiTypeChips(typeChips); });
        if (chipTypeGraduation != null) chipTypeGraduation.setOnClickListener(v -> { aiSelectedType = "Graduation"; updateAiTypeChips(typeChips); });
        if (chipTypeCorporate != null) chipTypeCorporate.setOnClickListener(v -> { aiSelectedType = "Corporate"; updateAiTypeChips(typeChips); });
        if (chipTypeAnniversary != null) chipTypeAnniversary.setOnClickListener(v -> { aiSelectedType = "Anniversary"; updateAiTypeChips(typeChips); });

        if (chipThemeElegant != null) chipThemeElegant.setOnClickListener(v -> { aiSelectedTheme = "Elegant"; updateAiThemeChips(chipThemeElegant, chipThemeFloral, chipThemeMinimal, chipThemeLuxury); });
        if (chipThemeFloral != null) chipThemeFloral.setOnClickListener(v -> { aiSelectedTheme = "Floral"; updateAiThemeChips(chipThemeElegant, chipThemeFloral, chipThemeMinimal, chipThemeLuxury); });
        if (chipThemeMinimal != null) chipThemeMinimal.setOnClickListener(v -> { aiSelectedTheme = "Minimal"; updateAiThemeChips(chipThemeElegant, chipThemeFloral, chipThemeMinimal, chipThemeLuxury); });
        if (chipThemeLuxury != null) chipThemeLuxury.setOnClickListener(v -> { aiSelectedTheme = "Luxury"; updateAiThemeChips(chipThemeElegant, chipThemeFloral, chipThemeMinimal, chipThemeLuxury); });

        if (chipVenueOutdoor != null) chipVenueOutdoor.setOnClickListener(v -> { aiSelectedVenue = "Outdoor"; updateAiVenueChips(chipVenueOutdoor, chipVenueIndoor); });
        if (chipVenueIndoor != null) chipVenueIndoor.setOnClickListener(v -> { aiSelectedVenue = "Indoor"; updateAiVenueChips(chipVenueOutdoor, chipVenueIndoor); });

        if (btnRecommend != null) {
            btnRecommend.setText(EventEaseLanguageHelper.tr(this, "Recommend Plans"));
            btnRecommend.setOnClickListener(v -> {
                String budgetStr = EventsListStore.getCategoryDefaultBudget(aiSelectedType).replaceAll("[^0-9]", "");
                if (budgetStr.isEmpty()) budgetStr = "50000";

                Intent intent = new Intent(MainActivity.this, AiRecommendedPlansActivity.class);
                intent.putExtra(AiRecommendedPlansActivity.EXTRA_EVENT, aiSelectedType);
                intent.putExtra(AiRecommendedPlansActivity.EXTRA_THEME, aiSelectedTheme);
                intent.putExtra(AiRecommendedPlansActivity.EXTRA_VENUE, aiSelectedVenue);
                startActivity(intent);
            });
        }

        updateAiTypeChips(typeChips);
        updateAiThemeChips(chipThemeElegant, chipThemeFloral, chipThemeMinimal, chipThemeLuxury);
        updateAiVenueChips(chipVenueOutdoor, chipVenueIndoor);
    }

    private void updateAiTypeChips(TextView[] chips) {
        String[] types = new String[]{"Birthday", "Wedding", "Engagement", "Graduation", "Corporate", "Anniversary"};
        for (int i = 0; i < chips.length && i < types.length; i++) {
            if (chips[i] != null) {
                setPageChipStyle(chips[i], types[i].equalsIgnoreCase(aiSelectedType));
            }
        }
    }

    private void updateAiThemeChips(TextView cE, TextView cF, TextView cM, TextView cL) {
        setPageChipStyle(cE, "Elegant".equalsIgnoreCase(aiSelectedTheme));
        setPageChipStyle(cF, "Floral".equalsIgnoreCase(aiSelectedTheme));
        setPageChipStyle(cM, "Minimal".equalsIgnoreCase(aiSelectedTheme));
        setPageChipStyle(cL, "Luxury".equalsIgnoreCase(aiSelectedTheme));
    }

    private void updateAiVenueChips(TextView cOut, TextView cIn) {
        setPageChipStyle(cOut, "Outdoor".equalsIgnoreCase(aiSelectedVenue));
        setPageChipStyle(cIn, "Indoor".equalsIgnoreCase(aiSelectedVenue));
    }

    // --- Page 3: Vendors Tab Page Binding (Photographers, Caterers, DJs, Decorators) ---
    private void bindVendorsPage(View view) {
        TextView chipAll = view.findViewById(R.id.chipTabVendorAll);
        TextView chipPhoto = view.findViewById(R.id.chipTabVendorPhoto);
        TextView chipCaterer = view.findViewById(R.id.chipTabVendorCaterer);
        TextView chipDecorator = view.findViewById(R.id.chipTabVendorDecorator);
        TextView chipDJ = view.findViewById(R.id.chipTabVendorDJ);
        EditText etSearch = view.findViewById(R.id.etVendorSearchTab);

        if (chipAll != null) chipAll.setOnClickListener(v -> { vendorTabFilter = "All"; updateVendorTabFilterChips(chipAll, chipPhoto, chipCaterer, chipDecorator, chipDJ); renderVendorsTabCards(view); });
        if (chipPhoto != null) chipPhoto.setOnClickListener(v -> { vendorTabFilter = "Photographer"; updateVendorTabFilterChips(chipAll, chipPhoto, chipCaterer, chipDecorator, chipDJ); renderVendorsTabCards(view); });
        if (chipCaterer != null) chipCaterer.setOnClickListener(v -> { vendorTabFilter = "Caterer"; updateVendorTabFilterChips(chipAll, chipPhoto, chipCaterer, chipDecorator, chipDJ); renderVendorsTabCards(view); });
        if (chipDecorator != null) chipDecorator.setOnClickListener(v -> { vendorTabFilter = "Decorator"; updateVendorTabFilterChips(chipAll, chipPhoto, chipCaterer, chipDecorator, chipDJ); renderVendorsTabCards(view); });
        if (chipDJ != null) chipDJ.setOnClickListener(v -> { vendorTabFilter = "DJ"; updateVendorTabFilterChips(chipAll, chipPhoto, chipCaterer, chipDecorator, chipDJ); renderVendorsTabCards(view); });

        if (etSearch != null && etSearch.getTag() == null) {
            etSearch.setTag("initialized");
            etSearch.addTextChangedListener(new android.text.TextWatcher() {
                private final android.os.Handler searchHandler = new android.os.Handler(android.os.Looper.getMainLooper());
                private Runnable searchRunnable;

                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (searchRunnable != null) searchHandler.removeCallbacks(searchRunnable);
                    searchRunnable = () -> {
                        vendorTabSearchQuery = s.toString().trim().toLowerCase();
                        renderVendorsTabCards(view);
                    };
                    searchHandler.postDelayed(searchRunnable, 200);
                }

                @Override
                public void afterTextChanged(android.text.Editable s) {}
            });
        }

        updateVendorTabFilterChips(chipAll, chipPhoto, chipCaterer, chipDecorator, chipDJ);
        renderVendorsTabCards(view);
    }

    private void updateVendorTabFilterChips(TextView cAll, TextView cPhoto, TextView cCat, TextView cDec, TextView cDj) {
        setPageChipStyle(cAll, "All".equalsIgnoreCase(vendorTabFilter));
        setPageChipStyle(cPhoto, "Photographer".equalsIgnoreCase(vendorTabFilter));
        setPageChipStyle(cCat, "Caterer".equalsIgnoreCase(vendorTabFilter));
        setPageChipStyle(cDec, "Decorator".equalsIgnoreCase(vendorTabFilter));
        setPageChipStyle(cDj, "DJ".equalsIgnoreCase(vendorTabFilter));
    }

    private void renderVendorsTabCards(View view) {
        LinearLayout container = view.findViewById(R.id.containerTabVendorsList);
        if (container == null) return;
        container.removeAllViews();

        float density = getResources().getDisplayMetrics().density;
        int cardMargin = Math.round(14 * density);
        int cardPadding = Math.round(14 * density);
        int imgHeight = Math.round(130 * density);

        List<VendorStore.VendorItem> vendors = VendorStore.getAllVendors();

        for (VendorStore.VendorItem vendor : vendors) {
            if (!"All".equalsIgnoreCase(vendorTabFilter) && !vendorTabFilter.equalsIgnoreCase(vendor.category)) {
                continue;
            }

            if (!vendorTabSearchQuery.isEmpty()) {
                String matchStr = (vendor.name + " " + vendor.category + " " + vendor.description).toLowerCase();
                if (!matchStr.contains(vendorTabSearchQuery)) continue;
            }

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundResource(R.drawable.bg_card_rounded);
            card.setPadding(cardPadding, cardPadding, cardPadding, cardPadding);

            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            );
            cardLp.bottomMargin = cardMargin;
            card.setLayoutParams(cardLp);

            // Clean Photo Placeholder Frame (Leaving space for user to add their own photo)
            FrameLayout imgBox = new FrameLayout(this);
            imgBox.setBackgroundResource(R.drawable.bg_venue_image_oval);
            LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, imgHeight
            );
            imgBox.setLayoutParams(imgLp);

            TextView tvPlaceholder = new TextView(this);
            tvPlaceholder.setText("📷 " + vendor.name + "\n(PHOTO PLACEHOLDER)");
            tvPlaceholder.setTextColor(Color.parseColor("#7B3FE4"));
            tvPlaceholder.setTextSize(13f);
            tvPlaceholder.setGravity(Gravity.CENTER);
            tvPlaceholder.setTypeface(tvPlaceholder.getTypeface(), Typeface.BOLD);
            FrameLayout.LayoutParams pLp = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT
            );
            pLp.gravity = Gravity.CENTER;
            tvPlaceholder.setLayoutParams(pLp);
            imgBox.addView(tvPlaceholder);

            // Details
            LinearLayout infoCol = new LinearLayout(this);
            infoCol.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            );
            infoLp.topMargin = Math.round(10 * density);
            infoCol.setLayoutParams(infoLp);

            LinearLayout titleRow = new LinearLayout(this);
            titleRow.setOrientation(LinearLayout.HORIZONTAL);
            titleRow.setGravity(Gravity.CENTER_VERTICAL);

            TextView tvName = new TextView(this);
            tvName.setText(vendor.name);
            tvName.setTextColor(Color.parseColor("#181826"));
            tvName.setTextSize(16f);
            tvName.setTypeface(tvName.getTypeface(), Typeface.BOLD);
            LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            tvName.setLayoutParams(nameLp);

            TextView tvRating = new TextView(this);
            tvRating.setText(vendor.rating);
            tvRating.setTextColor(Color.parseColor("#138A36"));
            tvRating.setTextSize(12.5f);
            tvRating.setTypeface(tvRating.getTypeface(), Typeface.BOLD);
            tvRating.setBackgroundResource(R.drawable.bg_badge_completed);
            int padH = Math.round(10 * density);
            int padV = Math.round(4 * density);
            tvRating.setPadding(padH, padV, padH, padV);

            titleRow.addView(tvName);
            titleRow.addView(tvRating);

            TextView tvSub = new TextView(this);
            tvSub.setText(vendor.category + " · " + vendor.priceRange);
            tvSub.setTextColor(Color.parseColor("#7B3FE4"));
            tvSub.setTextSize(13f);
            tvSub.setTypeface(tvSub.getTypeface(), Typeface.BOLD);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            subLp.topMargin = Math.round(4 * density);
            tvSub.setLayoutParams(subLp);

            TextView tvDesc = new TextView(this);
            tvDesc.setText(vendor.description);
            tvDesc.setTextColor(Color.parseColor("#6E6D80"));
            tvDesc.setTextSize(12.5f);
            LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            descLp.topMargin = Math.round(4 * density);
            tvDesc.setLayoutParams(descLp);

            // Action Buttons
            LinearLayout actRow = new LinearLayout(this);
            actRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            actLp.topMargin = Math.round(12 * density);
            actRow.setLayoutParams(actLp);

            Button btnCall = new Button(this);
            btnCall.setText("📞 Direct Call");
            btnCall.setAllCaps(false);
            btnCall.setTextSize(12.5f);
            btnCall.setTextColor(Color.parseColor("#2B2A3C"));
            btnCall.setBackgroundResource(R.drawable.bg_button_secondary);
            LinearLayout.LayoutParams callLp = new LinearLayout.LayoutParams(0, Math.round(40 * density), 1f);
            callLp.rightMargin = Math.round(6 * density);
            btnCall.setLayoutParams(callLp);
            btnCall.setOnClickListener(v -> {
                try {
                    Intent dialIntent = new Intent(Intent.ACTION_DIAL, android.net.Uri.parse("tel:" + vendor.phone));
                    startActivity(dialIntent);
                } catch (Exception e) {
                    Toast.makeText(this, "Calling: " + vendor.phone, Toast.LENGTH_SHORT).show();
                }
            });

            Button btnWa = new Button(this);
            btnWa.setText("💬 WhatsApp Book");
            btnWa.setAllCaps(false);
            btnWa.setTextSize(12.5f);
            btnWa.setTextColor(Color.WHITE);
            btnWa.setBackgroundResource(R.drawable.bg_button_primary);
            LinearLayout.LayoutParams waLp = new LinearLayout.LayoutParams(0, Math.round(40 * density), 1.2f);
            waLp.leftMargin = Math.round(6 * density);
            btnWa.setLayoutParams(waLp);
            btnWa.setOnClickListener(v -> {
                try {
                    String url = "https://api.whatsapp.com/send?phone=" + vendor.phone + "&text=" + android.net.Uri.encode("Hello " + vendor.name + ", I found your profile on EventEase and want to book your " + vendor.category + " services!");
                    Intent waIntent = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url));
                    startActivity(waIntent);
                } catch (Exception e) {
                    Toast.makeText(this, "Opening WhatsApp for " + vendor.name, Toast.LENGTH_SHORT).show();
                }
            });

            actRow.addView(btnCall);
            actRow.addView(btnWa);

            infoCol.addView(titleRow);
            infoCol.addView(tvSub);
            infoCol.addView(tvDesc);
            infoCol.addView(actRow);

            card.addView(imgBox);
            card.addView(infoCol);

            container.addView(card);
        }
    }

    // --- Page 3: Venues Page Binding (30 Islamabad Venues - Non Clickable Cards) ---
    private void bindVenuesPage(View view) {
        TextView chipAll = view.findViewById(R.id.chipVenueAll);
        TextView chipFavorites = view.findViewById(R.id.chipVenueFavorites);
        TextView chipCapacity = view.findViewById(R.id.chipVenueCapacity);
        TextView chipPrice = view.findViewById(R.id.chipVenuePrice);

        EditText etSearch = view.findViewById(R.id.etVenueSearch);

        if (chipAll != null) chipAll.setText(EventEaseLanguageHelper.tr(this, "All"));
        if (chipFavorites != null) chipFavorites.setText(EventEaseLanguageHelper.tr(this, "Favorites"));
        if (chipCapacity != null) chipCapacity.setText(EventEaseLanguageHelper.tr(this, "Capacity"));
        if (chipPrice != null) chipPrice.setText(EventEaseLanguageHelper.tr(this, "Price"));
        if (etSearch != null) etSearch.setHint(EventEaseLanguageHelper.tr(this, "Search venues..."));

        if (chipAll != null) {
            chipAll.setOnClickListener(v -> {
                venueFilter = "All";
                updateVenueFilterChips(chipAll, chipFavorites, chipCapacity, chipPrice);
                renderVenuesCards(view);
            });
        }
        if (chipFavorites != null) {
            chipFavorites.setOnClickListener(v -> {
                venueFilter = "Favorites";
                updateVenueFilterChips(chipAll, chipFavorites, chipCapacity, chipPrice);
                renderVenuesCards(view);
            });
        }
        if (chipCapacity != null) {
            chipCapacity.setOnClickListener(v -> {
                venueFilter = "Capacity";
                updateVenueFilterChips(chipAll, chipFavorites, chipCapacity, chipPrice);
                renderVenuesCards(view);
            });
        }
        if (chipPrice != null) {
            chipPrice.setOnClickListener(v -> {
                venueFilter = "Price";
                updateVenueFilterChips(chipAll, chipFavorites, chipCapacity, chipPrice);
                renderVenuesCards(view);
            });
        }

        if (etSearch != null && etSearch.getTag() == null) {
            etSearch.setTag("initialized");
            etSearch.addTextChangedListener(new android.text.TextWatcher() {
                private final android.os.Handler searchHandler = new android.os.Handler(android.os.Looper.getMainLooper());
                private Runnable searchRunnable;

                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (searchRunnable != null) {
                        searchHandler.removeCallbacks(searchRunnable);
                    }
                    searchRunnable = () -> {
                        venueSearchQuery = s.toString().trim().toLowerCase();
                        renderVenuesCards(view);
                    };
                    searchHandler.postDelayed(searchRunnable, 200);
                }

                @Override
                public void afterTextChanged(android.text.Editable s) {}
            });
        }

        updateVenueFilterChips(chipAll, chipFavorites, chipCapacity, chipPrice);
        renderVenuesCards(view);
        if (view.getTag(R.id.chipVenueAll) == null) {
            view.setTag(R.id.chipVenueAll, true);
            VenueStore.fetchVenuesFromFirebase(this, items -> runOnUiThread(() -> renderVenuesCards(view)));
        }
    }

    private void updateVenueFilterChips(TextView chipAll, TextView chipFav, TextView chipCap, TextView chipPrice) {
        setPageChipStyle(chipAll, "All".equalsIgnoreCase(venueFilter));
        setPageChipStyle(chipFav, "Favorites".equalsIgnoreCase(venueFilter));
        setPageChipStyle(chipCap, "Capacity".equalsIgnoreCase(venueFilter));
        setPageChipStyle(chipPrice, "Price".equalsIgnoreCase(venueFilter));
    }

    private static final java.util.Map<String, Integer> VENUE_IMAGE_MAP = new java.util.HashMap<>();
    static {
        VENUE_IMAGE_MAP.put("serena", R.drawable.serena);
        VENUE_IMAGE_MAP.put("monal", R.drawable.monal);
        VENUE_IMAGE_MAP.put("marriot_marquee", R.drawable.marriot_marquee);
        VENUE_IMAGE_MAP.put("islmabaad_club_lawn", R.drawable.islmabaad_club_lawn);
        VENUE_IMAGE_MAP.put("gun_and_country_club", R.drawable.gun_and_country_club);
        VENUE_IMAGE_MAP.put("aura_grand_marquee", R.drawable.aura_grand_marquee);
        VENUE_IMAGE_MAP.put("harwan_marquee", R.drawable.harwan_marquee);
        VENUE_IMAGE_MAP.put("koral_marquee", R.drawable.koral_marquee);
        VENUE_IMAGE_MAP.put("monal_executive_lawn", R.drawable.monal_executive_lawn);
        VENUE_IMAGE_MAP.put("majestic_marquee", R.drawable.majestic_marquee);
        VENUE_IMAGE_MAP.put("royal_orchard", R.drawable.royal_orchard);
        VENUE_IMAGE_MAP.put("centaurus_ballroom", R.drawable.centaurus_ballroom);
        VENUE_IMAGE_MAP.put("ramada", R.drawable.ramada);
        VENUE_IMAGE_MAP.put("hotel_hill_view", R.drawable.hotel_hill_view);
        VENUE_IMAGE_MAP.put("margalla_hotel_grand_hall", R.drawable.margalla_hotel_grand_hall);
        VENUE_IMAGE_MAP.put("hotel_royal_palace", R.drawable.hotel_royal_palace);
        VENUE_IMAGE_MAP.put("empire_marquee", R.drawable.empire_marquee);
        VENUE_IMAGE_MAP.put("hotel_crown", R.drawable.hotel_crown);
        VENUE_IMAGE_MAP.put("regency_marquee", R.drawable.regency_marquee);
        VENUE_IMAGE_MAP.put("orchid_marquee", R.drawable.orchid_marquee);
        VENUE_IMAGE_MAP.put("tulip", R.drawable.tulip);
        VENUE_IMAGE_MAP.put("grand_palm_marquee", R.drawable.grand_palm_marquee);
        VENUE_IMAGE_MAP.put("paradise_marquee", R.drawable.paradise_marquee);
        VENUE_IMAGE_MAP.put("pak_continental_marquee", R.drawable.pak_continental_marquee);
        VENUE_IMAGE_MAP.put("pearl_continental_lawn", R.drawable.pearl_continental_lawn);
        VENUE_IMAGE_MAP.put("club_lawn", R.drawable.club_lawn);
        VENUE_IMAGE_MAP.put("club_marquee", R.drawable.club_marquee);
        VENUE_IMAGE_MAP.put("rose_and_jasmine_garden_lawn", R.drawable.rose_and_jasmine_garden_lawn);
        VENUE_IMAGE_MAP.put("serena_garden_lawn", R.drawable.serena_garden_lawn);
        VENUE_IMAGE_MAP.put("rawal_lake", R.drawable.rawal_lake);
    }

    private final android.util.LruCache<Integer, android.graphics.Bitmap> venueBitmapCache = new android.util.LruCache<>(40);

    private android.graphics.Bitmap getOptimizedBitmap(int resId, int reqWidth, int reqHeight) {
        if (resId == 0) return null;
        android.graphics.Bitmap cached = venueBitmapCache.get(resId);
        if (cached != null && !cached.isRecycled()) {
            return cached;
        }

        try {
            final android.graphics.BitmapFactory.Options options = new android.graphics.BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            android.graphics.BitmapFactory.decodeResource(getResources(), resId, options);

            int inSampleSize = 1;
            if (options.outHeight > reqHeight || options.outWidth > reqWidth) {
                final int halfHeight = options.outHeight / 2;
                final int halfWidth = options.outWidth / 2;
                while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                    inSampleSize *= 2;
                }
            }
            options.inSampleSize = inSampleSize;
            options.inJustDecodeBounds = false;
            options.inPreferredConfig = android.graphics.Bitmap.Config.RGB_565;

            android.graphics.Bitmap bmp = android.graphics.BitmapFactory.decodeResource(getResources(), resId, options);
            if (bmp != null) {
                venueBitmapCache.put(resId, bmp);
            }
            return bmp;
        } catch (Exception e) {
            return null;
        }
    }

    private int getVenueImageResId(String imageName) {
        if (imageName == null || imageName.trim().isEmpty()) return 0;
        Integer resId = VENUE_IMAGE_MAP.get(imageName.trim().toLowerCase());
        if (resId != null) return resId;
        try {
            return getResources().getIdentifier(imageName.trim(), "drawable", getPackageName());
        } catch (Exception ignored) {
            return 0;
        }
    }

    private void renderVenuesCards(View view) {
        LinearLayout container = view.findViewById(R.id.containerVenuesList);
        if (container == null) return;
        container.removeAllViews();

        float d = getResources().getDisplayMetrics().density;
        int cardGap = Math.round(16 * d);
        int pad = Math.round(16 * d);
        int imgHeight = Math.round(150 * d);

        List<VenueStore.VenueItem> venues = new ArrayList<>(VenueStore.getAllVenues());

        if ("Capacity".equalsIgnoreCase(venueFilter)) {
            Collections.sort(venues, (a, b) -> Integer.compare(b.capacity, a.capacity));
        } else if ("Price".equalsIgnoreCase(venueFilter)) {
            Collections.sort(venues, (a, b) -> Integer.compare(a.price, b.price));
        }

        for (VenueStore.VenueItem venue : venues) {
            if ("Favorites".equalsIgnoreCase(venueFilter) && !venue.isFavorite) {
                continue;
            }

            if (!venueSearchQuery.isEmpty()) {
                String matchStr = (venue.name + " " + venue.location + " " + venue.description).toLowerCase();
                if (!matchStr.contains(venueSearchQuery)) {
                    continue;
                }
            }

            // Outer Card Container (Clickable to view Venue Details)
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundResource(R.drawable.bg_card_rounded);
            card.setClickable(true);
            card.setFocusable(true);
            card.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, VenueDetailsActivity.class);
                intent.putExtra(VenueDetailsActivity.EXTRA_VENUE_ID, venue.id);
                intent.putExtra(VenueDetailsActivity.EXTRA_VENUE_NAME, venue.name);
                intent.putExtra(VenueDetailsActivity.EXTRA_VENUE_LOCATION, venue.location);
                intent.putExtra(VenueDetailsActivity.EXTRA_VENUE_CAPACITY, venue.capacity);
                intent.putExtra(VenueDetailsActivity.EXTRA_VENUE_PRICE, venue.price);
                intent.putExtra(VenueDetailsActivity.EXTRA_VENUE_DESC, venue.description);
                intent.putExtra(VenueDetailsActivity.EXTRA_VENUE_IMAGE, venue.imageName);
                startActivity(intent);
            });

            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            cardLp.bottomMargin = cardGap;
            card.setLayoutParams(cardLp);

            // Top Part: VENUE IMAGE Oval/Stadium Container
            FrameLayout imgBox = new FrameLayout(this);
            imgBox.setBackgroundResource(R.drawable.bg_venue_image_oval);
            int m8 = Math.round(8 * d);
            LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, imgHeight
            );
            imgLp.setMargins(m8, m8, m8, 0);
            imgBox.setLayoutParams(imgLp);
            imgBox.setClipToOutline(true);

            int imgResId = getVenueImageResId(venue.imageName);

            if (imgResId != 0) {
                ImageView ivPhoto = new ImageView(this);
                android.graphics.Bitmap bmp = getOptimizedBitmap(imgResId, 360, 180);
                if (bmp != null) {
                    ivPhoto.setImageBitmap(bmp);
                } else {
                    ivPhoto.setImageResource(imgResId);
                }
                ivPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
                FrameLayout.LayoutParams photoLp = new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
                );
                ivPhoto.setLayoutParams(photoLp);
                imgBox.addView(ivPhoto);
            } else {
                TextView tvImgLabel = new TextView(this);
                tvImgLabel.setText("VENUE IMAGE");
                tvImgLabel.setTextColor(Color.parseColor("#7B3FE4"));
                tvImgLabel.setTextSize(13f);
                tvImgLabel.setTypeface(tvImgLabel.getTypeface(), Typeface.BOLD);
                FrameLayout.LayoutParams labelLp = new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT
                );
                labelLp.gravity = Gravity.CENTER;
                tvImgLabel.setLayoutParams(labelLp);

                imgBox.addView(tvImgLabel);
            }

            // Bottom Part: Content Container
            LinearLayout contentBox = new LinearLayout(this);
            contentBox.setOrientation(LinearLayout.VERTICAL);
            contentBox.setPadding(pad, pad, pad, pad);

            // Row 1: Title + Favorite Heart Button
            LinearLayout titleRow = new LinearLayout(this);
            titleRow.setOrientation(LinearLayout.HORIZONTAL);
            titleRow.setGravity(Gravity.CENTER_VERTICAL);

            TextView tvName = new TextView(this);
            tvName.setText(venue.name);
            tvName.setTextColor(Color.parseColor("#181826"));
            tvName.setTextSize(16f);
            tvName.setTypeface(tvName.getTypeface(), Typeface.BOLD);
            LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            );
            tvName.setLayoutParams(titleLp);

            // Heart Favorite Button (Interactive)
            FrameLayout btnFav = new FrameLayout(this);
            int favSize = Math.round(38 * d);
            btnFav.setLayoutParams(new LinearLayout.LayoutParams(favSize, favSize));
            btnFav.setBackgroundResource(venue.isFavorite ? R.drawable.bg_chip_selected : R.drawable.bg_favorite_circle);
            btnFav.setClickable(true);
            btnFav.setFocusable(true);

            TextView tvHeart = new TextView(this);
            tvHeart.setText(venue.isFavorite ? "♥" : "♡");
            tvHeart.setTextColor(venue.isFavorite ? Color.WHITE : Color.parseColor("#7B3FE4"));
            tvHeart.setTextSize(18f);
            FrameLayout.LayoutParams heartLp = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT
            );
            heartLp.gravity = Gravity.CENTER;
            tvHeart.setLayoutParams(heartLp);

            btnFav.addView(tvHeart);

            btnFav.setOnClickListener(v -> {
                venue.isFavorite = !venue.isFavorite;
                renderVenuesCards(view);
            });

            titleRow.addView(tvName);
            titleRow.addView(btnFav);

            // Row 2: Location · Capacity
            TextView tvLocationCap = new TextView(this);
            tvLocationCap.setText(venue.location + " · Capacity " + venue.capacity);
            tvLocationCap.setTextColor(Color.parseColor("#6E6D80"));
            tvLocationCap.setTextSize(13f);
            LinearLayout.LayoutParams locLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            );
            locLp.topMargin = Math.round(4 * d);
            tvLocationCap.setLayoutParams(locLp);

            // Row 3: Description
            TextView tvDesc = new TextView(this);
            tvDesc.setText(venue.description);
            tvDesc.setTextColor(Color.parseColor("#6E6D80"));
            tvDesc.setTextSize(12.5f);
            LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            );
            descLp.topMargin = Math.round(4 * d);
            tvDesc.setLayoutParams(descLp);

            // Row 4: Price
            TextView tvPrice = new TextView(this);
            tvPrice.setText(EventEaseCurrencyHelper.formatAmount(this, venue.price));
            tvPrice.setTextColor(Color.parseColor("#7B3FE4"));
            tvPrice.setTextSize(15.5f);
            tvPrice.setTypeface(tvPrice.getTypeface(), Typeface.BOLD);
            LinearLayout.LayoutParams priceLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            );
            priceLp.topMargin = Math.round(8 * d);
            tvPrice.setLayoutParams(priceLp);

            contentBox.addView(titleRow);
            contentBox.addView(tvLocationCap);
            contentBox.addView(tvDesc);
            contentBox.addView(tvPrice);

            card.addView(imgBox);
            card.addView(contentBox);

            container.addView(card);
        }
    }

    // --- Page 4: Profile Page Binding ---
    private void bindProfilePage(View view) {
        SharedPreferences accountPrefs = getSharedPreferences(SignUpActivity.PREFS_ACCOUNT, MODE_PRIVATE);
        String savedName = accountPrefs.getString(SignUpActivity.KEY_REGISTERED_NAME, "Maria");
        String savedEmail = accountPrefs.getString(SignUpActivity.KEY_REGISTERED_EMAIL, "maria@example.com");
        String savedPhone = accountPrefs.getString(SignUpActivity.KEY_REGISTERED_PHONE, "+92 300 0000000");

        TextView tvHeaderEmail = view.findViewById(R.id.tvHeaderEmail);
        TextView tvProfileName = view.findViewById(R.id.tvProfileName);
        TextView tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        TextView tvProfilePhone = view.findViewById(R.id.tvProfilePhone);

        ImageView ivProfileAvatar = view.findViewById(R.id.ivProfileAvatar);
        if (ivProfileAvatar != null) {
            loadProfilePhotoIntoImageView(ivProfileAvatar);
            ivProfileAvatar.setOnClickListener(v -> showFullScreenPhotoDialog());
        }

        View frameAvatarContainer = view.findViewById(R.id.frameProfileAvatarContainer);
        if (frameAvatarContainer != null) {
            frameAvatarContainer.setOnClickListener(v -> showFullScreenPhotoDialog());
        }

        View tvChangeBadge = view.findViewById(R.id.tvChangePhotoBadge);
        if (tvChangeBadge != null) {
            tvChangeBadge.setOnClickListener(v -> showPhotoSelectionDialog());
        }

        TextView tvUserProfileHeader = view.findViewById(R.id.tvUserProfileHeader);
        if (tvUserProfileHeader != null) tvUserProfileHeader.setText(EventEaseLanguageHelper.tr(this, "User Profile"));

        TextView tvLabelName = view.findViewById(R.id.tvLabelName);
        if (tvLabelName != null) tvLabelName.setText(EventEaseLanguageHelper.tr(this, "Name"));

        TextView tvLabelEmail = view.findViewById(R.id.tvLabelEmail);
        if (tvLabelEmail != null) tvLabelEmail.setText(EventEaseLanguageHelper.tr(this, "Email"));

        TextView tvLabelPhone = view.findViewById(R.id.tvLabelPhone);
        if (tvLabelPhone != null) tvLabelPhone.setText(EventEaseLanguageHelper.tr(this, "Phone"));

        if (tvHeaderEmail != null) tvHeaderEmail.setText(savedEmail);
        if (tvProfileName != null) tvProfileName.setText(savedName);
        if (tvProfileEmail != null) tvProfileEmail.setText(savedEmail);
        if (tvProfilePhone != null) tvProfilePhone.setText(savedPhone);

        // Settings Gear Button in Purple Header -> Opens dedicated SettingsActivity
        View btnSettingsHeader = view.findViewById(R.id.btnSettingsHeader);
        if (btnSettingsHeader != null) {
            btnSettingsHeader.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, SettingsActivity.class)));
        }

        // Edit Profile Button
        Button btnEditProfile = view.findViewById(R.id.btnEditProfile);
        if (btnEditProfile != null) {
            btnEditProfile.setText(EventEaseLanguageHelper.tr(this, "Edit Profile"));
            btnEditProfile.setOnClickListener(v -> showEditProfileDialog(savedName, savedEmail, savedPhone));
        }

        TextView tvLogoutLabel = view.findViewById(R.id.tvLogoutLabel);
        if (tvLogoutLabel != null) tvLogoutLabel.setText(EventEaseLanguageHelper.tr(this, "Logout"));

        // Logout Item -> Clears session & opens LoginActivity
        View cardLogout = view.findViewById(R.id.cardSettingsLogout);
        if (cardLogout != null) {
            cardLogout.setOnClickListener(v -> {
                getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE)
                        .edit().putBoolean(LoginActivity.KEY_IS_LOGGED_IN, false).apply();

                Toast.makeText(MainActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();

                Intent logoutIntent = new Intent(MainActivity.this, LoginActivity.class);
                logoutIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(logoutIntent);
                finish();
            });
        }
    }

    private void showEditProfileDialog(String currentName, String currentEmail, String currentPhone) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Profile");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        Button btnChangePhoto = new Button(this);
        btnChangePhoto.setText("📷 Change Profile Photo");
        btnChangePhoto.setAllCaps(false);
        btnChangePhoto.setTextSize(13f);
        btnChangePhoto.setTextColor(Color.parseColor("#7B3FE4"));
        btnChangePhoto.setBackgroundResource(R.drawable.bg_button_secondary);
        LinearLayout.LayoutParams photoBtnLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Math.round(44 * getResources().getDisplayMetrics().density)
        );
        photoBtnLp.topMargin = 10;
        photoBtnLp.bottomMargin = 14;
        btnChangePhoto.setLayoutParams(photoBtnLp);
        btnChangePhoto.setOnClickListener(v -> showPhotoSelectionDialog());
        layout.addView(btnChangePhoto);

        final EditText etName = new EditText(this);
        etName.setHint("Full Name");
        etName.setText(currentName);
        layout.addView(etName);

        final EditText etEmail = new EditText(this);
        etEmail.setHint("Email");
        etEmail.setText(currentEmail);
        layout.addView(etEmail);

        final EditText etPhone = new EditText(this);
        etPhone.setHint("Phone");
        etPhone.setText(currentPhone);
        layout.addView(etPhone);

        builder.setView(layout);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newName = etName.getText().toString().trim();
            String newEmail = etEmail.getText().toString().trim();
            String newPhone = etPhone.getText().toString().trim();

            SharedPreferences.Editor editor = getSharedPreferences(SignUpActivity.PREFS_ACCOUNT, MODE_PRIVATE).edit();
            if (!newName.isEmpty()) editor.putString(SignUpActivity.KEY_REGISTERED_NAME, newName);
            if (!newEmail.isEmpty()) editor.putString(SignUpActivity.KEY_REGISTERED_EMAIL, newEmail);
            if (!newPhone.isEmpty()) editor.putString(SignUpActivity.KEY_REGISTERED_PHONE, newPhone);
            editor.apply();

            Toast.makeText(MainActivity.this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
            if (viewPagerMain != null && viewPagerMain.getAdapter() != null) {
                viewPagerMain.getAdapter().notifyDataSetChanged();
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void setupPhotoLaunchers() {
        cameraPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        launchCameraIntent();
                    } else {
                        Toast.makeText(this, "Camera permission is required to capture profile photo", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        try {
                            Bitmap bitmap = null;
                            if (tempCameraUri != null) {
                                InputStream is = getContentResolver().openInputStream(tempCameraUri);
                                if (is != null) {
                                    bitmap = BitmapFactory.decodeStream(is);
                                    is.close();
                                }
                            }
                            if (bitmap == null && result.getData() != null && result.getData().getExtras() != null) {
                                bitmap = (Bitmap) result.getData().getExtras().get("data");
                            }
                            if (bitmap != null) {
                                saveAndApplyProfilePhoto(bitmap);
                            } else {
                                Toast.makeText(this, "Failed to capture photo", Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Camera photo error", e);
                            Toast.makeText(this, "Failed to process captured photo", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                        try {
                            Uri selectedUri = result.getData().getData();
                            InputStream inputStream = getContentResolver().openInputStream(selectedUri);
                            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                            if (inputStream != null) inputStream.close();
                            if (bitmap != null) {
                                saveAndApplyProfilePhoto(bitmap);
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Gallery photo error", e);
                            Toast.makeText(this, "Failed to load image from gallery", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
    }

    private void checkAndLaunchCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            launchCameraIntent();
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void launchCameraIntent() {
        try {
            File photoFile = new File(getCacheDir(), "temp_camera_photo.jpg");
            if (photoFile.exists()) {
                photoFile.delete();
            }
            tempCameraUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".provider",
                    photoFile
            );

            Intent cameraIntent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
            cameraIntent.putExtra(android.provider.MediaStore.EXTRA_OUTPUT, tempCameraUri);
            cameraIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);

            cameraLauncher.launch(cameraIntent);
        } catch (Exception e) {
            Log.e(TAG, "Error launching camera", e);
            try {
                Intent simpleCameraIntent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
                cameraLauncher.launch(simpleCameraIntent);
            } catch (Exception ex) {
                Toast.makeText(this, "Cannot launch camera", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void saveAndApplyProfilePhoto(Bitmap bitmap) {
        try {
            File destFile = new File(getFilesDir(), "user_profile_avatar.jpg");
            FileOutputStream fos = new FileOutputStream(destFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            fos.flush();
            fos.close();

            SharedPreferences.Editor editor = getSharedPreferences(SignUpActivity.PREFS_ACCOUNT, MODE_PRIVATE).edit();
            editor.putString(SignUpActivity.KEY_REGISTERED_PHOTO_URI, destFile.getAbsolutePath());
            editor.apply();

            Toast.makeText(this, "Profile photo updated successfully!", Toast.LENGTH_SHORT).show();

            if (viewPagerMain != null && viewPagerMain.getAdapter() != null) {
                viewPagerMain.getAdapter().notifyDataSetChanged();
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to save profile photo", e);
            Toast.makeText(this, "Error saving profile photo", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadProfilePhotoIntoImageView(ImageView iv) {
        if (iv == null) return;
        SharedPreferences prefs = getSharedPreferences(SignUpActivity.PREFS_ACCOUNT, MODE_PRIVATE);
        String savedPhotoPath = prefs.getString(SignUpActivity.KEY_REGISTERED_PHOTO_URI, null);

        if ("REMOVED".equalsIgnoreCase(savedPhotoPath)) {
            iv.setImageDrawable(null);
            return;
        }

        if (savedPhotoPath != null) {
            File imgFile = new File(savedPhotoPath);
            if (imgFile.exists()) {
                Bitmap myBitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                if (myBitmap != null) {
                    iv.setImageBitmap(myBitmap);
                    return;
                }
            }
        }
        iv.setImageResource(R.drawable.my_profile_photo);
    }

    private void showPhotoSelectionDialog() {
        String[] options = {"📷 Take Photo (Camera)", "🖼️ Choose from Gallery", "🔍 View Photo (Zoom)", "❌ Remove Photo"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Profile Photo");
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                checkAndLaunchCamera();
            } else if (which == 1) {
                try {
                    Intent galleryIntent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                    galleryLauncher.launch(galleryIntent);
                } catch (Exception e) {
                    try {
                        Intent altIntent = new Intent(Intent.ACTION_GET_CONTENT);
                        altIntent.setType("image/*");
                        galleryLauncher.launch(altIntent);
                    } catch (Exception ex) {
                        Toast.makeText(MainActivity.this, "Gallery not available", Toast.LENGTH_SHORT).show();
                    }
                }
            } else if (which == 2) {
                showFullScreenPhotoDialog();
            } else if (which == 3) {
                getSharedPreferences(SignUpActivity.PREFS_ACCOUNT, MODE_PRIVATE)
                        .edit().putString(SignUpActivity.KEY_REGISTERED_PHOTO_URI, "REMOVED").apply();
                Toast.makeText(MainActivity.this, "Profile photo removed", Toast.LENGTH_SHORT).show();
                if (viewPagerMain != null && viewPagerMain.getAdapter() != null) {
                    viewPagerMain.getAdapter().notifyDataSetChanged();
                }
            }
        });
        builder.show();
    }

    private void showFullScreenPhotoDialog() {
        SharedPreferences prefs = getSharedPreferences(SignUpActivity.PREFS_ACCOUNT, MODE_PRIVATE);
        String savedPhotoPath = prefs.getString(SignUpActivity.KEY_REGISTERED_PHOTO_URI, null);

        if ("REMOVED".equalsIgnoreCase(savedPhotoPath)) {
            Toast.makeText(this, "No profile photo to view. Tap 📷 to add a photo.", Toast.LENGTH_SHORT).show();
            showPhotoSelectionDialog();
            return;
        }

        Bitmap bitmap = null;
        if (savedPhotoPath != null) {
            File imgFile = new File(savedPhotoPath);
            if (imgFile.exists()) {
                bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
            }
        }
        if (bitmap == null) {
            bitmap = BitmapFactory.decodeResource(getResources(), R.drawable.my_profile_photo);
        }

        final android.app.Dialog dialog = new android.app.Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.setContentView(R.layout.dialog_full_screen_photo);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.BLACK));
        }

        ImageView ivFull = dialog.findViewById(R.id.ivFullScreenPhoto);
        View btnClose = dialog.findViewById(R.id.btnCloseFullScreenPhoto);
        View btnChange = dialog.findViewById(R.id.btnChangePhotoFromView);
        View btnZoomIn = dialog.findViewById(R.id.btnZoomInPhoto);
        View btnZoomOut = dialog.findViewById(R.id.btnZoomOutPhoto);
        View btnReset = dialog.findViewById(R.id.btnResetZoomPhoto);

        if (ivFull != null) {
            ivFull.setImageBitmap(bitmap);
        }

        final ImageView targetIv = ivFull;
        if (btnZoomIn != null && targetIv != null) {
            btnZoomIn.setOnClickListener(v -> {
                float currentScale = targetIv.getScaleX();
                if (currentScale < 4.0f) {
                    float next = currentScale + 0.5f;
                    targetIv.setScaleX(next);
                    targetIv.setScaleY(next);
                }
            });
        }

        if (btnZoomOut != null && targetIv != null) {
            btnZoomOut.setOnClickListener(v -> {
                float currentScale = targetIv.getScaleX();
                if (currentScale > 1.0f) {
                    float next = currentScale - 0.5f;
                    targetIv.setScaleX(next);
                    targetIv.setScaleY(next);
                }
            });
        }

        if (btnReset != null && targetIv != null) {
            btnReset.setOnClickListener(v -> {
                targetIv.setScaleX(1.0f);
                targetIv.setScaleY(1.0f);
            });
        }

        if (btnClose != null) {
            btnClose.setOnClickListener(v -> dialog.dismiss());
        }

        if (btnChange != null) {
            btnChange.setOnClickListener(v -> {
                dialog.dismiss();
                showPhotoSelectionDialog();
            });
        }

        dialog.show();
    }

    private void showLanguageSelectionDialog(TextView tvCurrentLanguage) {
        String currentLangCode = EventEaseLanguageHelper.getSavedLanguage(this);
        int checkedItem = 0;
        for (int i = 0; i < EventEaseLanguageHelper.SUPPORTED_LANG_CODES.length; i++) {
            if (EventEaseLanguageHelper.SUPPORTED_LANG_CODES[i].equalsIgnoreCase(currentLangCode)) {
                checkedItem = i;
                break;
            }
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select App Language");

        builder.setSingleChoiceItems(
                EventEaseLanguageHelper.SUPPORTED_LANG_NAMES,
                checkedItem,
                (dialog, which) -> {
                    String selectedCode = EventEaseLanguageHelper.SUPPORTED_LANG_CODES[which];
                    EventEaseLanguageHelper.applyLanguage(MainActivity.this, selectedCode);
                    if (tvCurrentLanguage != null) {
                        tvCurrentLanguage.setText(EventEaseLanguageHelper.SUPPORTED_LANG_NAMES[which]);
                    }
                    Toast.makeText(MainActivity.this, "Language set to " + EventEaseLanguageHelper.SUPPORTED_LANG_NAMES[which], Toast.LENGTH_SHORT).show();
                    dialog.dismiss();

                    recreate();
                }
        );
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void showCurrencySelectionDialog(TextView tvCurrentCurrency) {
        String currentCode = EventEaseCurrencyHelper.getSavedCurrency(this);
        int checkedItem = 0;
        for (int i = 0; i < EventEaseCurrencyHelper.SUPPORTED_CURRENCIES.length; i++) {
            if (EventEaseCurrencyHelper.SUPPORTED_CURRENCIES[i].equalsIgnoreCase(currentCode)) {
                checkedItem = i;
                break;
            }
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select App Currency");

        builder.setSingleChoiceItems(
                EventEaseCurrencyHelper.CURRENCY_LABELS,
                checkedItem,
                (dialog, which) -> {
                    String selectedCode = EventEaseCurrencyHelper.SUPPORTED_CURRENCIES[which];
                    EventEaseCurrencyHelper.setSavedCurrency(MainActivity.this, selectedCode);
                    if (tvCurrentCurrency != null) {
                        tvCurrentCurrency.setText(EventEaseCurrencyHelper.CURRENCY_LABELS[which]);
                    }
                    Toast.makeText(MainActivity.this, "Currency set to " + selectedCode, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    recreate();
                }
        );
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
}