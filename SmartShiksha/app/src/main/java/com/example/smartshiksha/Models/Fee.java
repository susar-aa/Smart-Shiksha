package com.example.smartshiksha.Models;

public class Fee {
    private int feeId;
    private String title;
    private String monthYear;
    private double amount;

    public Fee(int feeId, String title, String monthYear, double amount) {
        this.feeId = feeId;
        this.title = title;
        this.monthYear = monthYear;
        this.amount = amount;
    }

    public int getFeeId() {
        return feeId;
    }

    public String getTitle() {
        return title;
    }

    public String getMonthYear() {
        return monthYear;
    }

    public double getAmount() {
        return amount;
    }
}
