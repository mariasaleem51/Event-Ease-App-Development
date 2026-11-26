package com.example.eventease;

/**
 * Data model representing an event across EventEase screens and
 * Firebase Realtime Database.
 */
public class EventItem {

    public String id;
    public String title;
    public String category;
    public String date;
    public String day;
    public String month;
    public String time;
    public String location;
    public String guests;
    public String budget;
    public String timeAndGuests;
    public String status;

    public EventItem() {
    }

    public EventItem(
            String id,
            String title,
            String category,
            String date,
            String day,
            String month,
            String time,
            String location,
            String guests,
            String budget,
            String timeAndGuests,
            String status
    ) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.date = date;
        this.day = day;
        this.month = month;
        this.time = time;
        this.location = location;
        this.guests = guests;
        this.budget = budget;
        this.timeAndGuests = timeAndGuests;
        this.status = status;
    }
}