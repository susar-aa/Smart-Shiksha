package com.example.smartshiksha.Models;

public class PaymentHistory {
    private int paymentId;
    private String title;
    private double amount;
    private String paymentDate;
    private String status;

    public PaymentHistory(int paymentId, String title, double amount, String paymentDate, String status) {
        this.paymentId = paymentId;
        this.title = title;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.status = status;
    }

    public int getPaymentId() {
        return paymentId;
    }

    public String getTitle() {
        return title;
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
