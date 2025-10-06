package com.example.smartshiksha.Models;

public class Homework {
    private int homeworkId;
    private String title;
    private String description;
    private String status;
    private String feedback;
    private String dueDate;
    private String studentName;

    // Updated constructor to include homeworkId, title, description and dueDate
    public Homework(int homeworkId, String title, String description, String dueDate) {
        this.homeworkId = homeworkId;
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
    }

    // New constructor to match the arguments from ParentHomeworkActivity
    public Homework(String title, String studentName, String dueDate) {
        this.title = title;
        this.studentName = studentName;
        this.dueDate = dueDate;
    }

    // New constructor for ParentHomeworkActivity to display description
    public Homework(String title, String studentName, String description, String dueDate) {
        this.title = title;
        this.studentName = studentName;
        this.description = description;
        this.dueDate = dueDate;
    }

    // A more comprehensive constructor if needed
    public Homework(int homeworkId, String title, String description, String status, String feedback, String dueDate, String studentName) {
        this.homeworkId = homeworkId;
        this.title = title;
        this.description = description;
        this.status = status;
        this.feedback = feedback;
        this.dueDate = dueDate;
        this.studentName = studentName;
    }

    public int getHomeworkId() { return homeworkId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public String getFeedback() { return feedback; }
    public String getDueDate() { return dueDate; }
    public String getStudentName() { return studentName; }
}
