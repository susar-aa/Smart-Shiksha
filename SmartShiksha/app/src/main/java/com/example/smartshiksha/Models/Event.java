package com.example.smartshiksha.Models;

public class Event {
    private int eventId;
    private String eventTitle;
    private String eventDescription;
    private String eventDate;
    private String className;

    public Event(int eventId, String eventTitle, String eventDescription, String eventDate, String className) {
        this.eventId = eventId;
        this.eventTitle = eventTitle;
        this.eventDescription = eventDescription;
        this.eventDate = eventDate;
        this.className = className;
    }

    public int getEventId() {
        return eventId;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public String getEventDescription() {
        return eventDescription;
    }

    public String getEventDate() {
        return eventDate;
    }

    public String getClassName() {
        return className;
    }
}
