package com.example.smartshiksha;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class PrincipalDashboardActivity extends AppCompatActivity {

    private static final String TAG = "PrincipalDashboard"; // TAG for logging
    private TextView textViewSchoolName, textViewPrincipalName;
    private TextView textViewStudentCount, textViewTeacherCount, textViewClassCount;
    private Button logoutButton, buttonManageSchool;
    private CardView cardViewManageStudents, cardViewManageTeachers, cardViewManageClasses, cardViewViewFees;
    private RequestQueue requestQueue;
    private int schoolId;
    private FloatingActionButton fabChat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_principal_dashboard);

        // Initialize Views
        textViewSchoolName = findViewById(R.id.textViewSchoolName);
        textViewPrincipalName = findViewById(R.id.textViewPrincipalName);
        textViewStudentCount = findViewById(R.id.textViewStudentCount);
        textViewTeacherCount = findViewById(R.id.textViewTeacherCount);
        textViewClassCount = findViewById(R.id.textViewClassCount);
        logoutButton = findViewById(R.id.logoutButton);
        buttonManageSchool = findViewById(R.id.buttonManageSchool);
        fabChat = findViewById(R.id.fabChat);

        // Initialize CardViews
        cardViewManageStudents = findViewById(R.id.cardViewManageStudents);
        cardViewManageTeachers = findViewById(R.id.cardViewManageTeachers);
        cardViewManageClasses = findViewById(R.id.cardViewManageClasses);
        cardViewViewFees = findViewById(R.id.cardViewViewFees);

        requestQueue = Volley.newRequestQueue(this);

        checkSession();

        logoutButton.setOnClickListener(v -> {
            SharedPreferences sharedPreferences = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.clear();
            editor.apply();
            redirectToLogin();
        });

        // Set listeners for the management cards and buttons
        cardViewManageStudents.setOnClickListener(v -> startActivity(new Intent(this, StudentListActivity.class)));
        cardViewManageTeachers.setOnClickListener(v -> startActivity(new Intent(this, TeacherListActivity.class)));
        cardViewManageClasses.setOnClickListener(v -> startActivity(new Intent(this, ClassListActivity.class)));
        cardViewViewFees.setOnClickListener(v -> startActivity(new Intent(this, ViewFeesActivity.class)));
        buttonManageSchool.setOnClickListener(v -> showEditSchoolDialog());
        fabChat.setOnClickListener(v -> startActivity(new Intent(PrincipalDashboardActivity.this, ChatbotActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (schoolId != -1) {
            fetchDashboardStats(schoolId);
        }
    }

    private void checkSession() {
        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);
        if (!isLoggedIn) {
            redirectToLogin();
            return;
        }

        String principalName = prefs.getString("name", "Principal");
        schoolId = prefs.getInt("school_id", -1);

        textViewPrincipalName.setText("Welcome, " + principalName);

        if (schoolId != -1) {
            fetchSchoolDetails(schoolId);
            fetchDashboardStats(schoolId); // Also fetch stats on initial load
        } else {
            Toast.makeText(this, "School not assigned. Please contact support.", Toast.LENGTH_LONG).show();
        }
    }

    private void fetchDashboardStats(int schoolId) {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_dashboard_stats.php?school_id=" + schoolId;
        Log.d(TAG, "Fetching stats from: " + url);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    Log.d(TAG, "Stats API Response: " + response.toString());
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONObject stats = response.getJSONObject("stats");
                            textViewStudentCount.setText(String.valueOf(stats.getInt("student_count")));
                            textViewTeacherCount.setText(String.valueOf(stats.getInt("teacher_count")));
                            textViewClassCount.setText(String.valueOf(stats.getInt("class_count")));
                        } else {
                            String message = response.optString("message", "Could not load stats.");
                            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "JSON parsing error in stats: ", e);
                        Toast.makeText(this, "Error parsing dashboard data.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e(TAG, "Volley error fetching stats: ", error);
                    Toast.makeText(this, "Error fetching stats.", Toast.LENGTH_SHORT).show();
                });
        request.setShouldCache(false);
        requestQueue.add(request);
    }

    private void fetchSchoolDetails(int schoolId) {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_school_details.php?school_id=" + schoolId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONObject school = response.getJSONObject("data");
                            textViewSchoolName.setText(school.getString("school_name"));
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error fetching school details.", Toast.LENGTH_SHORT).show());
        request.setShouldCache(false);
        requestQueue.add(request);
    }

    private void showEditSchoolDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_edit_school, null);
        builder.setView(dialogView);
        builder.setTitle("Edit School Details");

        final EditText editTextSchoolName = dialogView.findViewById(R.id.editTextSchoolName);
        final EditText editTextSchoolAddress = dialogView.findViewById(R.id.editTextSchoolAddress);
        final EditText editTextSchoolPhone = dialogView.findViewById(R.id.editTextSchoolPhone);
        final EditText editTextSchoolEmail = dialogView.findViewById(R.id.editTextSchoolEmail);

        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_school_details.php?school_id=" + schoolId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONObject school = response.getJSONObject("data");
                            editTextSchoolName.setText(school.getString("school_name"));
                            editTextSchoolAddress.setText(school.getString("address"));
                            editTextSchoolPhone.setText(school.getString("contact_number"));
                            editTextSchoolEmail.setText(school.getString("email"));
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }, null);
        request.setShouldCache(false);
        requestQueue.add(request);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String name = editTextSchoolName.getText().toString().trim();
            String address = editTextSchoolAddress.getText().toString().trim();
            String phone = editTextSchoolPhone.getText().toString().trim();
            String email = editTextSchoolEmail.getText().toString().trim();
            updateSchoolDetails(name, address, phone, email);
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        builder.create().show();
    }

    private void updateSchoolDetails(String name, String address, String phone, String email) {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/update_school_details.php";
        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        Toast.makeText(this, jsonResponse.getString("message"), Toast.LENGTH_SHORT).show();
                        if ("success".equals(jsonResponse.getString("status"))) {
                            textViewSchoolName.setText(name);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Update failed.", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("school_id", String.valueOf(schoolId));
                params.put("school_name", name);
                params.put("address", address);
                params.put("contact_number", phone);
                params.put("email", email);
                return params;
            }
        };
        requestQueue.add(stringRequest);
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
