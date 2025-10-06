package com.example.smartshiksha;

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
import android.widget.ViewFlipper;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class TeacherDashboardActivity extends AppCompatActivity {

    private TextView textViewTeacherName, textViewAssignedClass, textViewStudentCount, textViewCurrentDate;
    private Button logoutButton;
    private CardView cardViewManageStudents, cardViewManageMarks, cardViewRecordAttendance, cardViewEditProfile, cardViewManageHomework, cardViewManageEvents, cardViewViewReports, cardViewSendFeedback;
    private RequestQueue requestQueue;
    private int teacherId;
    private int teacherClassId;
    private String teacherName;

    private CardView cardViewEvents;
    private ViewFlipper viewFlipperEvents;
    private FloatingActionButton fabChat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_dashboard);

        // Initialize views
        textViewTeacherName = findViewById(R.id.textViewTeacherName);
        textViewAssignedClass = findViewById(R.id.textViewAssignedClass);
        textViewStudentCount = findViewById(R.id.textViewStudentCount);
        textViewCurrentDate = findViewById(R.id.textViewCurrentDate);
        logoutButton = findViewById(R.id.logoutButton);
        cardViewEvents = findViewById(R.id.cardViewEvents);
        viewFlipperEvents = findViewById(R.id.viewFlipperEvents);
        fabChat = findViewById(R.id.fabChat);

        // Initialize CardViews
        cardViewManageStudents = findViewById(R.id.cardViewManageStudents);
        cardViewManageMarks = findViewById(R.id.cardViewManageMarks);
        cardViewRecordAttendance = findViewById(R.id.cardViewRecordAttendance);
        cardViewEditProfile = findViewById(R.id.cardViewEditProfile);
        cardViewManageHomework = findViewById(R.id.cardViewManageHomework);
        cardViewManageEvents = findViewById(R.id.cardViewManageEvents);
        cardViewViewReports = findViewById(R.id.cardViewViewReports);
        cardViewSendFeedback = findViewById(R.id.cardViewSendFeedback);

        requestQueue = Volley.newRequestQueue(this);

        setAllCardsEnabled(false); // Disable cards until data is loaded

        loadSessionData();
        displayCurrentDate();

        // Setup Listeners
        cardViewEditProfile.setOnClickListener(v -> showEditProfileDialog());
        logoutButton.setOnClickListener(v -> showLogoutConfirmationDialog());
        cardViewManageStudents.setOnClickListener(v -> startActivity(new Intent(TeacherDashboardActivity.this, TeacherStudentListActivity.class)));
        cardViewManageMarks.setOnClickListener(v -> startActivity(new Intent(TeacherDashboardActivity.this, SelectMarkingActivity.class)));
        cardViewRecordAttendance.setOnClickListener(v -> startActivity(new Intent(TeacherDashboardActivity.this, TakeAttendanceActivity.class)));
        cardViewManageHomework.setOnClickListener(v -> startActivity(new Intent(TeacherDashboardActivity.this, TeacherHomeworkActivity.class)));
        cardViewManageEvents.setOnClickListener(v -> startActivity(new Intent(TeacherDashboardActivity.this, ManageEventsActivity.class)));
        cardViewSendFeedback.setOnClickListener(v -> startActivity(new Intent(this, SendFeedbackActivity.class)));
        cardViewViewReports.setOnClickListener(v -> startActivity(new Intent(TeacherDashboardActivity.this, TeacherReportSelectionActivity.class)));
        fabChat.setOnClickListener(v -> startActivity(new Intent(TeacherDashboardActivity.this, ChatbotActivity.class)));
    }

    private void setAllCardsEnabled(boolean isEnabled) {
        cardViewManageStudents.setEnabled(isEnabled);
        cardViewManageMarks.setEnabled(isEnabled);
        cardViewRecordAttendance.setEnabled(isEnabled);
        cardViewManageHomework.setEnabled(isEnabled);
        cardViewManageEvents.setEnabled(isEnabled);
        cardViewSendFeedback.setEnabled(isEnabled);
        cardViewViewReports.setEnabled(isEnabled);
        cardViewEditProfile.setEnabled(isEnabled);
    }

    private void loadSessionData() {
        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        teacherId = prefs.getInt("user_id", -1);
        teacherName = prefs.getString("name", "Teacher");

        if (teacherId == -1) {
            Toast.makeText(this, "Session error. Please log in again.", Toast.LENGTH_LONG).show();
            logout();
            return;
        }

        textViewTeacherName.setText("Welcome, " + teacherName);
        fetchTeacherDetailsAndStats();
    }

    private void fetchTeacherDetailsAndStats() {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_teacher_details.php?teacher_id=" + teacherId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONObject teacherData = response.getJSONObject("data");
                            int schoolId = teacherData.optInt("school_id", -1);
                            teacherClassId = teacherData.optInt("class_id", -1);

                            if (schoolId != -1) {
                                SharedPreferences.Editor editor = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE).edit();
                                editor.putInt("school_id", schoolId);
                                editor.putInt("class_id", teacherClassId);
                                editor.apply();

                                setAllCardsEnabled(true);

                                fetchDashboardStats();
                                if (teacherClassId != -1) {
                                    fetchUpcomingEvents();
                                }
                            } else {
                                Toast.makeText(this, "You are not yet assigned to a school.", Toast.LENGTH_LONG).show();
                                textViewAssignedClass.setText("Assigned Class: None");
                                textViewStudentCount.setText("0");
                            }
                        } else {
                            Toast.makeText(this, "Could not verify teacher details.", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Could not load teacher details.", Toast.LENGTH_SHORT).show());
        request.setShouldCache(false);
        requestQueue.add(request);
    }

    private void fetchUpcomingEvents() {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_upcoming_events.php?class_id=" + teacherClassId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONArray eventsArray = response.getJSONArray("data");
                            if (eventsArray.length() > 0) {
                                viewFlipperEvents.removeAllViews();
                                for (int i = 0; i < eventsArray.length(); i++) {
                                    JSONObject eventObj = eventsArray.getJSONObject(i);
                                    LayoutInflater inflater = LayoutInflater.from(this);
                                    View eventView = inflater.inflate(R.layout.item_upcoming_event, viewFlipperEvents, false);
                                    TextView title = eventView.findViewById(R.id.textViewEventTitle);
                                    TextView date = eventView.findViewById(R.id.textViewEventDate);
                                    title.setText(eventObj.getString("event_title"));
                                    date.setText(eventObj.getString("event_date"));
                                    viewFlipperEvents.addView(eventView);
                                }
                                if (viewFlipperEvents.getChildCount() > 1) {
                                    viewFlipperEvents.setFlipInterval(3000);
                                    viewFlipperEvents.setAutoStart(true);
                                }
                                cardViewEvents.setVisibility(View.VISIBLE);
                            } else {
                                cardViewEvents.setVisibility(View.GONE);
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Could not load upcoming events.", Toast.LENGTH_SHORT).show());
        request.setShouldCache(false);
        requestQueue.add(request);
    }

    private void fetchDashboardStats() {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_teacher_dashboard_stats.php?teacher_id=" + teacherId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONObject stats = response.getJSONObject("stats");
                            textViewAssignedClass.setText("Assigned Class: " + stats.getString("class_name"));
                            textViewStudentCount.setText(String.valueOf(stats.getInt("student_count")));
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error fetching dashboard data.", Toast.LENGTH_SHORT).show());
        request.setShouldCache(false);
        requestQueue.add(request);
    }

    private void showEditProfileDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_edit_teacher_profile, null);
        builder.setView(dialogView);
        builder.setTitle("Edit My Profile");

        final EditText etFullName = dialogView.findViewById(R.id.editTextFullName);
        final EditText etEmail = dialogView.findViewById(R.id.editTextEmail);
        final EditText etPhone = dialogView.findViewById(R.id.editTextPhone);
        final EditText etAddress = dialogView.findViewById(R.id.editTextAddress);

        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        etFullName.setText(prefs.getString("name", ""));

        // Pre-fill other details if you fetch them
        // For now, let's assume they are empty or fetched separately

        builder.setPositiveButton("Save", (dialog, which) -> {
            String fullName = etFullName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String address = etAddress.getText().toString().trim();
            updateProfile(fullName, email, phone, address);
        });
        builder.setNegativeButton("Cancel", null);
        builder.create().show();
    }

    private void updateProfile(String fullName, String email, String phone, String address) {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/update_teacher_profile.php";
        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        Toast.makeText(this, jsonResponse.getString("message"), Toast.LENGTH_SHORT).show();
                        if ("success".equals(jsonResponse.getString("status"))) {
                            textViewTeacherName.setText("Welcome, " + fullName);
                            SharedPreferences.Editor editor = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE).edit();
                            editor.putString("name", fullName);
                            editor.apply();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Update failed.", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("teacher_id", String.valueOf(teacherId));
                params.put("full_name", fullName);
                params.put("email", email);
                params.put("phone", phone);
                params.put("address", address);
                return params;
            }
        };
        requestQueue.add(request);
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

    private void displayCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault());
        String currentDate = sdf.format(new Date());
        textViewCurrentDate.setText(currentDate);
    }
}
