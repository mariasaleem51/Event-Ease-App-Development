package com.example.eventease;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Vendor Marketplace Activity providing directory listing and booking for Photographers, Caterers, DJs, and Decorators.
 */
public class VendorMarketplaceActivity extends EventEaseBaseActivity {

    private FrameLayout btnBackVendor;
    private TextView chipVendorAll;
    private TextView chipVendorPhoto;
    private TextView chipVendorCaterer;
    private TextView chipVendorDecorator;
    private TextView chipVendorDJ;
    private LinearLayout containerVendorList;

    private String selectedCategory = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EventEaseLanguageHelper.applySavedLanguage(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vendor_marketplace);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        bindViews();
        setupFilterChips();
        renderVendorList();
        VendorStore.fetchVendorsFromFirebase(this, items -> runOnUiThread(this::renderVendorList));
    }

    private void bindViews() {
        btnBackVendor = findViewById(R.id.btnBackVendor);
        chipVendorAll = findViewById(R.id.chipVendorAll);
        chipVendorPhoto = findViewById(R.id.chipVendorPhoto);
        chipVendorCaterer = findViewById(R.id.chipVendorCaterer);
        chipVendorDecorator = findViewById(R.id.chipVendorDecorator);
        chipVendorDJ = findViewById(R.id.chipVendorDJ);
        containerVendorList = findViewById(R.id.containerVendorList);

        if (btnBackVendor != null) {
            btnBackVendor.setOnClickListener(v -> finish());
        }
    }

    private void setupFilterChips() {
        if (chipVendorAll != null) chipVendorAll.setText(EventEaseLanguageHelper.tr(this, "All"));
        if (chipVendorPhoto != null) chipVendorPhoto.setText(EventEaseLanguageHelper.tr(this, "Photographers"));
        if (chipVendorCaterer != null) chipVendorCaterer.setText(EventEaseLanguageHelper.tr(this, "Caterers"));
        if (chipVendorDecorator != null) chipVendorDecorator.setText(EventEaseLanguageHelper.tr(this, "Decorators"));
        if (chipVendorDJ != null) chipVendorDJ.setText(EventEaseLanguageHelper.tr(this, "DJs & Sound"));

        updateFilterChips();

        if (chipVendorAll != null) {
            chipVendorAll.setOnClickListener(v -> {
                selectedCategory = "All";
                updateFilterChips();
                renderVendorList();
            });
        }
        if (chipVendorPhoto != null) {
            chipVendorPhoto.setOnClickListener(v -> {
                selectedCategory = "Photographer";
                updateFilterChips();
                renderVendorList();
            });
        }
        if (chipVendorCaterer != null) {
            chipVendorCaterer.setOnClickListener(v -> {
                selectedCategory = "Caterer";
                updateFilterChips();
                renderVendorList();
            });
        }
        if (chipVendorDecorator != null) {
            chipVendorDecorator.setOnClickListener(v -> {
                selectedCategory = "Decorator";
                updateFilterChips();
                renderVendorList();
            });
        }
        if (chipVendorDJ != null) {
            chipVendorDJ.setOnClickListener(v -> {
                selectedCategory = "DJ";
                updateFilterChips();
                renderVendorList();
            });
        }
    }

    private void updateFilterChips() {
        setChipStyle(chipVendorAll, "All".equalsIgnoreCase(selectedCategory));
        setChipStyle(chipVendorPhoto, "Photographer".equalsIgnoreCase(selectedCategory));
        setChipStyle(chipVendorCaterer, "Caterer".equalsIgnoreCase(selectedCategory));
        setChipStyle(chipVendorDecorator, "Decorator".equalsIgnoreCase(selectedCategory));
        setChipStyle(chipVendorDJ, "DJ".equalsIgnoreCase(selectedCategory));
    }

    private void setChipStyle(TextView chip, boolean selected) {
        if (chip == null) return;
        chip.setBackgroundResource(selected ? R.drawable.bg_chip_selected : R.drawable.bg_chip_unselected);
        chip.setTextColor(selected ? Color.WHITE : Color.parseColor("#4B4A5E"));
        chip.setTypeface(chip.getTypeface(), selected ? Typeface.BOLD : Typeface.NORMAL);
    }

    private void renderVendorList() {
        if (containerVendorList == null) return;
        containerVendorList.removeAllViews();

        float density = getResources().getDisplayMetrics().density;
        int cardMargin = Math.round(14 * density);
        int cardPadding = Math.round(14 * density);
        int imgHeight = Math.round(130 * density);

        List<VendorStore.VendorItem> vendors = VendorStore.getAllVendors();

        for (VendorStore.VendorItem vendor : vendors) {
            if (!"All".equalsIgnoreCase(selectedCategory) && !selectedCategory.equalsIgnoreCase(vendor.category)) {
                continue;
            }

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundResource(R.drawable.bg_card_rounded);
            card.setPadding(cardPadding, cardPadding, cardPadding, cardPadding);

            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            cardLp.bottomMargin = cardMargin;
            card.setLayoutParams(cardLp);

            // Top Vendor Banner Photo Container
            int imgResId = getVendorImageResId(vendor.imageName);
            if (imgResId != 0) {
                FrameLayout imgBox = new FrameLayout(this);
                imgBox.setBackgroundResource(R.drawable.bg_venue_image_oval);
                int m4 = Math.round(4 * density);
                LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, Math.round(180 * density)
                );
                imgLp.setMargins(m4, m4, m4, 0);
                imgBox.setLayoutParams(imgLp);
                imgBox.setClipToOutline(true);

                ImageView ivBanner = new ImageView(this);
                ivBanner.setImageResource(imgResId);
                ivBanner.setScaleType(ImageView.ScaleType.CENTER_CROP);
                FrameLayout.LayoutParams photoLp = new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
                );
                ivBanner.setLayoutParams(photoLp);
                imgBox.addView(ivBanner);
                card.addView(imgBox);
            }

            // Content Section
            LinearLayout infoCol = new LinearLayout(this);
            infoCol.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            );
            infoLp.topMargin = Math.round(10 * density);
            infoCol.setLayoutParams(infoLp);

            // Title & Rating Row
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

            // Price & Category
            TextView tvSub = new TextView(this);
            tvSub.setText(vendor.category + " · " + vendor.priceRange);
            tvSub.setTextColor(Color.parseColor("#7B3FE4"));
            tvSub.setTextSize(13f);
            tvSub.setTypeface(tvSub.getTypeface(), Typeface.BOLD);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            subLp.topMargin = Math.round(4 * density);
            tvSub.setLayoutParams(subLp);

            // Description
            TextView tvDesc = new TextView(this);
            tvDesc.setText(vendor.description);
            tvDesc.setTextColor(Color.parseColor("#6E6D80"));
            tvDesc.setTextSize(12.5f);
            LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            descLp.topMargin = Math.round(4 * density);
            tvDesc.setLayoutParams(descLp);

            // Action Button (In-App Direct Booking)
            LinearLayout actRow = new LinearLayout(this);
            actRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            actLp.topMargin = Math.round(12 * density);
            actRow.setLayoutParams(actLp);

            Button btnBook = new Button(this);
            btnBook.setText("📅 " + EventEaseLanguageHelper.tr(this, "Book Vendor Now"));
            btnBook.setAllCaps(false);
            btnBook.setTextSize(13.5f);
            btnBook.setTypeface(btnBook.getTypeface(), Typeface.BOLD);
            btnBook.setTextColor(Color.WHITE);
            btnBook.setBackgroundResource(R.drawable.bg_button_primary);
            LinearLayout.LayoutParams bookLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Math.round(44 * density));
            btnBook.setLayoutParams(bookLp);
            btnBook.setOnClickListener(v -> showBookingDialog(vendor));

            actRow.addView(btnBook);

            infoCol.addView(titleRow);
            infoCol.addView(tvSub);
            infoCol.addView(tvDesc);
            infoCol.addView(actRow);

            card.addView(infoCol);

            containerVendorList.addView(card);
        }
    }

    private int getVendorImageResId(String imgName) {
        if (imgName == null || imgName.trim().isEmpty()) return R.drawable.vendors_photography;
        try {
            int resId = getResources().getIdentifier(imgName.trim().toLowerCase(), "drawable", getPackageName());
            if (resId != 0) return resId;
        } catch (Exception ignored) {
        }
        return R.drawable.vendors_photography;
    }

    private void showBookingDialog(VendorStore.VendorItem vendor) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        float density = getResources().getDisplayMetrics().density;
        int pad = Math.round(20 * density);
        layout.setPadding(pad, pad, pad, pad);

        TextView tvTitle = new TextView(this);
        tvTitle.setText("📅 Book " + vendor.name);
        tvTitle.setTextSize(18f);
        tvTitle.setTypeface(tvTitle.getTypeface(), Typeface.BOLD);
        tvTitle.setTextColor(Color.parseColor("#181826"));

        TextView tvSub = new TextView(this);
        tvSub.setText(vendor.category + "  ·  " + vendor.priceRange);
        tvSub.setTextSize(13f);
        tvSub.setTypeface(tvSub.getTypeface(), Typeface.BOLD);
        tvSub.setTextColor(Color.parseColor("#7B3FE4"));
        tvSub.setPadding(0, Math.round(4 * density), 0, Math.round(14 * density));

        // Auto pre-fill registered user info from SharedPreferences
        android.content.SharedPreferences accountPrefs = getSharedPreferences(SignUpActivity.PREFS_ACCOUNT, MODE_PRIVATE);
        String savedName = accountPrefs.getString(SignUpActivity.KEY_REGISTERED_NAME, "");
        String savedPhone = accountPrefs.getString(SignUpActivity.KEY_REGISTERED_PHONE, "");

        EditText etName = new EditText(this);
        etName.setHint("Your Full Name");
        if (!TextUtils.isEmpty(savedName)) etName.setText(savedName);

        EditText etPhone = new EditText(this);
        etPhone.setHint("Phone / WhatsApp Number");
        etPhone.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        if (!TextUtils.isEmpty(savedPhone)) etPhone.setText(savedPhone);

        EditText etDate = new EditText(this);
        etDate.setHint("Booking Date (e.g. 25 Oct 2025)");

        EditText etNotes = new EditText(this);
        etNotes.setHint("Event Requirements / Notes (Optional)");

        layout.addView(tvTitle);
        layout.addView(tvSub);
        layout.addView(etName);
        layout.addView(etPhone);
        layout.addView(etDate);
        layout.addView(etNotes);

        builder.setView(layout);
        builder.setPositiveButton("Confirm Booking", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String date = etDate.getText().toString().trim();

            if (TextUtils.isEmpty(name)) {
                Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show();
                return;
            }

            saveVendorBookingToFirebaseAndPrefs(vendor, name, phone, date);

            new AlertDialog.Builder(this)
                    .setTitle("🎉 Booking Request Sent!")
                    .setMessage("Your booking request for " + vendor.name + " (" + vendor.category + ") has been placed successfully!\n\nVendor Contact: " + vendor.phone)
                    .setPositiveButton("OK", null)
                    .show();
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void saveVendorBookingToFirebaseAndPrefs(VendorStore.VendorItem vendor, String name, String phone, String date) {
        try {
            FirebaseEventsHelper.ensureInitialized(this);
            com.google.firebase.database.DatabaseReference ref = com.google.firebase.database.FirebaseDatabase.getInstance(FirebaseEventsHelper.DATABASE_URL).getReference("vendor_bookings").push();

            Map<String, Object> booking = new HashMap<>();
            booking.put("vendorId", vendor.id);
            booking.put("vendorName", vendor.name);
            booking.put("vendorCategory", vendor.category);
            booking.put("userName", name);
            booking.put("userPhone", phone);
            booking.put("bookingDate", date);
            booking.put("timestamp", System.currentTimeMillis());
            booking.put("status", "Confirmed Request");

            ref.setValue(booking);
        } catch (Exception e) {
            Log.w("VendorMarketplace", "Error saving booking to Firebase", e);
        }
    }
}
