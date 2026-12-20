package com.example.eventease;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

/**
 * Store holding Vendor Marketplace directory for Photographers, Caterers, DJs, and Decorators
 * and synchronizing all vendors to Firebase Realtime Database under the "vendors" node.
 */
public class VendorStore {

    private static final String TAG = "VendorStore";

    public interface VendorsCallback {
        void onVendorsLoaded(List<VendorItem> items);
    }

    public static class VendorItem {
        public String id;
        public String name;
        public String category; // Photographer, Caterer, DJ, Decorator
        public String rating;
        public String priceRange;
        public String phone;
        public String description;
        public String imageName;

        public VendorItem() {
        }

        public VendorItem(String id, String name, String category, String rating, String priceRange, String phone, String description, String imageName) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.rating = rating;
            this.priceRange = priceRange;
            this.phone = phone;
            this.description = description;
            this.imageName = imageName;
        }
    }

    private static final List<VendorItem> vendorList = new ArrayList<>();

    static {
        initDefaultVendors();
    }

    private static void initDefaultVendors() {
        if (!vendorList.isEmpty()) return;

        vendorList.add(new VendorItem("v_01", "Maha's Photography & Films", "Photographer", "4.9 ⭐", "PKR 45,000 - 120,000", "+923001234567", "Cinematic wedding shoots, drone coverage, and candid albums.", "vendors_photography"));
        vendorList.add(new VendorItem("v_02", "Royal Gourmet Catering & Buffet", "Caterer", "4.8 ⭐", "PKR 1,500 / guest", "+923009876543", "5-star continental, traditional BBQ, and live cooking counters.", "vendors_catering"));
        vendorList.add(new VendorItem("v_03", "Aura Stage & Floral Decorators", "Decorator", "4.9 ⭐", "PKR 80,000 - 250,000", "+923125557788", "Luxury fresh flower stages, entryway tunnels, and LED setups.", "vendors_stage"));
        vendorList.add(new VendorItem("v_04", "DJ Capital Sound & Light Beats", "DJ", "4.7 ⭐", "PKR 35,000 / night", "+923334445566", "High-power sound system, fog machines, and dynamic dance floor lights.", "vendors_dj"));

        vendorList.add(new VendorItem("v_05", "Studio X Cinematic Weddings", "Photographer", "4.8 ⭐", "PKR 60,000 - 150,000", "+923018889900", "Bridal portraiture, pre-wedding teasers, and 4K video editing.", "vendors_cinemtic"));
        vendorList.add(new VendorItem("v_06", "Islamabad Spice & Feast Caterers", "Caterer", "4.7 ⭐", "PKR 1,200 / guest", "+923217771122", "Authentic Biryani, Karahi, Mithai, and mocktail stations.", "vendors_spics_feast_caterors"));
        vendorList.add(new VendorItem("v_07", "Blossom Theme Event Decorators", "Decorator", "4.8 ⭐", "PKR 50,000 - 180,000", "+923456662233", "Minimalist pastel themes, balloon arches, and birthday backdrops.", "vendors_blossom_theme"));
        vendorList.add(new VendorItem("v_08", "SoundWave DJ & Anchor Crew", "DJ", "4.6 ⭐", "PKR 30,000 / night", "+923021113344", "Professional MC/Anchor, party remixes, and concert sound audio.", "vendors_dj_anchor_crew"));
    }

    public static synchronized List<VendorItem> getAllVendors() {
        if (vendorList.isEmpty()) {
            initDefaultVendors();
        }
        return new ArrayList<>(vendorList);
    }

    private static synchronized void updateLocalVendor(VendorItem updated) {
        if (updated == null || updated.id == null) return;
        for (int i = 0; i < vendorList.size(); i++) {
            if (updated.id.equals(vendorList.get(i).id)) {
                vendorList.set(i, updated);
                return;
            }
        }
        vendorList.add(updated);
    }

    /**
     * Synchronizes all vendor items directly to Firebase Realtime Database under the "vendors" node.
     */
    public static void syncVendorsToFirebase(Context context) {
        java.util.concurrent.Executors.newSingleThreadExecutor().execute(() -> {
            try {
                FirebaseEventsHelper.ensureInitialized(context);
                DatabaseReference ref = FirebaseDatabase.getInstance(FirebaseEventsHelper.DATABASE_URL).getReference("vendors");

                List<VendorItem> allVendors = getAllVendors();
                java.util.Map<String, Object> values = new java.util.HashMap<>();
                for (VendorItem vendor : allVendors) {
                    values.put(vendor.id, vendor);
                }
                ref.updateChildren(values);
                Log.d(TAG, "All vendors successfully synced to RTDB 'vendors' node.");
            } catch (Exception e) {
                Log.w(TAG, "Error syncing vendors to RTDB", e);
            }
        });
    }

    /**
     * Loads vendors asynchronously from Firebase Realtime Database under "vendors" node.
     */
    public static void fetchVendorsFromFirebase(Context context, VendorsCallback callback) {
        try {
            FirebaseEventsHelper.ensureInitialized(context);
            DatabaseReference ref = FirebaseDatabase.getInstance(FirebaseEventsHelper.DATABASE_URL).getReference("vendors");

            ref.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists() && snapshot.hasChildren()) {
                        for (DataSnapshot child : snapshot.getChildren()) {
                            VendorItem item = child.getValue(VendorItem.class);
                            if (item != null && item.id != null) {
                                updateLocalVendor(item);
                            }
                        }
                    } else {
                        syncVendorsToFirebase(context);
                    }
                    if (callback != null) {
                        callback.onVendorsLoaded(getAllVendors());
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.w(TAG, "RTDB vendors fetch cancelled: " + error.getMessage());
                    if (callback != null) {
                        callback.onVendorsLoaded(getAllVendors());
                    }
                }
            });
        } catch (Exception e) {
            Log.w(TAG, "RTDB vendors fetch skipped: " + e.getMessage(), e);
            if (callback != null) {
                callback.onVendorsLoaded(getAllVendors());
            }
        }
    }
}
