package com.example.eventease;

/**
 * Data model representing an expense in Budget Tracker.
 */
public class ExpenseItem {

    public String id;
    public String title;
    public String category; // "Venue Expenses", "Food Expenses", "Decoration Expenses", "Other Expenses"
    public int amount;

    public ExpenseItem() {
    }

    public ExpenseItem(String id, String title, String category, int amount) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.amount = amount;
    }
}