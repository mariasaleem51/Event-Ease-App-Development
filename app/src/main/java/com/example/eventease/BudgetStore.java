package com.example.eventease;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages event-specific allocated budgets, category expenses breakdown,
 * local SharedPreferences persistence, and Firebase Realtime Database synchronization.
 */
public class BudgetStore {

    private static final String TAG = "BudgetStore";
    private static final String PREF_NAME = "EventEaseBudgetPrefs_v4";

    public static final int DEFAULT_TOTAL_BUDGET = 50000;

    private BudgetStore() {
    }

    private static String getPrefKey(String eventTitle) {
        String clean = (eventTitle != null ? eventTitle.trim().toLowerCase() : "default");
        return "expenses_" + clean.replaceAll("[^a-z0-9]", "_");
    }

    private static String getBudgetPrefKey(String eventTitle) {
        String clean = (eventTitle != null ? eventTitle.trim().toLowerCase() : "default");
        return "total_budget_" + clean.replaceAll("[^a-z0-9]", "_");
    }

    /**
     * Returns default realistic budget amount based on event title/category keywords.
     */
    public static int getDefaultBudgetForTitle(String eventTitle) {
        String titleLower = eventTitle != null ? eventTitle.toLowerCase() : "";
        if (titleLower.contains("wedding") || titleLower.contains("shaadi") || titleLower.contains("nikah")) {
            return 500000;
        } else if (titleLower.contains("engagement")) {
            return 150000;
        } else if (titleLower.contains("graduation")) {
            return 30000;
        } else if (titleLower.contains("anniversary")) {
            return 100000;
        } else if (titleLower.contains("corporate")) {
            return 80000;
        } else if (titleLower.contains("annual")) {
            return 120000;
        }
        return DEFAULT_TOTAL_BUDGET;
    }

    /**
     * Retrieves stored event budget or computes category default.
     */
    public static synchronized int getEventBudget(Context context, String eventTitle, int fallback) {
        if (context != null) {
            try {
                SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
                int saved = prefs.getInt(getBudgetPrefKey(eventTitle), -1);
                if (saved > 0) {
                    return saved;
                }
            } catch (Exception ignored) {
            }
        }
        if (fallback > 0) {
            return fallback;
        }
        return getDefaultBudgetForTitle(eventTitle);
    }

