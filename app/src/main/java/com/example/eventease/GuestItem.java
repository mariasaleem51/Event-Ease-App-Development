package com.example.eventease;

/**
 * Model representing a guest in the Guest Management screen.
 */
public class GuestItem {

    public String id;
    public String name;
    public String phone;
    public String email;
    public String invitationStatus; // "Sent", "Not Sent"
    public String rsvpStatus;       // "Attending", "Invited", "Not Attending"

    public GuestItem() {
    }

    public GuestItem(String id, String name, String phone, String email, String invitationStatus, String rsvpStatus) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.invitationStatus = invitationStatus;
        this.rsvpStatus = rsvpStatus;
    }

    public String getInitials() {
        if (name == null || name.trim().isEmpty()) {
            return "G";
        }
        String clean = name.trim();
        String[] parts = clean.split("\\s+");
        if (parts.length >= 2 && !parts[0].isEmpty() && !parts[1].isEmpty()) {
            return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
        }
        return clean.substring(0, Math.min(2, clean.length())).toUpperCase();
    }
}