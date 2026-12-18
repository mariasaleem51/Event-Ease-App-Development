package com.example.eventease;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Helper linking EventItem and persistent EventsListStore (SharedPreferences)
 * with Firebase Realtime Database under the "events" node.
 */
public class FirebaseEventsHelper {

    private static final String TAG = "FirebaseEventsHelper";

    // Adjustable Realtime Database URL, node name, and fallback display defaults
    public static final String DATABASE_URL = "https://eventease-f5502-default-rtdb.firebaseio.com";
    public static final String EVENTS_NODE = "events";
    public static final String DEFAULT_DAY = "15";
    public static final String DEFAULT_MONTH = "DEC";
    public static final String DEFAULT_TIME = "6:00 PM";
    public static final String DEFAULT_GUESTS = "50 guests";
    public static final String DEFAULT_STATUS = "Upcoming";

    private static boolean persistenceConfigured = false;

    public interface EventsCallback {
        void onEventsLoaded(List<EventItem> items);
    }

    public static class EventDateInfo {
        public int day = 15;
        public int monthIndex = 11; // 0-based
        public String monthStr = "DEC";
        public int year = 2026;
        public String formattedDate = "15 Dec 2026";
    }

    private FirebaseEventsHelper() {
    }

    public static synchronized void ensureInitialized(Context context) {
        if (context != null) {
            Context appCtx = context.getApplicationContext();
            if (FirebaseApp.getApps(appCtx).isEmpty()) {
                FirebaseApp.initializeApp(appCtx);
            }
        }
        if (!persistenceConfigured) {
            try {
                FirebaseDatabase db = FirebaseDatabase.getInstance(DATABASE_URL);
                db.setPersistenceEnabled(true);
                persistenceConfigured = true;
            } catch (Exception ignored) {
                persistenceConfigured = true;
            }
        }
    }

    private static DatabaseReference getEventsRef(Context context) {
        ensureInitialized(context);
        return FirebaseDatabase.getInstance(DATABASE_URL).getReference(EVENTS_NODE);
    }

    private static DatabaseReference getEventsRef() {
        return getEventsRef(null);
    }

    private static String nonEmptyOrDefault(String value, String fallback) {
        return (value != null && !value.trim().isEmpty()) ? value.trim() : fallback;
    }

    public static EventDateInfo parseEventDate(String dayStr, String monthStr, String rawDate) {
        EventDateInfo info = new EventDateInfo();
        java.util.Calendar today = java.util.Calendar.getInstance();
        int curYear = today.get(java.util.Calendar.YEAR);
        int curMonth = today.get(java.util.Calendar.MONTH);

        String combined = ((rawDate != null ? rawDate : "") + " " + (dayStr != null ? dayStr : "") + " " + (monthStr != null ? monthStr : "")).trim();

        // Check for 4-digit year e.g. 2024, 2025, 2026
        java.util.regex.Matcher yearMatcher = java.util.regex.Pattern.compile("\\b(20[2-9][0-9])\\b").matcher(combined);
        if (yearMatcher.find()) {
            try {
                info.year = Integer.parseInt(yearMatcher.group(1));
            } catch (Exception ignored) {
                info.year = curYear;
            }
        } else {
            int mIdx = parseMonthIndex(combined);
            if (mIdx >= 0 && mIdx < curMonth) {
                info.year = curYear;
            } else {
                info.year = 2026;
            }
        }

        int mIdx = parseMonthIndex(combined);
        if (mIdx >= 0) {
            info.monthIndex = mIdx;
        } else if (monthStr != null) {
            mIdx = parseMonthIndex(monthStr);
            if (mIdx >= 0) info.monthIndex = mIdx;
        }
        info.monthStr = getMonthAbbr(info.monthIndex);

        if (dayStr != null && !dayStr.trim().isEmpty()) {
            try {
                int d = Integer.parseInt(dayStr.replaceAll("[^0-9]", "").trim());
                if (d >= 1 && d <= 31) info.day = d;
            } catch (Exception ignored) {
            }
        } else if (rawDate != null) {
            java.util.regex.Matcher dayMatcher = java.util.regex.Pattern.compile("\\b([1-9]|[12][0-9]|3[01])\\b").matcher(rawDate);
            if (dayMatcher.find()) {
                try {
                    info.day = Integer.parseInt(dayMatcher.group(1));
                } catch (Exception ignored) {
                }
            }
        }

        String dayPadded = String.format(Locale.US, "%02d", info.day);
        String monthCap = info.monthStr.substring(0, 1).toUpperCase() + info.monthStr.substring(1).toLowerCase();
        info.formattedDate = dayPadded + " " + monthCap + " " + info.year;

        return info;
    }