    /**
     * Ensures budget and expenses for all events in EventsListStore are generated, saved,
     * and synced to Firebase Realtime Database under "budget_tracker/expenses_<event_title>".
     */
    public static synchronized void syncAllEventsBudgetsToFirebase(Context context) {
        if (context == null) {
            return;
        }
        try {
            List<EventsListStore.EventCardItem> items = EventsListStore.getAllItems();
            for (EventsListStore.EventCardItem item : items) {
                if (item != null && item.title != null && !item.title.trim().isEmpty()) {
                    int budget = getEventBudget(context, item.title, -1);
                    getEventExpenses(context, item.title, budget);
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "Error syncing all budgets to Firebase", e);
        }
    }

    /**
     * Stores event budget permanently to SharedPreferences.
     */
    public static synchronized void saveEventBudget(Context context, String eventTitle, int totalBudget) {
        if (context == null || totalBudget <= 0) {
            return;
        }
        try {
            SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            prefs.edit().putInt(getBudgetPrefKey(eventTitle), totalBudget).apply();
        } catch (Exception ignored) {
        }
    }

    /**
     * Parses numeric budget amount from strings like "Rs. 50,000", "Rs. 500,000", "25000".
     */
    public static int parseBudgetAmount(String budgetStr, int fallback) {
        if (budgetStr == null || budgetStr.trim().isEmpty()) {
            return fallback;
        }
        try {
            String digits = budgetStr.replaceAll("[^0-9]", "").trim();
            if (!digits.isEmpty()) {
                return Integer.parseInt(digits);
            }
        } catch (Exception ignored) {
        }
        return fallback;
    }

    public static synchronized List<ExpenseItem> getEventExpenses(Context context, String eventTitle, int totalBudget) {
        int finalBudget = totalBudget;
        if (finalBudget > 0) {
            saveEventBudget(context, eventTitle, finalBudget);
        } else {
            finalBudget = getEventBudget(context, eventTitle, -1);
        }

        List<ExpenseItem> list = loadFromPreferences(context, eventTitle);
        if (list.isEmpty()) {
            list = seedEventExpenses(eventTitle, finalBudget);
            saveToPreferences(context, eventTitle, list);
            syncToFirebase(context, eventTitle, finalBudget, list);
        }
        return list;
    }

    public static synchronized void saveEventExpenses(Context context, String eventTitle, int totalBudget, List<ExpenseItem> list) {
        saveEventBudget(context, eventTitle, totalBudget);
        saveToPreferences(context, eventTitle, list);
        syncToFirebase(context, eventTitle, totalBudget, list);
    }

    public static synchronized int calculateTotalSpent(List<ExpenseItem> list) {
        int spent = 0;
        if (list != null) {
            for (ExpenseItem e : list) {
                spent += e.amount;
            }
        }
        return spent;
    }

    private static List<ExpenseItem> loadFromPreferences(Context context, String eventTitle) {
        List<ExpenseItem> list = new ArrayList<>();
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
                    list.add(new ExpenseItem(
                            obj.optString("id"),
                            obj.optString("title"),
                            obj.optString("category"),
                            obj.optInt("amount")
                    ));
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "Error loading expenses from prefs", e);
        }
        return list;
    }

    private static void saveToPreferences(Context context, String eventTitle, List<ExpenseItem> list) {
        if (context == null || list == null) {
            return;
        }
        try {
            JSONArray arr = new JSONArray();
            for (ExpenseItem e : list) {
                JSONObject obj = new JSONObject();
                obj.put("id", e.id);
                obj.put("title", e.title);
                obj.put("category", e.category);
                obj.put("amount", e.amount);
                arr.put(obj);
            }
            SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            prefs.edit().putString(getPrefKey(eventTitle), arr.toString()).apply();
        } catch (Exception e) {
            Log.w(TAG, "Error saving expenses to prefs", e);
        }
    }

    private static void syncToFirebase(Context context, String eventTitle, int totalBudget, List<ExpenseItem> list) {
        try {
            FirebaseEventsHelper.ensureInitialized(context);
            String key = getPrefKey(eventTitle);
            com.google.firebase.database.DatabaseReference ref =
                    com.google.firebase.database.FirebaseDatabase.getInstance(FirebaseEventsHelper.DATABASE_URL)
                            .getReference("budget_tracker")
                            .child(key);
            ref.child("event_title").setValue(eventTitle);
            ref.child("total_budget").setValue(totalBudget);
            ref.child("spent_amount").setValue(calculateTotalSpent(list));
            ref.child("expenses").setValue(list);
        } catch (Exception e) {
            Log.w(TAG, "Error syncing budget to RTDB", e);
        }
    }

    /**
     * Seeds distinct, event-specific expenses customized for each event title & budget!
     */
    public static List<ExpenseItem> seedEventExpenses(String eventTitle, int totalBudget) {
        List<ExpenseItem> list = new ArrayList<>();
        String titleLower = eventTitle != null ? eventTitle.toLowerCase() : "";
        int budget = totalBudget > 0 ? totalBudget : getDefaultBudgetForTitle(eventTitle);

        if (titleLower.contains("wedding") || titleLower.contains("shaadi") || titleLower.contains("nikah")) {
            int venue = (int) (budget * 0.40);
            int food = (int) (budget * 0.35);
            int decor = (int) (budget * 0.15);
            int other = budget - (venue + food + decor);
            list.add(new ExpenseItem("w_1", "Venue & Hall Booking", "Venue Expenses", venue));
            list.add(new ExpenseItem("w_2", "Catering & Royal Banquet", "Food Expenses", food));
            list.add(new ExpenseItem("w_3", "Stage & Floral Decoration", "Decoration Expenses", decor));
            list.add(new ExpenseItem("w_4", "Photography & Sound", "Other Expenses", other));
        } else if (titleLower.contains("engagement")) {
            int venue = (int) (budget * 0.35);
            int food = (int) (budget * 0.40);
            int decor = (int) (budget * 0.15);
            int other = budget - (venue + food + decor);
            list.add(new ExpenseItem("eng_1", "Lounge & Ring Ceremony Site", "Venue Expenses", venue));
            list.add(new ExpenseItem("eng_2", "Dinner & Refreshments", "Food Expenses", food));
            list.add(new ExpenseItem("eng_3", "Ring Stage & Lighting", "Decoration Expenses", decor));
            list.add(new ExpenseItem("eng_4", "Invitations & Favors", "Other Expenses", other));
        } else if (titleLower.contains("graduation")) {
            int venue = (int) (budget * 0.30);
            int food = (int) (budget * 0.45);
            int decor = (int) (budget * 0.15);
            int other = budget - (venue + food + decor);
            list.add(new ExpenseItem("grad_1", "Garden Cafe Reservation", "Venue Expenses", venue));
            list.add(new ExpenseItem("grad_2", "Buffet Dinner & Cake", "Food Expenses", food));
            list.add(new ExpenseItem("grad_3", "Balloons & Graduation Backdrop", "Decoration Expenses", decor));
            list.add(new ExpenseItem("grad_4", "Music & Gowns", "Other Expenses", other));
        } else if (titleLower.contains("anniversary")) {
            int venue = (int) (budget * 0.35);
            int food = (int) (budget * 0.40);
            int decor = (int) (budget * 0.15);
            int other = budget - (venue + food + decor);
            list.add(new ExpenseItem("ann_1", "Banquet Hall Reservation", "Venue Expenses", venue));
            list.add(new ExpenseItem("ann_2", "Multi-course Dinner & Cake", "Food Expenses", food));
            list.add(new ExpenseItem("ann_3", "Floral Backdrop & Soft Lighting", "Decoration Expenses", decor));
            list.add(new ExpenseItem("ann_4", "Live Music & Photography", "Other Expenses", other));
        } else if (titleLower.contains("corporate")) {
            int venue = (int) (budget * 0.45);
            int food = (int) (budget * 0.35);
            int decor = (int) (budget * 0.12);
            int other = budget - (venue + food + decor);
            list.add(new ExpenseItem("corp_1", "Conference Hall & Setup", "Venue Expenses", venue));
            list.add(new ExpenseItem("corp_2", "High Tea & Buffet Catering", "Food Expenses", food));
            list.add(new ExpenseItem("corp_3", "Branding & AV Technology", "Decoration Expenses", decor));
            list.add(new ExpenseItem("corp_4", "Badges & Merchandise", "Other Expenses", other));
        } else {
            // Default / Birthday Party / Custom Event
            int venue = (int) (budget * 0.30);
            int food = (int) (budget * 0.40);
            int decor = (int) (budget * 0.20);
            int other = budget - (venue + food + decor);
            list.add(new ExpenseItem("bday_1", "Party Lawn & Venue", "Venue Expenses", venue));
            list.add(new ExpenseItem("bday_2", "Snacks, Dinner & Cake", "Food Expenses", food));
            list.add(new ExpenseItem("bday_3", "Balloon & Theme Decor", "Decoration Expenses", decor));
            list.add(new ExpenseItem("bday_4", "Music & Return Gifts", "Other Expenses", other));
        }

        return list;
    }
}