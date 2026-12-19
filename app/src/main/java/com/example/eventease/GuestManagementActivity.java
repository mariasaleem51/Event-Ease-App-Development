package com.example.eventease;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

/**
 * Guest Management Activity providing total, attending, declined guest counts,
 * new guest addition, and dynamic guest listing with automatic updates back
 * to EventDetailsActivity and AllEventsActivity.
 */
public class GuestManagementActivity extends EventEaseBaseActivity {

    public static final String EXTRA_EVENT_TITLE = "extra_event_title";
    public static final String EXTRA_TOTAL_GUESTS = "extra_total_guests";
    public static final String EXTRA_UPDATED_GUEST_COUNT = "extra_updated_guest_count";

    private FrameLayout btnBackGuestMgmt;
    private TextView tvTotalGuestsCount;
    private TextView tvAttendingGuestsCount;
    private TextView tvDeclinedGuestsCount;
    private EditText etGuestName;
    private EditText etGuestPhone;
    private EditText etGuestEmail;
    private TextView chipInvitationSent;
    private TextView chipInvitationNotSent;
    private TextView chipRsvpAttending;
    private TextView chipRsvpNotAttending;
    private Button btnAddGuestSubmit;
    private TextView tvGuestListSubhead;
    private LinearLayout containerGuestList;

    private String eventTitle = "Birthday Party";
    private int initialTotalCount = 30;

    private String selectedInvitation = "Sent";
    private String selectedRsvp = "Attending";

