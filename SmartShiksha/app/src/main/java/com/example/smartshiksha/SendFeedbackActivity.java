package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.content.SharedPreferences;
import android.os.Bundle;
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
import com.google.android.material.textfield.TextInputLayout;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class SendFeedbackActivity extends AppCompatActivity {

    private EditText editTextSearch, editTextFeedback;
    private Button buttonSendFeedback;
    private TextView textViewSearchResult;
    private TextInputLayout searchInputLayout;
    private RequestQueue requestQueue;
    private int teacherId;
    private int schoolId;
    private int selectedStudentId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_send_feedback);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }

        editTextSearch = findViewById(R.id.editTextSearch);
        editTextFeedback = findViewById(R.id.editTextFeedback);
        buttonSendFeedback = findViewById(R.id.buttonSendFeedback);
        textViewSearchResult = findViewById(R.id.textViewSearchResult);
        // Assuming your TextInputLayout has an ID, if not, you'd wrap the EditText in the XML
        // For this example, we'll find the parent TextInputLayout of the EditText
        searchInputLayout = (TextInputLayout) editTextSearch.getParent().getParent();


        requestQueue = Volley.newRequestQueue(this);

        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        teacherId = prefs.getInt("user_id", -1);
        schoolId = prefs.getInt("school_id", -1);

        if (teacherId == -1 || schoolId == -1) {
            Toast.makeText(this, "Session error. Please log in again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Set the click listener on the search icon
        searchInputLayout.setEndIconOnClickListener(v -> searchStudent());
        buttonSendFeedback.setOnClickListener(v -> sendFeedback());
    }

    private void searchStudent() {
        String query = editTextSearch.getText().toString().trim();
        if (query.isEmpty()) {
            Toast.makeText(this, "Please enter a name or admission number.", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/search_students.php?school_id=" + schoolId + "&query=" + query;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONArray students = response.getJSONArray("data");
                            if (students.length() == 1) {
                                JSONObject student = students.getJSONObject(0);
                                selectedStudentId = student.getInt("student_id");
                                String studentName = student.getString("full_name");
                                textViewSearchResult.setText("Selected Student: " + studentName);
                                textViewSearchResult.setVisibility(View.VISIBLE);
                            } else if (students.length() > 1) {
                                textViewSearchResult.setText("Multiple students found. Please be more specific.");
                                textViewSearchResult.setVisibility(View.VISIBLE);
                                selectedStudentId = -1;
                            } else {
                                textViewSearchResult.setText("No student found.");
                                textViewSearchResult.setVisibility(View.VISIBLE);
                                selectedStudentId = -1;
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Search failed.", Toast.LENGTH_SHORT).show());
        requestQueue.add(request);
    }

    private void sendFeedback() {
        String feedbackText = editTextFeedback.getText().toString().trim();
        if (selectedStudentId == -1) {
            Toast.makeText(this, "Please search and select a student first.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (feedbackText.isEmpty()) {
            Toast.makeText(this, "Feedback message cannot be empty.", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/send_feedback.php";
        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        Toast.makeText(this, jsonResponse.getString("message"), Toast.LENGTH_LONG).show();
                        if ("success".equals(jsonResponse.getString("status"))) {
                            finish(); // Close activity on success
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Failed to send feedback.", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("teacher_id", String.valueOf(teacherId));
                params.put("student_id", String.valueOf(selectedStudentId));
                params.put("feedback_text", feedbackText);
                return params;
            }
        };
        requestQueue.add(request);
    }
}
