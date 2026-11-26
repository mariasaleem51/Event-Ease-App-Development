package com.example.eventease;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Helper class managing local SharedPreferences persistence and Firebase Realtime Database
 * synchronization for event guest lists (supporting up to 500+ guests per event).
 */
public class GuestStore {

    private static final String TAG = "GuestStore";
    private static final String PREF_NAME = "EventEaseGuestPrefs_v2";
    private static final String KEY_GUESTS_PREFIX = "guests_for_";

    public interface GuestsCallback {
        void onGuestsLoaded(List<GuestItem> guests);
    }

    private GuestStore() {
    }

    private static String getPrefKey(String eventTitle) {
        String clean = (eventTitle != null ? eventTitle.trim().toLowerCase() : "default");
        return KEY_GUESTS_PREFIX + clean.replaceAll("[^a-z0-9]", "_");
    }

    private static DatabaseReference getGuestsRef(Context context, String eventTitle) {
        FirebaseEventsHelper.ensureInitialized(context);
        String nodeKey = getPrefKey(eventTitle);
        return FirebaseDatabase.getInstance(FirebaseEventsHelper.DATABASE_URL)
                .getReference("guest_lists")
                .child(nodeKey);
    }

    /**
     * Retrieves guests for an event. Loads from SharedPreferences if available;
     * otherwise seeds initial guests up to targetCount and saves them locally & to Firebase.
     */
    public static synchronized List<GuestItem> getGuests(Context context, String eventTitle, int targetCount) {
        List<GuestItem> guests = loadFromPreferences(context, eventTitle);
        if (guests.isEmpty() || guests.size() < targetCount) {
            guests = seedInitialGuests(eventTitle, targetCount, guests);
            saveToPreferences(context, eventTitle, guests);
            syncGuestsToFirebase(context, eventTitle, guests);
        }
        return guests;
    }

    public static synchronized void saveGuests(Context context, String eventTitle, List<GuestItem> guests) {
        saveToPreferences(context, eventTitle, guests);
        syncGuestsToFirebase(context, eventTitle, guests);
    }

    public static synchronized void addGuest(Context context, String eventTitle, GuestItem newGuest, int targetCount) {
        List<GuestItem> guests = getGuests(context, eventTitle, targetCount);
        if (newGuest != null) {
            guests.add(0, newGuest);
            saveGuests(context, eventTitle, guests);
        }
    }

    public static synchronized int getGuestCount(Context context, String eventTitle, int fallbackCount) {
        List<GuestItem> guests = getGuests(context, eventTitle, fallbackCount);
        return guests.size();
    }

