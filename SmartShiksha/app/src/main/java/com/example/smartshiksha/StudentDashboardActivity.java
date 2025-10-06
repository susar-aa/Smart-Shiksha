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
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ViewFlipper;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class StudentDashboardActivity extends AppCompatActivity {

    private TextView textViewStudentName, textViewClassName;
    private Button logoutButton;
    private CardView cardViewMarks, cardViewAttendance, cardViewHomework, cardViewReport, cardViewFeedback;
    private RequestQueue requestQueue;
    private int studentId;
    private int studentClassId;

    private CardView cardViewEvents;
    private ViewFlipper viewFlipperEvents;
    private FloatingActionButton fabChat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        // Initialize views
        textViewStudentName = findViewById(R.id.textViewStudentName);
        textViewClassName = findViewById(R.id.textViewClassName);
        logoutButton = findViewById(R.id.logoutButton);
        cardViewEvents = findViewById(R.id.cardViewEvents);
        viewFlipperEvents = findViewById(R.id.viewFlipperEvents);
        fabChat = findViewById(R.id.fabChat);

        // Initialize CardViews
        cardViewMarks = findViewById(R.id.cardViewMarks);
        cardViewAttendance = findViewById(R.id.cardViewAttendance);
        cardViewHomework = findViewById(R.id.cardViewHomework);
        cardViewReport = findViewById(R.id.cardViewReport);
        cardViewFeedback = findViewById(R.id.cardViewFeedback);

        requestQueue = Volley.newRequestQueue(this);

        loadSessionData();

        // Setup listeners
        cardViewMarks.setOnClickListener(v -> startActivity(new Intent(StudentDashboardActivity.this, ViewMarksActivity.class)));
        cardViewAttendance.setOnClickListener(v -> startActivity(new Intent(StudentDashboardActivity.this, ViewAttendanceActivity.class)));
        cardViewHomework.setOnClickListener(v -> startActivity(new Intent(StudentDashboardActivity.this, StudentHomeworkActivity.class)));
        cardViewReport.setOnClickListener(v -> {
            Intent intent = new Intent(this, ReportActivity.class);
            intent.putExtra("student_id", studentId);
            startActivity(intent);
        });
        cardViewFeedback.setOnClickListener(v -> {
            Intent intent = new Intent(this, ViewFeedbackActivity.class);
            intent.putExtra("student_id", studentId);
            startActivity(intent);
        });
        logoutButton.setOnClickListener(v -> logout());
        fabChat.setOnClickListener(v -> startActivity(new Intent(StudentDashboardActivity.this, ChatbotActivity.class)));
    }

    private void loadSessionData() {
        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        studentId = prefs.getInt("user_id", -1);

        if (studentId == -1) {
            Toast.makeText(this, "Session error. Please log in again.", Toast.LENGTH_LONG).show();
            logout();
            return;
        }

        fetchDashboardDetails();
    }

    private void fetchDashboardDetails() {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_student_dashboard_details.php?student_id=" + studentId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONObject data = response.getJSONObject("data");
                            textViewStudentName.setText("Welcome, " + data.getString("full_name"));
                            textViewClassName.setText("Class: " + data.getString("display_class_name"));

                            studentClassId = data.optInt("class_id", -1);
                            if (studentClassId != -1) {
                                SharedPreferences.Editor editor = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE).edit();
                                editor.putInt("class_id", studentClassId);
                                editor.apply();
                                fetchUpcomingEvents();
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Could not load details.", Toast.LENGTH_SHORT).show());
        request.setShouldCache(false);
        requestQueue.add(request);
    }

    private void fetchUpcomingEvents() {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_upcoming_events.php?class_id=" + studentClassId;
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
                                    eventView.setTag(eventObj);
                                    eventView.setOnClickListener(v -> showEventDetailsDialog((JSONObject) v.getTag()));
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
                error -> Log.e("StudentDashboard", "Error fetching events: ", error));
        request.setShouldCache(false);
        requestQueue.add(request);
    }

    private void showEventDetailsDialog(JSONObject event) {
        if (event == null) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_event_details, null);
        builder.setView(dialogView);

        TextView title = dialogView.findViewById(R.id.textViewDialogEventTitle);
        TextView date = dialogView.findViewById(R.id.textViewDialogEventDate);
        TextView description = dialogView.findViewById(R.id.textViewDialogEventDescription);

        try {
            title.setText(event.getString("event_title"));
            date.setText("Date: " + event.getString("event_date"));
            description.setText(event.getString("event_description"));
        } catch (JSONException e) {
            e.printStackTrace();
        }

        builder.setPositiveButton("Close", null);
        builder.create().show();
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