    private final List<GuestItem> guestList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_guest_management);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        if (getIntent() != null) {
            String titleExtra = getIntent().getStringExtra(EXTRA_EVENT_TITLE);
            if (titleExtra != null && !titleExtra.trim().isEmpty()) {
                eventTitle = titleExtra.trim();
            }
            String countExtra = getIntent().getStringExtra(EXTRA_TOTAL_GUESTS);
            if (countExtra != null) {
                try {
                    String clean = countExtra.replaceAll("[^0-9]", "").trim();
                    if (!clean.isEmpty()) {
                        initialTotalCount = Integer.parseInt(clean);
                    }
                } catch (Exception ignored) {
                }
            }
        }

        bindViews();
        setupSelectors();
        loadSavedGuests();
        setupActions();
        renderGuestList();
    }

    private void loadSavedGuests() {
        guestList.clear();
        guestList.addAll(GuestStore.getGuests(this, eventTitle, initialTotalCount));
        GuestStore.fetchGuestsFromFirebase(this, eventTitle, initialTotalCount, loaded -> {
            if (loaded != null && !loaded.isEmpty()) {
                guestList.clear();
                guestList.addAll(loaded);
                renderGuestList();
            }
        });
    }

    private void bindViews() {
        btnBackGuestMgmt = findViewById(R.id.btnBackGuestMgmt);
        tvTotalGuestsCount = findViewById(R.id.tvTotalGuestsCount);
        tvAttendingGuestsCount = findViewById(R.id.tvAttendingGuestsCount);
        tvDeclinedGuestsCount = findViewById(R.id.tvDeclinedGuestsCount);
        etGuestName = findViewById(R.id.etGuestName);
        etGuestPhone = findViewById(R.id.etGuestPhone);
        etGuestEmail = findViewById(R.id.etGuestEmail);
        chipInvitationSent = findViewById(R.id.chipInvitationSent);
        chipInvitationNotSent = findViewById(R.id.chipInvitationNotSent);
        chipRsvpAttending = findViewById(R.id.chipRsvpAttending);
        chipRsvpNotAttending = findViewById(R.id.chipRsvpNotAttending);
        btnAddGuestSubmit = findViewById(R.id.btnAddGuestSubmit);
        tvGuestListSubhead = findViewById(R.id.tvGuestListSubhead);
        containerGuestList = findViewById(R.id.containerGuestList);
    }

    private void setupSelectors() {
        updateInvitationChips();
        updateRsvpChips();

        if (chipInvitationSent != null) {
            chipInvitationSent.setOnClickListener(v -> {
                selectedInvitation = "Sent";
                updateInvitationChips();
            });
        }
        if (chipInvitationNotSent != null) {
            chipInvitationNotSent.setOnClickListener(v -> {
                selectedInvitation = "Not Sent";
                updateInvitationChips();
            });
        }

        if (chipRsvpAttending != null) {
            chipRsvpAttending.setOnClickListener(v -> {
                selectedRsvp = "Attending";
                updateRsvpChips();
            });
        }
        if (chipRsvpNotAttending != null) {
            chipRsvpNotAttending.setOnClickListener(v -> {
                selectedRsvp = "Not Attending";
                updateRsvpChips();
            });
        }
    }

    private void updateInvitationChips() {
        setChipStyle(chipInvitationSent, "Sent".equals(selectedInvitation));
        setChipStyle(chipInvitationNotSent, "Not Sent".equals(selectedInvitation));
    }

    private void updateRsvpChips() {
        setChipStyle(chipRsvpAttending, "Attending".equals(selectedRsvp));
        setChipStyle(chipRsvpNotAttending, "Not Attending".equals(selectedRsvp));
    }

    private void setChipStyle(TextView chip, boolean selected) {
        if (chip == null) {
            return;
        }
        if (selected) {
            chip.setBackgroundResource(R.drawable.bg_chip_selected);
            chip.setTextColor(Color.WHITE);
            chip.setTypeface(chip.getTypeface(), Typeface.BOLD);
        } else {
            chip.setBackgroundResource(R.drawable.bg_chip_unselected);
            chip.setTextColor(Color.parseColor("#4B4A5E"));
            chip.setTypeface(chip.getTypeface(), Typeface.NORMAL);
        }
    }

    private void setupActions() {
        if (btnBackGuestMgmt != null) {
            btnBackGuestMgmt.setOnClickListener(v -> finish());
        }

        if (btnAddGuestSubmit != null) {
            btnAddGuestSubmit.setOnClickListener(v -> addNewGuest());
        }
    }

    private void addNewGuest() {
        String name = etGuestName != null ? etGuestName.getText().toString().trim() : "";
        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter guest name", Toast.LENGTH_SHORT).show();
            return;
        }

        String phone = etGuestPhone != null ? etGuestPhone.getText().toString().trim() : "";
        if (phone.isEmpty()) {
            phone = "03xx xxxxxxx";
        }

        String email = etGuestEmail != null ? etGuestEmail.getText().toString().trim() : "";

        GuestItem newGuest = new GuestItem(
                "g_" + System.currentTimeMillis(),
                name,
                phone,
                email,
                selectedInvitation,
                selectedRsvp
        );

        guestList.add(0, newGuest);
        GuestStore.saveGuests(this, eventTitle, guestList);
        Toast.makeText(this, "Added: " + name, Toast.LENGTH_SHORT).show();

        if (etGuestName != null) etGuestName.setText("");
        if (etGuestPhone != null) etGuestPhone.setText("");
        if (etGuestEmail != null) etGuestEmail.setText("");

        renderGuestList();
    }

    private void updateEventStoreGuestCount(int newCount) {
        try {
            List<EventsListStore.EventCardItem> items = EventsListStore.getAllItems();
            for (EventsListStore.EventCardItem card : items) {
                if (card.title != null && card.title.equalsIgnoreCase(eventTitle)) {
                    String timePart = card.timeAndGuests.contains("·") ? card.timeAndGuests.split("·")[0].trim() : "6:00 PM";
                    card.timeAndGuests = timePart + " · " + newCount + " guests";
                    EventsListStore.updateEvent(this, card);

                    EventItem item = new EventItem(
                            card.id, card.title, "Event", "", card.day, card.month,
                            timePart, "", newCount + " guests", "", card.timeAndGuests, card.status
                    );
                    FirebaseEventsHelper.updateEvent(this, item);
                    break;
                }
            }
        } catch (Exception ignored) {
        }
    }

    private final android.os.Handler renderHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private Runnable currentChunkRunnable;

    private void renderGuestList() {
        if (containerGuestList == null) {
            return;
        }
        if (currentChunkRunnable != null) {
            renderHandler.removeCallbacks(currentChunkRunnable);
        }
        containerGuestList.removeAllViews();

        int totalCount = guestList.size();
        int attendingCount = 0;
        int declinedCount = 0;

        for (GuestItem guest : guestList) {
            if ("Attending".equalsIgnoreCase(guest.rsvpStatus)) {
                attendingCount++;
            } else if ("Not Attending".equalsIgnoreCase(guest.rsvpStatus)) {
                declinedCount++;
            }
        }

        if (tvTotalGuestsCount != null) {
            tvTotalGuestsCount.setText(String.valueOf(totalCount));
        }
        if (tvAttendingGuestsCount != null) {
            tvAttendingGuestsCount.setText(String.valueOf(attendingCount));
        }
        if (tvDeclinedGuestsCount != null) {
            tvDeclinedGuestsCount.setText(String.valueOf(declinedCount));
        }
        if (tvGuestListSubhead != null) {
            tvGuestListSubhead.setText(totalCount + " guests");
        }

        updateEventStoreGuestCount(totalCount);
        GuestStore.saveGuests(this, eventTitle, guestList);

        Intent resultIntent = new Intent();
        resultIntent.putExtra(EXTRA_UPDATED_GUEST_COUNT, String.valueOf(totalCount));
        setResult(RESULT_OK, resultIntent);

        renderGuestChunk(0, 40);
    }

    private void renderGuestChunk(final int startIndex, final int chunkSize) {
        if (isFinishing() || isDestroyed() || containerGuestList == null) {
            return;
        }

        float density = getResources().getDisplayMetrics().density;
        int cardMargin = Math.round(10 * density);
        int cardPadding = Math.round(14 * density);
        int avatarSize = Math.round(42 * density);

        int endIndex = Math.min(startIndex + chunkSize, guestList.size());
        for (int i = startIndex; i < endIndex; i++) {
            GuestItem guest = guestList.get(i);
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setBackgroundResource(R.drawable.bg_card_rounded);
            card.setPadding(cardPadding, cardPadding, cardPadding, cardPadding);

            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            cardLp.bottomMargin = cardMargin;
            card.setLayoutParams(cardLp);

            // Avatar initials circle
            FrameLayout avatarBox = new FrameLayout(this);
            avatarBox.setBackgroundResource(R.drawable.bg_pill_active);
            avatarBox.setLayoutParams(new LinearLayout.LayoutParams(avatarSize, avatarSize));

            TextView tvInitials = new TextView(this);
            tvInitials.setText(guest.getInitials());
            tvInitials.setTextColor(Color.parseColor("#7B3FE4"));
            tvInitials.setTextSize(14f);
            tvInitials.setTypeface(tvInitials.getTypeface(), Typeface.BOLD);
            FrameLayout.LayoutParams initLp = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT
            );
            initLp.gravity = Gravity.CENTER;
            tvInitials.setLayoutParams(initLp);
            avatarBox.addView(tvInitials);

            // Name & Phone info column
            LinearLayout infoCol = new LinearLayout(this);
            infoCol.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            );
            infoLp.leftMargin = Math.round(12 * density);
            infoLp.rightMargin = Math.round(8 * density);
            infoCol.setLayoutParams(infoLp);

            TextView tvName = new TextView(this);
            tvName.setText(guest.name);
            tvName.setTextColor(Color.parseColor("#181826"));
            tvName.setTextSize(15f);
            tvName.setTypeface(tvName.getTypeface(), Typeface.BOLD);

            TextView tvPhone = new TextView(this);
            tvPhone.setText(guest.phone);
            tvPhone.setTextColor(Color.parseColor("#807F94"));
            tvPhone.setTextSize(12.5f);

            infoCol.addView(tvName);
            infoCol.addView(tvPhone);

            // Badge pill
            TextView tvBadge = new TextView(this);
            tvBadge.setTextSize(12f);
            tvBadge.setTypeface(tvBadge.getTypeface(), Typeface.BOLD);
            int bPadH = Math.round(12 * density);
            int bPadV = Math.round(5 * density);
            tvBadge.setPadding(bPadH, bPadV, bPadH, bPadV);
            tvBadge.setClickable(true);
            tvBadge.setFocusable(true);

            if ("Attending".equalsIgnoreCase(guest.rsvpStatus)) {
                tvBadge.setText("Attending");
                tvBadge.setTextColor(Color.parseColor("#138A36"));
                tvBadge.setBackgroundResource(R.drawable.bg_badge_completed);
            } else if ("Not Attending".equalsIgnoreCase(guest.rsvpStatus)) {
                tvBadge.setText("Not Attending");
                tvBadge.setTextColor(Color.parseColor("#C6432B"));
                tvBadge.setBackgroundResource(R.drawable.bg_badge_upcoming);
            } else {
                tvBadge.setText("Invited");
                tvBadge.setTextColor(Color.parseColor("#6E6D80"));
                tvBadge.setBackgroundResource(R.drawable.bg_badge_upcoming);
            }

            tvBadge.setOnClickListener(v -> {
                if ("Attending".equalsIgnoreCase(guest.rsvpStatus)) {
                    guest.rsvpStatus = "Not Attending";
                } else if ("Not Attending".equalsIgnoreCase(guest.rsvpStatus)) {
                    guest.rsvpStatus = "Invited";
                } else {
                    guest.rsvpStatus = "Attending";
                }
                renderGuestList();
            });

            // QR Pass & Check-in Button
            TextView tvQrBtn = new TextView(this);
            tvQrBtn.setText(" 🎟️ QR ");
            tvQrBtn.setTextSize(12f);
            tvQrBtn.setTypeface(tvQrBtn.getTypeface(), Typeface.BOLD);
            tvQrBtn.setTextColor(Color.parseColor("#7B3FE4"));
            tvQrBtn.setBackgroundResource(R.drawable.bg_pill_active);
            int qPadH = Math.round(8 * density);
            int qPadV = Math.round(5 * density);
            tvQrBtn.setPadding(qPadH, qPadV, qPadH, qPadV);
            LinearLayout.LayoutParams qrLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            );
            qrLp.leftMargin = Math.round(6 * density);
            tvQrBtn.setLayoutParams(qrLp);
            tvQrBtn.setClickable(true);
            tvQrBtn.setFocusable(true);
            tvQrBtn.setOnClickListener(v -> showQrInvitationDialog(guest));

            card.addView(avatarBox);
            card.addView(infoCol);
            card.addView(tvBadge);
            card.addView(tvQrBtn);

            containerGuestList.addView(card);
        }

        if (endIndex < guestList.size()) {
            currentChunkRunnable = () -> renderGuestChunk(endIndex, chunkSize);
            renderHandler.postDelayed(currentChunkRunnable, 16);
        }
    }

    private void showQrInvitationDialog(GuestItem guest) {
        if (guest == null) return;

        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("QR E-Invitation Pass");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView tvInfo = new TextView(this);
        tvInfo.setText("Ticket for: " + guest.name + "\nEvent: " + eventTitle);
        tvInfo.setTextSize(14.5f);
        tvInfo.setGravity(Gravity.CENTER);
        tvInfo.setTextColor(Color.parseColor("#181826"));
        tvInfo.setTypeface(tvInfo.getTypeface(), Typeface.BOLD);
        layout.addView(tvInfo);

        ImageView ivQr = new ImageView(this);
        int qrSize = (int) (200 * getResources().getDisplayMetrics().density);
        LinearLayout.LayoutParams qrLp = new LinearLayout.LayoutParams(qrSize, qrSize);
        qrLp.topMargin = 20;
        qrLp.bottomMargin = 20;
        ivQr.setLayoutParams(qrLp);

        String payload = "EVENT:" + eventTitle + "|GUEST:" + guest.name + "|ID:" + guest.id;
        android.graphics.Bitmap qrBmp = QrCodeHelper.generateQrCode(payload, qrSize, qrSize);
        ivQr.setImageBitmap(qrBmp);
        layout.addView(ivQr);

        Button btnShareQr = new Button(this);
        btnShareQr.setText("📲 Share E-Pass on WhatsApp");
        btnShareQr.setAllCaps(false);
        btnShareQr.setTextColor(Color.WHITE);
        btnShareQr.setBackgroundResource(R.drawable.bg_button_primary);
        btnShareQr.setOnClickListener(v -> {
            String msg = "🎟️ *Digital Invitation E-Pass*\n\n"
                    + "📌 *Event:* " + eventTitle + "\n"
                    + "👤 *Guest:* " + guest.name + "\n"
                    + "🆔 *Ticket ID:* " + guest.id + "\n\n"
                    + "Please show this E-Pass at the entrance QR check-in counter! 🌟";
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, msg);
            startActivity(Intent.createChooser(intent, "Share E-Pass via"));
        });
        layout.addView(btnShareQr);

        builder.setView(layout);
        builder.setPositiveButton("✅ Mark Attending (Check-in)", (dialog, which) -> {
            guest.rsvpStatus = "Attending";
            renderGuestList();
            Toast.makeText(this, "Checked in: " + guest.name, Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Close", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
}