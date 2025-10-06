package com.example.smartshiksha.Models;

public class SchoolClass {
    private int classId;
    private String className;

    public SchoolClass(int classId, String className) {
        this.classId = classId;
        this.className = className;
    }

    public int getClassId() {
        return classId;
    }

    public String getClassName() {
        return className;
    }
}
