package com.example.smartshiksha.Models;

import java.io.Serializable;

// Make sure it implements Serializable to pass it in an Intent
public class Teacher implements Serializable {
    private int teacher_id;
    private String full_name;
    private String date_of_birth;
    private String gender;
    private String address;
    private String phone;
    private String email;
    private String subject;
    private int class_id;
    // profile_image_url is omitted for simplicity, can be added later

    // Full constructor
    public Teacher(int teacher_id, String full_name, String date_of_birth, String gender, String address, String phone, String email, String subject, int class_id) {
        this.teacher_id = teacher_id;
        this.full_name = full_name;
        this.date_of_birth = date_of_birth;
        this.gender = gender;
        this.address = address;
        this.phone = phone;
        this.email = email;
        this.subject = subject;
        this.class_id = class_id;
    }

    // Getters
    public int getTeacherId() { return teacher_id; }
    public String getFullName() { return full_name; }
    public String getDateOfBirth() { return date_of_birth; }
    public String getGender() { return gender; }
    public String getAddress() { return address; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getSubject() { return subject; }
    public int getClassId() { return class_id; }
}