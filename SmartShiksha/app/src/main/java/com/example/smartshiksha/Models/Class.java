package com.example.smartshiksha.Models; // Correct package declaration

public class Class {
    private int classId;
    private String className;
    private String section;

    public Class(int classId, String className, String section) {
        this.classId = classId;
        this.className = className;
        this.section = section;
    }

    // Getter methods to access the private variables
    public int getClassId() {
        return classId;
    }

    public String getClassName() {
        return className;
    }

    public String getSection() {
        return section;
    }
}
