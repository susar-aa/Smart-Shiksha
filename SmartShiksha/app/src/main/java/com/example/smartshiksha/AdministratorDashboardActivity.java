package com.example.smartshiksha;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

public class AdministratorDashboardActivity extends AppCompatActivity {

    private TextView textViewAdminName;
    // --- UPDATED: Changed Buttons to CardViews ---
    private CardView cardViewManageFees, cardViewViewFees, cardViewViewPayments;
    private Button logoutButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_administrator_dashboard);

        // Initialize views with new IDs from the updated layout
        textViewAdminName = findViewById(R.id.textViewAdminName);
        cardViewManageFees = findViewById(R.id.cardViewManageFees);
        cardViewViewFees = findViewById(R.id.cardViewViewFees);
        cardViewViewPayments = findViewById(R.id.cardViewViewPayments);
        logoutButton = findViewById(R.id.logoutButton);

        loadAdminInfo();

        // --- UPDATED: Setup listeners on CardViews ---
        cardViewManageFees.setOnClickListener(v -> {
            startActivity(new Intent(AdministratorDashboardActivity.this, ManageFeesActivity.class));
        });

        cardViewViewFees.setOnClickListener(v -> {
            startActivity(new Intent(AdministratorDashboardActivity.this, ViewFeesActivity.class));
        });

        cardViewViewPayments.setOnClickListener(v -> {
            startActivity(new Intent(AdministratorDashboardActivity.this, ViewPaymentsActivity.class));
        });

        logoutButton.setOnClickListener(v -> showLogoutConfirmationDialog());
    }

    private void loadAdminInfo() {
        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        String adminName = prefs.getString("name", "Admin");
        textViewAdminName.setText("Welcome, " + adminName);
    }

    private void showLogoutConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Yes", (dialog, which) -> logout())
                .setNegativeButton("No", null)
                .show();
    }

    private void logout() {
        SharedPreferences.Editor editor = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE).edit();
        editor.clear();
        editor.apply();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
