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
import android.widget.ViewFlipper;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class ParentDashboardActivity extends AppCompatActivity {

    private TextView textViewParentName, textViewChildInfo, textViewTeacherDetails;
    // --- UPDATED: Swapped CardViews and Buttons ---
    private CardView cardViewChildMarks, cardViewChildAttendance, cardViewChildHomeworks, cardViewManageChild, cardViewContactTeacher, cardViewPaymentHistory, cardViewPayFees, cardViewFeedback;
    private Button logoutButton, buttonViewChildReport; // Renamed from buttonPayFees

    private RequestQueue requestQueue;
    private int parentId;
    private int childId;
    private int childClassId;
    private String teacherName, teacherSubject, teacherPhone, teacherEmail, teacherAddress;

    private CardView cardViewEvents;
    private ViewFlipper viewFlipperEvents;
    private FloatingActionButton fabChat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parent_dashboard);

        // Initialize views
        textViewParentName = findViewById(R.id.textViewParentName);
        textViewChildInfo = findViewById(R.id.textViewChildInfo);
        textViewTeacherDetails = findViewById(R.id.textViewTeacherDetails);
        fabChat = findViewById(R.id.fabChat);

        // --- UPDATED: Find CardViews and Buttons with new IDs ---
        cardViewChildMarks = findViewById(R.id.cardViewChildMarks);
        cardViewChildAttendance = findViewById(R.id.cardViewChildAttendance);
        cardViewChildHomeworks = findViewById(R.id.cardViewChildHomeworks);
        cardViewManageChild = findViewById(R.id.cardViewManageChild);
        cardViewContactTeacher = findViewById(R.id.cardViewContactTeacher);
        cardViewPaymentHistory = findViewById(R.id.cardViewPaymentHistory);
        cardViewPayFees = findViewById(R.id.cardViewPayFees); // New ID for Payments card
        cardViewFeedback = findViewById(R.id.cardViewFeedback);

        // --- Buttons that remain buttons ---
        buttonViewChildReport = findViewById(R.id.buttonViewChildReport); // New ID for Report button
        logoutButton = findViewById(R.id.logoutButton);

        // Initialize Event Card Views
        cardViewEvents = findViewById(R.id.cardViewEvents);
        viewFlipperEvents = findViewById(R.id.viewFlipperEvents);

        requestQueue = Volley.newRequestQueue(this);

        loadSessionData();

        // --- UPDATED: Setup listeners with swapped logic ---
        cardViewChildHomeworks.setOnClickListener(v -> navigateIfChildAssigned(ParentHomeworkActivity.class, false));
        cardViewChildMarks.setOnClickListener(v -> navigateIfChildAssigned(ViewChildMarksActivity.class, false));
        cardViewChildAttendance.setOnClickListener(v -> navigateIfChildAssigned(ParentAttendanceActivity.class, false));
        cardViewPaymentHistory.setOnClickListener(v -> navigateIfChildAssigned(PaymentHistoryActivity.class, true));
        cardViewManageChild.setOnClickListener(v -> showAssignChildDialog());
        cardViewContactTeacher.setOnClickListener(v -> showTeacherDetailsDialog());
        cardViewFeedback.setOnClickListener(v -> navigateIfChildAssigned(ViewFeedbackActivity.class, true));
        cardViewPayFees.setOnClickListener(v -> navigateIfChildAssigned(ParentPaymentActivity.class, false)); // Logic for payments now on a card

        // --- Listeners for the remaining buttons ---
        buttonViewChildReport.setOnClickListener(v -> navigateIfChildAssigned(ReportActivity.class, true)); // Logic for reports now on a button
        logoutButton.setOnClickListener(v -> logout());
        fabChat.setOnClickListener(v -> startActivity(new Intent(ParentDashboardActivity.this, ChatbotActivity.class)));
    }

    private void loadSessionData() {
        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        parentId = prefs.getInt("user_id", -1);
        String parentName = prefs.getString("name", "Parent");
        childId = prefs.getInt("child_id", -1);

        if (parentId == -1) {
            Toast.makeText(this, "Session error. Please log in again.", Toast.LENGTH_LONG).show();
            logout();
            return;
        }

        textViewParentName.setText("Welcome, " + parentName);

        if (childId != -1) {
            fetchChildDetails(childId);
        } else {
            textViewChildInfo.setText("Child: Not assigned");
            textViewTeacherDetails.setText("Teacher: Assign a child to view details");
        }
    }

    private void fetchChildDetails(int id) {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_student_details.php?student_id=" + id;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONObject student = response.getJSONObject("data");
                            String childName = student.getString("full_name");
                            textViewChildInfo.setText("Child: " + childName);
                            SharedPreferences.Editor editor = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE).edit();
                            editor.putString("child_name", childName);
                            editor.apply();

                            childClassId = student.optInt("class_id", -1);
                            if (childClassId != -1) {
                                fetchTeacherDetails(childClassId);
                                fetchUpcomingEvents();
                            }
                        } else {
                            Toast.makeText(this, "Could not find child details.", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing child details.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Could not load child details.", Toast.LENGTH_SHORT).show());
        requestQueue.add(request);
    }

    private void fetchUpcomingEvents() {
        if (childClassId == -1) return;
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_upcoming_events.php?class_id=" + childClassId;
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

                                    TextView textViewEventTitle = eventView.findViewById(R.id.textViewEventTitle);
                                    TextView textViewEventDate = eventView.findViewById(R.id.textViewEventDate);
                                    textViewEventTitle.setText(eventObj.getString("event_title"));
                                    textViewEventDate.setText(eventObj.getString("event_date"));

                                    eventView.setTag(eventObj);
                                    eventView.setOnClickListener(v -> {
                                        JSONObject clickedEvent = (JSONObject) v.getTag();
                                        showEventDetailsDialog(clickedEvent);
                                    });

                                    viewFlipperEvents.addView(eventView);
                                }

                                if (viewFlipperEvents.getChildCount() > 1) {
                                    viewFlipperEvents.setFlipInterval(3500);
                                    viewFlipperEvents.setAutoStart(true);
                                    viewFlipperEvents.startFlipping();
                                }
                                cardViewEvents.setVisibility(View.VISIBLE);
                            } else {
                                cardViewEvents.setVisibility(View.GONE);
                                Log.d("ParentDashboard", "No upcoming events for class ID: " + childClassId);
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    Toast.makeText(this, "Could not load upcoming events.", Toast.LENGTH_SHORT).show();
                    Log.e("ParentDashboard", "Error fetching events: ", error);
                });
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

        builder.setPositiveButton("Close", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    private void navigateIfChildAssigned(Class<?> activityClass, boolean passStudentId) {
        if (childId != -1) {
            Intent intent = new Intent(ParentDashboardActivity.this, activityClass);
            if (passStudentId) {
                intent.putExtra("student_id", childId);
            }
            startActivity(intent);
        } else {
            Toast.makeText(this, "Please assign a child first.", Toast.LENGTH_SHORT).show();
        }
    }

    private void fetchTeacherDetails(int classId) {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_childs_teacher.php?class_id=" + classId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONObject teacher = response.getJSONObject("data");
                            teacherName = teacher.getString("full_name");
                            teacherSubject = teacher.getString("subject");
                            teacherPhone = teacher.getString("phone");
                            teacherEmail = teacher.getString("email");
                            teacherAddress = teacher.getString("address");
                            textViewTeacherDetails.setText("Teacher: " + teacherName + " (" + teacherSubject + ")");
                            cardViewContactTeacher.setVisibility(View.VISIBLE);
                        } else {
                            textViewTeacherDetails.setText("Teacher: Not assigned");
                            cardViewContactTeacher.setVisibility(View.GONE);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        textViewTeacherDetails.setText("Teacher: Error loading details");
                        cardViewContactTeacher.setVisibility(View.GONE);
                    }
                },
                error -> {
                    textViewTeacherDetails.setText("Teacher: Error loading details");
                    cardViewContactTeacher.setVisibility(View.GONE);
                });
        requestQueue.add(request);
    }

    private void showTeacherDetailsDialog() {
        if (teacherName == null) {
            Toast.makeText(this, "Teacher details are not available.", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_teacher_details, null);
        builder.setView(dialogView);

        TextView tvName = dialogView.findViewById(R.id.textViewTeacherName);
        TextView tvSubject = dialogView.findViewById(R.id.textViewTeacherSubject);
        TextView tvPhone = dialogView.findViewById(R.id.textViewTeacherPhone);
        TextView tvEmail = dialogView.findViewById(R.id.textViewTeacherEmail);
        TextView tvAddress = dialogView.findViewById(R.id.textViewTeacherAddress);

        tvName.setText("Name: " + (teacherName != null ? teacherName : "N/A"));
        tvSubject.setText("Subject: " + (teacherSubject != null ? teacherSubject : "N/A"));
        tvPhone.setText("Phone: " + (teacherPhone != null ? teacherPhone : "N/A"));
        tvEmail.setText("Email: " + (teacherEmail != null ? teacherEmail : "N/A"));
        tvAddress.setText("Address: " + (teacherAddress != null ? teacherAddress : "N/A"));

        builder.setTitle("Teacher Details");
        builder.setPositiveButton("Close", null);
        builder.create().show();
    }

    private void showAssignChildDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_assign_child, null);
        builder.setView(dialogView);
        builder.setTitle("Assign Child to Your Account");

        final EditText etAdmissionNo = dialogView.findViewById(R.id.editTextAdmissionNo);

        builder.setPositiveButton("Assign", (dialog, which) -> {
            String admissionNo = etAdmissionNo.getText().toString().trim();
            if (!admissionNo.isEmpty()) {
                assignChild(admissionNo);
            } else {
                Toast.makeText(this, "Please enter an admission number.", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.create().show();
    }

    private void assignChild(String admissionNo) {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/assign_child_to_parent.php";
        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        Toast.makeText(this, jsonResponse.getString("message"), Toast.LENGTH_SHORT).show();
                        if ("success".equals(jsonResponse.getString("status"))) {
                            int newChildId = jsonResponse.getInt("child_id");
                            SharedPreferences.Editor editor = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE).edit();
                            editor.putInt("child_id", newChildId);
                            editor.apply();

                            loadSessionData();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error processing server response.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Could not assign child.", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("parent_id", String.valueOf(parentId));
                params.put("admission_no", admissionNo);
                return params;
            }
        };
        requestQueue.add(request);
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
