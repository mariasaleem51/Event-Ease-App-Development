package com.example.eventease;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Event store holding events with local SharedPreferences persistence
 * and synchronization with Firebase Realtime Database.
 */
public class EventsListStore {

    private static final String TAG = "EventsListStore";

    // Adjustable SharedPreferences keys and default status
    private static final String PREF_NAME = "EventEasePrefs";
    private static final String KEY_EVENTS_JSON = "saved_events_json";
    public static final String DEFAULT_STATUS = "Upcoming";

    public static class EventCardItem {
        public String id;
        public String day;
        public String month;
        public String title;
        public String timeAndGuests;
        public String status;
        public String budget;

        public EventCardItem(
                String id,
                String day,
                String month,
                String title,
                String timeAndGuests,
                String status
        ) {
            this(id, day, month, title, timeAndGuests, status, getCategoryDefaultBudget(title));
        }

        public EventCardItem(
                String id,
                String day,
                String month,
                String title,
                String timeAndGuests,
                String status,
                String budget
        ) {
            this.id = id;
            this.day = day;
            this.month = month;
            this.title = title;
            this.timeAndGuests = timeAndGuests;
            this.status = status;
            this.budget = (budget != null && !budget.trim().isEmpty()) ? budget.trim() : getCategoryDefaultBudget(title);
        }
    }

    private static final List<EventCardItem> ITEMS = new ArrayList<>();
    private static boolean initialized = false;
    private static boolean prefsLoaded = false;

    static {
        seedMoreEvents();
    }

    private EventsListStore() {
    }

    public static String getCategoryDefaultBudget(String title) {
        String t = title != null ? title.toLowerCase() : "";
        if (t.contains("wedding") || t.contains("shaadi") || t.contains("nikah")) {
            return "Rs. 500,000";
        } else if (t.contains("engagement")) {
            return "Rs. 150,000";
        } else if (t.contains("graduation")) {
            return "Rs. 30,000";
        } else if (t.contains("anniversary")) {
            return "Rs. 100,000";
        } else if (t.contains("corporate")) {
            return "Rs. 80,000";
        } else if (t.contains("annual")) {
            return "Rs. 120,000";
        }
        return "Rs. 50,000";
    }

    public static synchronized void seedMoreEvents() {
        if (initialized) {
            return;
        }
        initialized = true;
        ITEMS.add(new EventCardItem("evt_1", "12", "DEC", "Birthday Party", "7:00 PM · 30 guests", "Upcoming", "Rs. 50,000"));
        ITEMS.add(new EventCardItem("evt_2", "20", "JAN", "Wedding", "6:00 PM · 200 guests", "Upcoming", "Rs. 500,000"));
        ITEMS.add(new EventCardItem("evt_3", "03", "OCT", "Graduation Party", "5:00 PM · 60 guests", "Completed", "Rs. 30,000"));
        ITEMS.add(new EventCardItem("evt_4", "18", "DEC", "Engagement Dinner", "8:00 PM · 80 guests", "Upcoming", "Rs. 150,000"));
        ITEMS.add(new EventCardItem("evt_5", "25", "DEC", "Anniversary Gala", "7:30 PM · 100 guests", "Upcoming", "Rs. 100,000"));
        ITEMS.add(new EventCardItem("evt_6", "10", "NOV", "Corporate Meetup", "3:00 PM · 45 guests", "Completed", "Rs. 80,000"));
        ITEMS.add(new EventCardItem("evt_7", "05", "FEB", "Annual Party", "9:00 PM · 120 guests", "Upcoming", "Rs. 120,000"));
    }

    /**
     * Loads permanently saved events from SharedPreferences so user-added,
     * edited, or deleted events stay intact after restarting the app.
     */
    public static synchronized void loadFromPreferences(Context context) {
        if (context == null) {
            return;
        }
        try {
            SharedPreferences prefs = context.getApplicationContext()
                    .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            String jsonStr = prefs.getString(KEY_EVENTS_JSON, null);
            if (jsonStr != null && !jsonStr.trim().isEmpty()) {
                ITEMS.clear();
                initialized = true;
                JSONArray arr = new JSONArray(jsonStr);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    String itemTitle = obj.optString("title");
                    EventCardItem item = new EventCardItem(
                            obj.optString("id"),
                            obj.optString("day"),
                            obj.optString("month"),
                            itemTitle,
                            obj.optString("timeAndGuests"),
                            obj.optString("status"),
                            obj.optString("budget", getCategoryDefaultBudget(itemTitle))
                    );
                    addEventInternal(item);
                }
                prefsLoaded = true;
            } else if (!prefsLoaded) {
                prefsLoaded = true;
                saveToPreferences(context);
            }
            GuestStore.syncAllEventsGuestsToFirebase(context);
            BudgetStore.syncAllEventsBudgetsToFirebase(context);
        } catch (Exception e) {
            Log.w(TAG, "Error loading events from preferences", e);
        }
    }

    /**
     * Saves the current list of events permanently to SharedPreferences.
     */
    public static synchronized void saveToPreferences(Context context) {
        if (context == null) {
            return;
        }
        try {
            JSONArray arr = new JSONArray();
            for (EventCardItem item : ITEMS) {
                JSONObject obj = new JSONObject();
                obj.put("id", item.id);
                obj.put("day", item.day);
                obj.put("month", item.month);
                obj.put("title", item.title);
                obj.put("timeAndGuests", item.timeAndGuests);
                obj.put("status", item.status);
                obj.put("budget", item.budget);
                arr.put(obj);
            }
            SharedPreferences prefs = context.getApplicationContext()
                    .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            prefs.edit().putString(KEY_EVENTS_JSON, arr.toString()).apply();
            prefsLoaded = true;
        } catch (Exception e) {
            Log.w(TAG, "Error saving events to preferences", e);
        }
    }

    public static synchronized List<EventCardItem> getAllItems() {
        return new ArrayList<>(ITEMS);
    }

    public static synchronized void clearAll() {
        ITEMS.clear();
    }

    private static void addEventInternal(EventCardItem item) {
        if (item == null || item.id == null) {
            return;
        }
        for (int i = 0; i < ITEMS.size(); i++) {
            if (item.id.equals(ITEMS.get(i).id)) {
                ITEMS.set(i, item);
                return;
            }
        }
        ITEMS.add(0, item);
    }

    public static synchronized void addEvent(EventCardItem item) {
        if (item == null) {
            return;
        }
        addEventInternal(item);
    }

    public static synchronized void addEvent(Context context, EventCardItem item) {
        addEvent(item);
        if (context != null) {
            saveToPreferences(context);
        }
    }

    public static synchronized void updateEvent(EventCardItem updated) {
        if (updated == null || updated.id == null) {
            return;
        }
        for (int i = 0; i < ITEMS.size(); i++) {
            if (updated.id.equals(ITEMS.get(i).id)) {
                ITEMS.set(i, updated);
                return;
            }
        }
    }

    public static synchronized void updateEvent(Context context, EventCardItem updated) {
        updateEvent(updated);
        if (context != null) {
            saveToPreferences(context);
        }
    }

    public static synchronized void deleteEvent(String id) {
        if (id == null) {
            return;
        }
        for (int i = 0; i < ITEMS.size(); i++) {
            if (id.equals(ITEMS.get(i).id)) {
                ITEMS.remove(i);
                return;
            }
        }
    }

    public static synchronized void deleteEvent(Context context, String id) {
        deleteEvent(id);
        if (context != null) {
            saveToPreferences(context);
        }
    }
}