    private static String getMonthAbbr(int monthIndex) {
        String[] months = new String[]{"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        if (monthIndex >= 0 && monthIndex < months.length) {
            return months[monthIndex];
        }
        return "Dec";
    }

    /**
     * Determines whether an event is "Completed" or "Upcoming" based on current system calendar date and year.
     */
    public static String calculateAutoStatus(String dayStr, String monthStr, String rawDate, String fallbackStatus) {
        try {
            EventDateInfo dateInfo = parseEventDate(dayStr, monthStr, rawDate);

            java.util.Calendar today = java.util.Calendar.getInstance();
            int currentYear = today.get(java.util.Calendar.YEAR);
            int currentMonth = today.get(java.util.Calendar.MONTH);
            int currentDay = today.get(java.util.Calendar.DAY_OF_MONTH);

            if (dateInfo.year < currentYear) {
                return "Completed";
            } else if (dateInfo.year > currentYear) {
                return "Upcoming";
            } else {
                if (dateInfo.monthIndex < currentMonth) {
                    return "Completed";
                } else if (dateInfo.monthIndex > currentMonth) {
                    return "Upcoming";
                } else {
                    if (dateInfo.day < currentDay) {
                        return "Completed";
                    } else {
                        return "Upcoming";
                    }
                }
            }
        } catch (Exception e) {
            return fallbackStatus != null ? fallbackStatus : DEFAULT_STATUS;
        }
    }

    public static String calculateAutoStatus(String dayStr, String monthStr, String fallbackStatus) {
        return calculateAutoStatus(dayStr, monthStr, "", fallbackStatus);
    }

    public static String getCleanMonthName(String monthInput) {
        if (monthInput == null || monthInput.trim().isEmpty()) {
            return "DEC";
        }
        String m = monthInput.trim().toUpperCase();

        if (m.contains("JAN") || m.equals("01") || m.equals("1")) return "JAN";
        if (m.contains("FEB") || m.equals("02") || m.equals("2")) return "FEB";
        if (m.contains("MAR") || m.equals("03") || m.equals("3")) return "MAR";
        if (m.contains("APR") || m.equals("04") || m.equals("4")) return "APR";
        if (m.contains("MAY") || m.equals("05") || m.equals("5")) return "MAY";
        if (m.contains("JUN") || m.equals("06") || m.equals("6")) return "JUN";
        if (m.contains("JUL") || m.equals("07") || m.equals("7")) return "JUL";
        if (m.contains("AUG") || m.equals("08") || m.equals("8")) return "AUG";
        if (m.contains("SEP") || m.equals("09") || m.equals("9")) return "SEP";
        if (m.contains("OCT") || m.equals("10")) return "OCT";
        if (m.contains("NOV") || m.equals("11")) return "NOV";
        if (m.contains("DEC") || m.equals("12")) return "DEC";

        try {
            int num = Integer.parseInt(m.replaceAll("[^0-9]", "").trim());
            String[] months = new String[]{"JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC"};
            if (num >= 1 && num <= 12) {
                return months[num - 1];
            }
        } catch (Exception ignored) {
        }
        return m.length() > 3 ? m.substring(0, 3) : m;
    }

