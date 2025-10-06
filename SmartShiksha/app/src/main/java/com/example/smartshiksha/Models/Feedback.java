package com.example.smartshiksha.Models;

public class Feedback {
    private String feedbackText;
    private String teacherName;
    private String createdAt;

    public Feedback(String feedbackText, String teacherName, String createdAt) {
        this.feedbackText = feedbackText;
        this.teacherName = teacherName;
        this.createdAt = createdAt;
    }

    public String getFeedbackText() { return feedbackText; }
    public String getTeacherName() { return "From: " + teacherName; }
    public String getCreatedAt() { return createdAt; }
}