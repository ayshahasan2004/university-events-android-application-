package com.example.courseproject.models;

import java.io.Serializable;

public class Reservation implements Serializable {
    private int resId;
    private int eventId;
    private String userEmail;
    private String eventTitle; // Added for convenience in listing
    private int quantity;
    private String type;
    private String date;
    private String status;
    private String info;

    public Reservation() {}

    public int getResId() { return resId; }
    public void setResId(int resId) { this.resId = resId; }

    public int getEventId() { return eventId; }
    public void setEventId(int eventId) { this.eventId = eventId; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getEventTitle() { return eventTitle; }
    public void setEventTitle(String eventTitle) { this.eventTitle = eventTitle; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getInfo() { return info; }
    public void setInfo(String info) { this.info = info; }
}