    /**
     * Ensures guest lists for all events in EventsListStore are generated, saved,
     * and synced to Firebase Realtime Database under "guest_lists/guests_for_<event_title>".
     */
    public static synchronized void syncAllEventsGuestsToFirebase(Context context) {
        if (context == null) {
            return;
        }
        try {
            List<EventsListStore.EventCardItem> items = EventsListStore.getAllItems();
            for (EventsListStore.EventCardItem item : items) {
                if (item != null && item.title != null && !item.title.trim().isEmpty()) {
                    int count = extractGuestCount(item.timeAndGuests);
                    getGuests(context, item.title, count);
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "Error syncing all guests to Firebase", e);
        }
    }

    private static int extractGuestCount(String timeAndGuests) {
        if (timeAndGuests == null) return 30;
        try {
            if (timeAndGuests.contains("·")) {
                String secondPart = timeAndGuests.split("·")[1].replaceAll("[^0-9]", "").trim();
                if (!secondPart.isEmpty()) {
                    return Integer.parseInt(secondPart);
                }
            }
            String digits = timeAndGuests.replaceAll("[^0-9]", "").trim();
            if (!digits.isEmpty()) {
                return Integer.parseInt(digits);
            }
        } catch (Exception ignored) {
        }
        return 30;
    }

    /**
     * Fetches guest list asynchronously from Firebase Realtime Database under "guest_lists/guests_for_<eventTitle>".
     */
    public static void fetchGuestsFromFirebase(Context context, String eventTitle, int targetCount, GuestsCallback callback) {
        try {
            DatabaseReference ref = getGuestsRef(context, eventTitle);
            ref.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    List<GuestItem> loaded = new ArrayList<>();
                    if (snapshot.exists()) {
                        DataSnapshot itemsChild = snapshot.hasChild("guests") ? snapshot.child("guests") : snapshot;
                        for (DataSnapshot child : itemsChild.getChildren()) {
                            GuestItem item = child.getValue(GuestItem.class);
                            if (item != null && item.name != null && !item.name.isEmpty()) {
                                loaded.add(item);
                            }
                        }
                    }
                    if (loaded.isEmpty()) {
                        loaded = getGuests(context, eventTitle, targetCount);
                    } else {
                        if (loaded.size() < targetCount) {
                            loaded = seedInitialGuests(eventTitle, targetCount, loaded);
                        }
                        saveToPreferences(context, eventTitle, loaded);
                        syncGuestsToFirebase(context, eventTitle, loaded);
                    }
                    if (callback != null) {
                        callback.onGuestsLoaded(loaded);
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.w(TAG, "Firebase guest fetch cancelled: " + error.getMessage());
                    List<GuestItem> fallbackList = getGuests(context, eventTitle, targetCount);
                    if (callback != null) {
                        callback.onGuestsLoaded(fallbackList);
                    }
                }
            });
        } catch (Exception e) {
            Log.w(TAG, "Error fetching guests from Firebase", e);
            List<GuestItem> fallbackList = getGuests(context, eventTitle, targetCount);
            if (callback != null) {
                callback.onGuestsLoaded(fallbackList);
            }
        }
    }

    private static List<GuestItem> loadFromPreferences(Context context, String eventTitle) {
        List<GuestItem> list = new ArrayList<>();
        if (context == null) {
            return list;
        }
        try {
            SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            String jsonStr = prefs.getString(getPrefKey(eventTitle), null);
            if (jsonStr != null && !jsonStr.trim().isEmpty()) {
                JSONArray arr = new JSONArray(jsonStr);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    list.add(new GuestItem(
                            obj.optString("id"),
                            obj.optString("name"),
                            obj.optString("phone"),
                            obj.optString("email"),
                            obj.optString("invitationStatus", "Sent"),
                            obj.optString("rsvpStatus", "Attending")
                    ));
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "Error loading guests from prefs", e);
        }
        return list;
    }

    private static void saveToPreferences(Context context, String eventTitle, List<GuestItem> guests) {
        if (context == null || guests == null) {
            return;
        }
        try {
            JSONArray arr = new JSONArray();
            for (GuestItem g : guests) {
                JSONObject obj = new JSONObject();
                obj.put("id", g.id);
                obj.put("name", g.name);
                obj.put("phone", g.phone);
                obj.put("email", g.email);
                obj.put("invitationStatus", g.invitationStatus);
                obj.put("rsvpStatus", g.rsvpStatus);
                arr.put(obj);
            }
            SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            prefs.edit().putString(getPrefKey(eventTitle), arr.toString()).apply();
        } catch (Exception e) {
            Log.w(TAG, "Error saving guests to prefs", e);
        }
    }

    private static void syncGuestsToFirebase(Context context, String eventTitle, List<GuestItem> guests) {
        try {
            DatabaseReference ref = getGuestsRef(context, eventTitle);
            ref.child("event_title").setValue(eventTitle);
            ref.child("total_guests").setValue(guests != null ? guests.size() : 0);
            ref.child("guests").setValue(guests)
                    .addOnSuccessListener(aVoid -> Log.d(TAG, "Synced " + (guests != null ? guests.size() : 0) + " guests to Firebase Realtime DB for: " + eventTitle))
                    .addOnFailureListener(e -> Log.w(TAG, "Firebase guest sync error: " + e.getMessage()));
        } catch (Exception e) {
            Log.w(TAG, "Failed to sync guests to RTDB", e);
        }
    }

    private static List<GuestItem> seedInitialGuests(String eventTitle, int targetCount, List<GuestItem> existingList) {
        List<GuestItem> guestList = new ArrayList<>();
        if (existingList != null && !existingList.isEmpty()) {
            guestList.addAll(existingList);
        }

        if (guestList.isEmpty()) {
            String lowerTitle = eventTitle != null ? eventTitle.toLowerCase() : "";

            if (lowerTitle.contains("wedding") || lowerTitle.contains("shaadi") || lowerTitle.contains("nikah")) {
                guestList.add(new GuestItem("g_1", "Omer Shah", "0302 5566778", "omer@example.com", "Sent", "Attending"));
                guestList.add(new GuestItem("g_2", "Mahnoor Tariq", "0313 8899001", "mahnoor@example.com", "Sent", "Attending"));
                guestList.add(new GuestItem("g_3", "Daniyal Sheikh", "0334 1122334", "daniyal@example.com", "Sent", "Attending"));
                guestList.add(new GuestItem("g_4", "Hira Yousaf", "0323 4455667", "hira@example.com", "Sent", "Invited"));
                guestList.add(new GuestItem("g_5", "Saad Iqbal", "0346 7788990", "saad@example.com", "Sent", "Not Attending"));
                guestList.add(new GuestItem("g_6", "Sana Imran", "0303 9900112", "sana@example.com", "Sent", "Attending"));
                guestList.add(new GuestItem("g_7", "Asad Rehman", "0314 3344556", "asad@example.com", "Sent", "Attending"));
                guestList.add(new GuestItem("g_8", "Nimra Kashif", "0324 6677889", "nimra@example.com", "Not Sent", "Invited"));
            } else if (lowerTitle.contains("graduation")) {
                guestList.add(new GuestItem("g_1", "Zohaib Hassan", "0305 1122334", "zohaib@example.com", "Sent", "Attending"));
                guestList.add(new GuestItem("g_2", "Anum Fatima", "0316 4455667", "anum@example.com", "Sent", "Attending"));
                guestList.add(new GuestItem("g_3", "Shahzaib Ali", "0336 7788990", "shahzaib@example.com", "Sent", "Invited"));
                guestList.add(new GuestItem("g_4", "Laiba Noor", "0326 9900112", "laiba@example.com", "Sent", "Not Attending"));
                guestList.add(new GuestItem("g_5", "Haris Mehmood", "0347 3344556", "haris@example.com", "Sent", "Attending"));
            } else if (lowerTitle.contains("engagement")) {
                guestList.add(new GuestItem("g_1", "Taimoor Khan", "0307 1122334", "taimoor@example.com", "Sent", "Attending"));
                guestList.add(new GuestItem("g_2", "Mariam Saeed", "0318 4455667", "mariam@example.com", "Sent", "Attending"));
                guestList.add(new GuestItem("g_3", "Bilal Arshad", "0338 7788990", "bilal@example.com", "Sent", "Invited"));
                guestList.add(new GuestItem("g_4", "Rabia Shah", "0328 9900112", "rabia@example.com", "Sent", "Not Attending"));
            } else {
                guestList.add(new GuestItem("g_1", "Ali Khan", "0300 1234567", "ali@example.com", "Sent", "Attending"));
                guestList.add(new GuestItem("g_2", "Sara Ahmed", "0312 9876543", "sara@example.com", "Sent", "Attending"));
                guestList.add(new GuestItem("g_3", "Hamza Raza", "0333 4567890", "hamza@example.com", "Sent", "Invited"));
                guestList.add(new GuestItem("g_4", "Ayesha Siddiqui", "0321 7654321", "ayesha@example.com", "Sent", "Attending"));
                guestList.add(new GuestItem("g_5", "Zainab Malik", "0345 1122334", "zainab@example.com", "Sent", "Not Attending"));
                guestList.add(new GuestItem("g_6", "Usman Farooq", "0301 9988776", "usman@example.com", "Not Sent", "Invited"));
                guestList.add(new GuestItem("g_7", "Fatima Zahra", "0315 5544332", "fatima@example.com", "Sent", "Not Attending"));
                guestList.add(new GuestItem("g_8", "Bilal Hassan", "0322 8877665", "bilal@example.com", "Sent", "Attending"));
            }
        }

        String[] extraFirstNames = new String[]{
                "Ali", "Sara", "Ahmed", "Fatima", "Ayesha", "Hamza", "Zainab", "Usman", "Bilal", "Sana",
                "Omer", "Hira", "Asad", "Nimra", "Saad", "Laiba", "Zohaib", "Mariam", "Taimoor", "Haris",
                "Daniyal", "Mahnoor", "Zoha", "Mustafa", "Rabia", "Anum", "Shahzaib", "Tariq", "Yousaf", "Kashif"
        };
        String[] extraLastNames = new String[]{
                "Khan", "Ahmed", "Raza", "Siddiqui", "Malik", "Farooq", "Zahra", "Hassan", "Shah", "Tariq",
                "Sheikh", "Iqbal", "Rehman", "Mehmood", "Saeed", "Yousaf", "Arshad", "Imran", "Kashif", "Qureshi"
        };

        if (targetCount > guestList.size()) {
            int currentSize = guestList.size();
            int extraNeeded = targetCount - currentSize;
            for (int i = 1; i <= extraNeeded; i++) {
                int totalIdx = currentSize + i;
                String rsvp = (totalIdx % 5 == 0) ? "Not Attending" : ((totalIdx % 3 == 0) ? "Invited" : "Attending");
                String fName = extraFirstNames[(totalIdx - 1) % extraFirstNames.length];
                String lName = extraLastNames[(totalIdx - 1) % extraLastNames.length];
                int countSuffix = totalIdx / extraFirstNames.length;
                String name = fName + " " + lName + (countSuffix > 0 ? (" " + countSuffix) : "");

                guestList.add(new GuestItem(
                        "g_extra_" + totalIdx,
                        name.trim(),
                        "03" + String.format(java.util.Locale.US, "%02d %07d", (10 + (totalIdx % 38)), (1000000 + ((totalIdx * 13) % 8999999))),
                        fName.toLowerCase() + totalIdx + "@example.com",
                        "Sent",
                        rsvp
                ));
            }
        }
        return guestList;
    }
}