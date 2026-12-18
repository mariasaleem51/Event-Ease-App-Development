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
 * Store holding 30 real Islamabad event venues and synchronizing all 30 venues
 * to Firebase Realtime Database under the "venues" node.
 */
public class VenueStore {

    private static final String TAG = "VenueStore";

    public interface VenuesCallback {
        void onVenuesLoaded(List<VenueItem> items);
    }

    public static class VenueItem {
        public String id;
        public String name;
        public String location;
        public int capacity;
        public String description;
        public int price;
        public boolean isFavorite;
        public String imageName;

        public VenueItem() {
        }

        public VenueItem(String id, String name, String location, int capacity, String description, int price, boolean isFavorite, String imageName) {
            this.id = id;
            this.name = name;
            this.location = location;
            this.capacity = capacity;
            this.description = description;
            this.price = price;
            this.isFavorite = isFavorite;
            this.imageName = imageName;
        }
    }

    private static final List<VenueItem> venueList = new ArrayList<>();

    static {
        initDefaultVenues();
    }

    private static void initDefaultVenues() {
        if (!venueList.isEmpty()) {
            return;
        }

        venueList.add(new VenueItem("v1", "Serena Hotel Sheesh Mahal", "Islamabad", 1000, "Royal 5-star venue with exquisite decor and grand stage.", 350000, true, "serena"));
        venueList.add(new VenueItem("v2", "Monal Marquee & Lawns", "Margalla Hills, Islamabad", 500, "Outdoor lawn with scenic Margalla hills view and BBQ.", 180000, true, "monal"));
        venueList.add(new VenueItem("v3", "Marriott Marquee & Ballroom", "Islamabad", 750, "Premier hotel banquet with multi-course dinner setup.", 280000, false, "marriot_marquee"));
        venueList.add(new VenueItem("v4", "Islamabad Club Lawn", "Islamabad", 500, "Exclusive lush green lawn with executive catering.", 150000, true, "islmabaad_club_lawn"));
        venueList.add(new VenueItem("v5", "Gun & Country Club Lawns", "Islamabad", 400, "Open hill-view lawn with parking and security.", 135000, false, "gun_and_country_club"));
        venueList.add(new VenueItem("v6", "Aura Grand Marquee", "E-11, Islamabad", 600, "Luxury marquee with grand chandeliers and AC.", 200000, true, "aura_grand_marquee"));
        venueList.add(new VenueItem("v7", "Harwan Marquee", "E-11, Islamabad", 550, "Spacious venue with bridal suite and stage lighting.", 160000, false, "harwan_marquee"));
        venueList.add(new VenueItem("v8", "Koral Marquee", "Koral Chowk, Islamabad", 350, "Elegant marquee hall with bridal room and stage.", 95000, true, "koral_marquee"));
        venueList.add(new VenueItem("v9", "The Monal Executive Lawn", "Pir Sohawa, Islamabad", 450, "Breathtaking mountain view venue for weddings.", 210000, false, "monal_executive_lawn"));
        venueList.add(new VenueItem("v10", "Majestic Marquee", "E-11, Islamabad", 700, "Grand hall with valet parking and royal stage.", 230000, true, "majestic_marquee"));
        venueList.add(new VenueItem("v11", "Royal Orchard Marquee", "Islamabad", 500, "Lush green lawn with floral decor and AC.", 140000, false, "royal_orchard"));
        venueList.add(new VenueItem("v12", "Centaurus Ballroom", "F-8, Islamabad", 300, "Luxury indoor ballroom in heart of Islamabad.", 175000, true, "centaurus_ballroom"));
        venueList.add(new VenueItem("v13", "Ramada Hotel Marquee", "Club Road, Islamabad", 650, "5-star hotel marquee with pool view and buffet.", 260000, false, "ramada"));
        venueList.add(new VenueItem("v14", "Hill View Hotel Banquet", "F-7, Islamabad", 250, "Boutique venue ideal for birthdays and corporate.", 85000, false, "hotel_hill_view"));
        venueList.add(new VenueItem("v15", "Margalla Hotel Grand Hall", "Islamabad", 400, "Classic banquet hall with full lighting and audio.", 120000, true, "margalla_hotel_grand_hall"));
        venueList.add(new VenueItem("v16", "Royal Palace Marquee", "E-11, Islamabad", 800, "Spacious marquee with crystal stage and valet.", 240000, false, "hotel_royal_palace"));
        venueList.add(new VenueItem("v17", "Empire Marquee", "E-11, Islamabad", 500, "Modern event hall with climate control and catering.", 150000, true, "empire_marquee"));
        venueList.add(new VenueItem("v18", "Crown Plaza Banquet", "Blue Area, Islamabad", 350, "Executive banquet hall in central Islamabad.", 110000, false, "hotel_crown"));
        venueList.add(new VenueItem("v19", "Regency Marquee", "Islamabad", 600, "Elegant venue with vast parking and garden.", 165000, false, "regency_marquee"));
        venueList.add(new VenueItem("v20", "Orchid Marquee", "E-11, Islamabad", 450, "Air-conditioned marquee with floral theme decor.", 130000, true, "orchid_marquee"));
        venueList.add(new VenueItem("v21", "Tulip Marquee", "Club Road, Islamabad", 550, "Waterfront marquee with sunset view and valet.", 190000, false, "tulip"));
        venueList.add(new VenueItem("v22", "Grand Palm Marquee", "Islamabad", 700, "Mega marquee for grand wedding receptions.", 220000, true, "grand_palm_marquee"));
        venueList.add(new VenueItem("v23", "Paradise Marquee", "Islamabad", 400, "Cozy indoor marquee with floral backdrop.", 100000, false, "paradise_marquee"));
        venueList.add(new VenueItem("v24", "Continental Marquee", "E-11, Islamabad", 500, "Luxury banquet hall with sound and light system.", 145000, false, "pak_continental_marquee"));
        venueList.add(new VenueItem("v25", "Pearl Continental Lawn", "Islamabad", 900, "5-star outdoor lawn with executive catering.", 310000, true, "pearl_continental_lawn"));
        venueList.add(new VenueItem("v26", "Executive Club Lawn", "F-6, Islamabad", 350, "Exclusive club venue in F-6 Islamabad.", 125000, false, "club_lawn"));
        venueList.add(new VenueItem("v27", "Capital Club Marquee", "Islamabad", 600, "Spacious marquee with VIP lounge and parking.", 185000, true, "club_marquee"));
        venueList.add(new VenueItem("v28", "Rose & Jasmine Garden Lawn", "Islamabad", 500, "Scenic garden lawn surrounded by natural flowers.", 90000, false, "rose_and_jasmine_garden_lawn"));
        venueList.add(new VenueItem("v29", "Serena Garden Lawn", "Islamabad", 800, "Luxury 5-star garden lawn for grand events.", 290000, true, "serena_garden_lawn"));
        venueList.add(new VenueItem("v30", "Rawal Lake View Lawn", "Lake View, Islamabad", 600, "Waterfront open lawn with fireworks and BBQ area.", 170000, true, "rawal_lake"));
    }

