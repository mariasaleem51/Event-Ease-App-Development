package com.example.eventease;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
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

            // Top Blank Photo Container (Space reserved for adding custom photos later)
            FrameLayout imgBox = new FrameLayout(this);
            imgBox.setBackgroundResource(R.drawable.bg_venue_image_oval);
            LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, imgHeight
            );
            imgBox.setLayoutParams(imgLp);
            imgBox.setClipToOutline(true);

            TextView tvBlankPlaceholder = new TextView(this);
            tvBlankPlaceholder.setText("📷 " + vendor.name + "\n(Blank Photo Frame - Add Photo Later)");
            tvBlankPlaceholder.setTextColor(Color.parseColor("#7B3FE4"));
            tvBlankPlaceholder.setTextSize(13f);
            tvBlankPlaceholder.setGravity(Gravity.CENTER);
            tvBlankPlaceholder.setTypeface(tvBlankPlaceholder.getTypeface(), Typeface.BOLD);
            FrameLayout.LayoutParams pLp = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT
            );
            pLp.gravity = Gravity.CENTER;
            tvBlankPlaceholder.setLayoutParams(pLp);
            imgBox.addView(tvBlankPlaceholder);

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

            // Action Buttons (Call & WhatsApp)
            LinearLayout actRow = new LinearLayout(this);
            actRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            actLp.topMargin = Math.round(12 * density);
            actRow.setLayoutParams(actLp);

            Button btnCall = new Button(this);
            btnCall.setText("📞 " + EventEaseLanguageHelper.tr(this, "Direct Call"));
            btnCall.setAllCaps(false);
            btnCall.setTextSize(12.5f);
            btnCall.setTextColor(Color.parseColor("#2B2A3C"));
            btnCall.setBackgroundResource(R.drawable.bg_button_secondary);
            LinearLayout.LayoutParams callLp = new LinearLayout.LayoutParams(0, Math.round(40 * density), 1f);
            callLp.rightMargin = Math.round(6 * density);
            btnCall.setLayoutParams(callLp);
            btnCall.setOnClickListener(v -> {
                try {
                    Intent dialIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + vendor.phone));
                    startActivity(dialIntent);
                } catch (Exception e) {
                    Toast.makeText(this, "Calling: " + vendor.phone, Toast.LENGTH_SHORT).show();
                }
            });

            Button btnWa = new Button(this);
            btnWa.setText("💬 " + EventEaseLanguageHelper.tr(this, "WhatsApp Book"));
            btnWa.setAllCaps(false);
            btnWa.setTextSize(12.5f);
            btnWa.setTextColor(Color.WHITE);
            btnWa.setBackgroundResource(R.drawable.bg_button_primary);
            LinearLayout.LayoutParams waLp = new LinearLayout.LayoutParams(0, Math.round(40 * density), 1.2f);
            waLp.leftMargin = Math.round(6 * density);
            btnWa.setLayoutParams(waLp);
            btnWa.setOnClickListener(v -> {
                try {
                    String url = "https://api.whatsapp.com/send?phone=" + vendor.phone + "&text=" + Uri.encode("Hello " + vendor.name + ", I found your profile on EventEase and want to book your " + vendor.category + " services!");
                    Intent waIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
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

            containerVendorList.addView(card);
        }
    }

    private int getVendorImageResId(String imgName) {
        if ("img_wedding".equalsIgnoreCase(imgName)) return R.drawable.img_wedding;
        if ("monal".equalsIgnoreCase(imgName)) return R.drawable.monal;
        if ("serena".equalsIgnoreCase(imgName)) return R.drawable.serena;
        if ("img_party".equalsIgnoreCase(imgName)) return R.drawable.img_party;
        if ("img_engagement".equalsIgnoreCase(imgName)) return R.drawable.img_engagement;
        if ("ramada".equalsIgnoreCase(imgName)) return R.drawable.ramada;
        if ("img_birthday".equalsIgnoreCase(imgName)) return R.drawable.img_birthday;
        if ("img_corporate".equalsIgnoreCase(imgName)) return R.drawable.img_corporate;
        return R.drawable.img_party;
    }
}