    private static int parseMonthIndex(String monthStr) {
        if (monthStr == null) return -1;
        String m = monthStr.trim().toUpperCase();
        if (m.contains("JAN") || m.contains("/01/") || m.contains("-01-") || m.equals("01") || m.equals("1")) return 0;
        if (m.contains("FEB") || m.contains("/02/") || m.contains("-02-") || m.equals("02") || m.equals("2")) return 1;
        if (m.contains("MAR") || m.contains("/03/") || m.contains("-03-") || m.equals("03") || m.equals("3")) return 2;
        if (m.contains("APR") || m.contains("/04/") || m.contains("-04-") || m.equals("04") || m.equals("4")) return 3;
        if (m.contains("MAY") || m.contains("/05/") || m.contains("-05-") || m.equals("05") || m.equals("5")) return 4;
        if (m.contains("JUN") || m.contains("/06/") || m.contains("-06-") || m.equals("06") || m.equals("6")) return 5;
        if (m.contains("JUL") || m.contains("/07/") || m.contains("-07-") || m.equals("07") || m.equals("7")) return 6;
        if (m.contains("AUG") || m.contains("/08/") || m.contains("-08-") || m.equals("08") || m.equals("8")) return 7;
        if (m.contains("SEP") || m.contains("/09/") || m.contains("-09-") || m.equals("09") || m.equals("9")) return 8;
        if (m.contains("OCT") || m.contains("/10/") || m.contains("-10-") || m.equals("10")) return 9;
        if (m.contains("NOV") || m.contains("/11/") || m.contains("-11-") || m.equals("11")) return 10;
        if (m.contains("DEC") || m.contains("/12/") || m.contains("-12-") || m.equals("12")) return 11;
        return -1;
    }

    /**
     * Converts an EventItem into an EventsListStore.EventCardItem using consistent defaults and auto status.
     */
    public static EventsListStore.EventCardItem toCardItem(EventItem item, String fallbackTitle) {
        if (item == null) {
            return new EventsListStore.EventCardItem(
                    "evt_" + System.currentTimeMillis(),
                    DEFAULT_DAY,
                    DEFAULT_MONTH,
                    fallbackTitle,
                    DEFAULT_TIME + " · " + DEFAULT_GUESTS,
                    DEFAULT_STATUS
            );
        }
        String id = nonEmptyOrDefault(item.id, "evt_" + System.currentTimeMillis());
        item.id = id;

        String day = nonEmptyOrDefault(item.day, DEFAULT_DAY);
        String month = getCleanMonthName(nonEmptyOrDefault(item.month, DEFAULT_MONTH));
        item.month = month;
        String title = nonEmptyOrDefault(item.title, fallbackTitle);
        String rawStatus = nonEmptyOrDefault(item.status, DEFAULT_STATUS);
        String rawDate = nonEmptyOrDefault(item.date, "");
        String status = calculateAutoStatus(day, month, rawDate, rawStatus);
        item.status = status;

        String defaultSubtitle = nonEmptyOrDefault(item.time, DEFAULT_TIME)
                + " · "
                + nonEmptyOrDefault(item.guests, DEFAULT_GUESTS);
        String subtitle = nonEmptyOrDefault(item.timeAndGuests, defaultSubtitle);
        String budget = nonEmptyOrDefault(item.budget, EventsListStore.getCategoryDefaultBudget(title));

        return new EventsListStore.EventCardItem(id, day, month, title, subtitle, status, budget);
    }

    /**
     * Saves an EventItem permanently to SharedPreferences (EventsListStore) and
     * writes it to Firebase Realtime Database under "events".
     */
    public static void saveEvent(Context context, EventItem item) {
        if (item == null) {
            return;
        }
        try {
            if (context != null) {
                EventsListStore.loadFromPreferences(context);
            }
            DatabaseReference ref = getEventsRef(context);
            if (item.id == null || item.id.trim().isEmpty()) {
                String pushKey = ref.push().getKey();
                item.id = (pushKey != null && !pushKey.isEmpty()) ? pushKey : ("evt_" + System.currentTimeMillis());
            }
            EventsListStore.EventCardItem cardItem = toCardItem(item, "Event");
            EventsListStore.addEvent(context, cardItem);
            if (context != null) {
                GuestStore.syncAllEventsGuestsToFirebase(context);
                BudgetStore.syncAllEventsBudgetsToFirebase(context);
            }

            ref.child(item.id).setValue(item)
                    .addOnSuccessListener(unused -> Log.d(TAG, "Saved to RTDB & prefs: " + item.id))
                    .addOnFailureListener(e -> Log.w(TAG, "RTDB save warning: " + e.getMessage(), e));
        } catch (Exception e) {
            Log.w(TAG, "RTDB unavailable: " + e.getMessage(), e);
        }
    }

