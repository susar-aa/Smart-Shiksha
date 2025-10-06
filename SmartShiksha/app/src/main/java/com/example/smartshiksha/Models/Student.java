package com.example.smartshiksha.Models;

import java.io.Serializable;

public class Student implements Serializable {
    private int student_id;
    private String full_name;
    private String admission_no;
    private String emergency_contact;
    private int class_id;

    public Student(int student_id, String full_name, String admission_no, String emergency_contact, int class_id) {
        this.student_id = student_id;
        this.full_name = full_name;
        this.admission_no = admission_no;
        this.emergency_contact = emergency_contact;
        this.class_id = class_id;
    }

    // Getters
    public int getStudentId() { return student_id; }
    public String getFullName() { return full_name; }
    public String getAdmissionNo() { return admission_no; }
    public String getEmergencyContact() { return emergency_contact; }
    public int getClassId() { return class_id; }
}
