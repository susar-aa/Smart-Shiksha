package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class CreateAssignmentActivity extends AppCompatActivity {

    private EditText editTextAssignmentTitle, editTextDescription, editTextDueDate;
    private Button buttonCreateAssignment;
    private ProgressBar progressBar;
    private RequestQueue requestQueue;

    private int teacherId;
    private int classId;

    // TODO: Replace with your actual API endpoint
    private static final String CREATE_ASSIGNMENT_URL = "https://lionsgoldencircle.com/SmartShiksha/Api/create_assignment.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_assignment);

        // Initialize views
        editTextAssignmentTitle = findViewById(R.id.editTextAssignmentTitle);
        editTextDescription = findViewById(R.id.editTextDescription);
        editTextDueDate = findViewById(R.id.editTextDueDate);
        buttonCreateAssignment = findViewById(R.id.buttonCreateAssignment);
        progressBar = findViewById(R.id.progressBar);

        requestQueue = Volley.newRequestQueue(this);

        // Load teacher and class info from shared preferences
        loadSessionData();

        // Set up the due date picker
        editTextDueDate.setOnClickListener(v -> showDatePickerDialog());

        // Set up the create assignment button
        buttonCreateAssignment.setOnClickListener(v -> createAssignment());
    }

    private void loadSessionData() {
        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        teacherId = prefs.getInt("teacher_id", -1);
        classId = prefs.getInt("class_id", -1); // Assuming a teacher is assigned to one class
    }

    private void showDatePickerDialog() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String formattedDate = String.format("%d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay);
                    editTextDueDate.setText(formattedDate);
                }, year, month, day);
        datePickerDialog.show();
    }

    private void createAssignment() {
        final String title = editTextAssignmentTitle.getText().toString().trim();
        final String description = editTextDescription.getText().toString().trim();
        final String dueDate = editTextDueDate.getText().toString().trim();

        // Validate input
        if (title.isEmpty() || dueDate.isEmpty()) {
            Toast.makeText(this, "Please fill in all required fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, CREATE_ASSIGNMENT_URL,
                response -> {
                    setLoading(false);
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        String status = jsonResponse.getString("status");
                        String message = jsonResponse.getString("message");

                        Toast.makeText(CreateAssignmentActivity.this, message, Toast.LENGTH_LONG).show();

                        if ("success".equals(status)) {
                            // Optionally, navigate back to the dashboard or clear fields
                            finish();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(CreateAssignmentActivity.this, "Error parsing response.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    setLoading(false);
                    Toast.makeText(CreateAssignmentActivity.this, "Failed to create assignment. Check connection.", Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("teacher_id", String.valueOf(teacherId));
                params.put("class_id", String.valueOf(classId));
                params.put("title", title);
                params.put("description", description);
                params.put("due_date", dueDate);
                return params;
            }
        };

        requestQueue.add(stringRequest);
    }

    private void setLoading(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            buttonCreateAssignment.setVisibility(View.GONE);
        } else {
            progressBar.setVisibility(View.GONE);
            buttonCreateAssignment.setVisibility(View.VISIBLE);
        }
    }
}