    public static void saveEvent(EventItem item) {
        saveEvent(null, item);
    }

    /**
     * Updates an existing event permanently in SharedPreferences and Realtime Database.
     */
    public static void updateEvent(Context context, EventItem item) {
        if (item == null || item.id == null || item.id.trim().isEmpty()) {
            return;
        }
        if (context != null) {
            EventsListStore.loadFromPreferences(context);
        }
        EventsListStore.EventCardItem cardItem = toCardItem(item, "Updated Event");
        EventsListStore.updateEvent(context, cardItem);

        try {
            getEventsRef(context).child(cardItem.id).setValue(item)
                    .addOnSuccessListener(unused -> Log.d(TAG, "Updated in RTDB & prefs: " + cardItem.id))
                    .addOnFailureListener(e -> Log.w(TAG, "RTDB update warning: " + e.getMessage(), e));
        } catch (Exception e) {
            Log.w(TAG, "RTDB unavailable: " + e.getMessage(), e);
        }
    }

    public static void updateEvent(EventItem item) {
        updateEvent(null, item);
    }

    /**
     * Deletes an event permanently from SharedPreferences and Realtime Database.
     */
    public static void deleteEvent(Context context, String eventId) {
        if (eventId == null || eventId.trim().isEmpty()) {
            return;
        }
        String cleanId = eventId.trim();
        if (context != null) {
            EventsListStore.loadFromPreferences(context);
        }
        EventsListStore.deleteEvent(context, cleanId);

        try {
            getEventsRef(context).child(cleanId).removeValue()
                    .addOnSuccessListener(unused -> Log.d(TAG, "Deleted from RTDB & prefs: " + cleanId))
                    .addOnFailureListener(e -> Log.w(TAG, "RTDB delete warning: " + e.getMessage(), e));
        } catch (Exception e) {
            Log.w(TAG, "RTDB unavailable: " + e.getMessage(), e);
        }
    }

    public static void deleteEvent(String eventId) {
        deleteEvent(null, eventId);
    }

    /**
     * Loads events from Firebase Realtime Database safely and persists them
     * into SharedPreferences via EventsListStore.
     */
    public static void fetchEvents(Context context, EventsCallback callback) {
        if (context != null) {
            EventsListStore.loadFromPreferences(context);
        }
        try {
            getEventsRef(context).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    List<EventItem> result = new ArrayList<>();
                    if (snapshot.exists() && snapshot.hasChildren()) {
                        for (DataSnapshot child : snapshot.getChildren()) {
                            EventItem item = child.getValue(EventItem.class);
                            if (item != null) {
                                if (item.id == null || item.id.trim().isEmpty()) {
                                    item.id = child.getKey();
                                }
                                result.add(item);
                                EventsListStore.addEvent(context, toCardItem(item, "Event"));
                            }
                        }
                    } else {
                        List<EventsListStore.EventCardItem> currentStore = EventsListStore.getAllItems();
                        for (EventsListStore.EventCardItem card : currentStore) {
                            result.add(new EventItem(
                                    card.id, card.title, "Event", "", card.day, card.month,
                                    card.timeAndGuests, "", "", "", card.timeAndGuests, card.status
                            ));
                        }
                    }
                    if (context != null) {
                        GuestStore.syncAllEventsGuestsToFirebase(context);
                        BudgetStore.syncAllEventsBudgetsToFirebase(context);
                    }
                    if (callback != null) {
                        callback.onEventsLoaded(result);
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.w(TAG, "RTDB fetch cancelled: " + error.getMessage());
                    if (callback != null) {
                        callback.onEventsLoaded(new ArrayList<>());
                    }
                }
            });
        } catch (Exception e) {
            Log.w(TAG, "RTDB fetch skipped: " + e.getMessage(), e);
            if (callback != null) {
                callback.onEventsLoaded(new ArrayList<>());
            }
        }
    }

    public static void fetchEvents(EventsCallback callback) {
        fetchEvents(null, callback);
    }
}