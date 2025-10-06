package com.example.smartshiksha.Models;

public class Payment {
    private String studentName;
    private String monthYear;
    private double amount;
    private String paymentDate;
    private String status;

    public Payment(String studentName, String monthYear, double amount, String paymentDate, String status) {
        this.studentName = studentName;
        this.monthYear = monthYear;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.status = status;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getMonthYear() {
        return monthYear;
    }

    public double getAmount() {
        return amount;
    }

    public String getPaymentDate() {
        return paymentDate;
    }

    public String getStatus() {
        return status;
    }
}