    public static synchronized List<VenueItem> getAllVenues() {
        if (venueList.isEmpty()) {
            initDefaultVenues();
        }
        return new ArrayList<>(venueList);
    }

    private static synchronized void updateLocalVenue(VenueItem updated) {
        if (updated == null || updated.id == null) {
            return;
        }
        for (int i = 0; i < venueList.size(); i++) {
            if (updated.id.equals(venueList.get(i).id)) {
                venueList.set(i, updated);
                return;
            }
        }
        venueList.add(updated);
    }

    /**
     * Synchronizes all 30 venues directly to Firebase Realtime Database under the "venues" node.
     */
    public static void syncVenuesToFirebase(Context context) {
        java.util.concurrent.Executors.newSingleThreadExecutor().execute(() -> {
            try {
                FirebaseEventsHelper.ensureInitialized(context);
                DatabaseReference ref = FirebaseDatabase.getInstance(FirebaseEventsHelper.DATABASE_URL).getReference("venues");

                List<VenueItem> allVenues = getAllVenues();
                java.util.Map<String, Object> values = new java.util.HashMap<>();
                for (VenueItem venue : allVenues) {
                    values.put(venue.id, venue);
                }
                ref.updateChildren(values);
                Log.d(TAG, "All 30 venues successfully synced to RTDB 'venues' node.");
            } catch (Exception e) {
                Log.w(TAG, "Error syncing 30 venues to RTDB", e);
            }
        });
    }

    /**
     * Loads all 30 venues from Firebase Realtime Database.
     */
    public static void fetchVenuesFromFirebase(Context context, VenuesCallback callback) {
        try {
            FirebaseEventsHelper.ensureInitialized(context);
            DatabaseReference ref = FirebaseDatabase.getInstance(FirebaseEventsHelper.DATABASE_URL).getReference("venues");

            ref.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists() && snapshot.hasChildren()) {
                        for (DataSnapshot child : snapshot.getChildren()) {
                            VenueItem item = child.getValue(VenueItem.class);
                            if (item != null && item.id != null) {
                                updateLocalVenue(item);
                            }
                        }
                    } else {
                        syncVenuesToFirebase(context);
                    }
                    if (callback != null) {
                        callback.onVenuesLoaded(getAllVenues());
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.w(TAG, "RTDB venues fetch cancelled: " + error.getMessage());
                    if (callback != null) {
                        callback.onVenuesLoaded(getAllVenues());
                    }
                }
            });
        } catch (Exception e) {
            Log.w(TAG, "RTDB venues fetch skipped: " + e.getMessage(), e);
            if (callback != null) {
                callback.onVenuesLoaded(getAllVenues());
            }
        }
    }
}