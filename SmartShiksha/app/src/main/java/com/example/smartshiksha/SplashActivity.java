package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 2000; // 2 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SharedPreferences sharedPreferences = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
            boolean isLoggedIn = sharedPreferences.getBoolean("isLoggedIn", false);

            Intent intent;
            if (isLoggedIn) {
                String role = sharedPreferences.getString("role", "");
                boolean isSchoolAssigned = sharedPreferences.getBoolean("is_school_assigned", false);

                if ("Principal".equalsIgnoreCase(role) && !isSchoolAssigned) {
                    intent = new Intent(SplashActivity.this, SelectSchoolActivity.class);
                } else {
                    // Navigate to the correct dashboard based on their role.
                    switch (role.toLowerCase()) {
                        case "principal":
                            intent = new Intent(SplashActivity.this, PrincipalDashboardActivity.class);
                            break;
                        case "teacher":
                            intent = new Intent(SplashActivity.this, TeacherDashboardActivity.class);
                            break;
                        case "student":
                            intent = new Intent(SplashActivity.this, StudentDashboardActivity.class);
                            break;
                        case "parent":
                            intent = new Intent(SplashActivity.this, ParentDashboardActivity.class);
                            break;
                        case "administrator":
                            intent = new Intent(SplashActivity.this, AdministratorDashboardActivity.class);
                            break;
                        default:
                            // If role is unknown, default to the Login screen
                            intent = new Intent(SplashActivity.this, LoginActivity.class);
                            break;
                    }
                }
            } else {
                // User is not logged in, navigate to the Login screen
                intent = new Intent(SplashActivity.this, LoginActivity.class);
            }
            startActivity(intent);
            finish();
        }, SPLASH_DELAY);
    }
}
