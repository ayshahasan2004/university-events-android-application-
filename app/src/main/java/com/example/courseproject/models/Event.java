package com.example.courseproject.models;
public class Event {
    private Long id;
    private String title;
    private String description;
    private String category;
    private String date;
    private String time;
    private String location;
    private int seats;
    private String image;

    public Event() {}

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getLocation() { return location; }
    public int getSeats() { return seats; }
    public String getImage() { return image; }
}
