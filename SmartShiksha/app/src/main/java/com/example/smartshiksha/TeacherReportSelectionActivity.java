// File: TeacherReportSelectionActivity.java
// This activity is updated to perform a live search as the user types.
package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.smartshiksha.Adapters.StudentSearchAdapter;
import com.example.smartshiksha.Models.Student;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TeacherReportSelectionActivity extends AppCompatActivity {

    private EditText editTextSearchStudent;
    private RecyclerView recyclerViewSearchResults;
    private StudentSearchAdapter searchAdapter;
    private List<Student> studentList = new ArrayList<>();
    private RequestQueue requestQueue;
    private int schoolId;
    private static final String TAG = "ReportSelection";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_report_selection);
        Log.d(TAG, "onCreate: Activity started.");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }

        editTextSearchStudent = findViewById(R.id.editTextSearchStudent);
        recyclerViewSearchResults = findViewById(R.id.recyclerViewSearchResults);

        requestQueue = Volley.newRequestQueue(this);

        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        schoolId = prefs.getInt("school_id", -1);
        Log.d(TAG, "onCreate: Retrieved school_id: " + schoolId);

        if (schoolId == -1) {
            Toast.makeText(this, "Session error. Could not get school ID.", Toast.LENGTH_LONG).show();
            Log.e(TAG, "onCreate: school_id is -1. Finishing activity.");
            finish();
            return;
        }

        setupRecyclerView();

        editTextSearchStudent.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                Log.d(TAG, "onTextChanged: User is typing, query: '" + query + "'");
                if (query.length() > 1) { // Start searching after 2 characters
                    searchStudents(query);
                } else {
                    studentList.clear();
                    searchAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupRecyclerView() {
        Log.d(TAG, "setupRecyclerView: Initializing RecyclerView and Adapter.");
        searchAdapter = new StudentSearchAdapter(studentList, student -> {
            Log.d(TAG, "onItemClick: Student selected: " + student.getFullName() + " (ID: " + student.getStudentId() + ")");
            // When a student is clicked, open the report activity
            Intent intent = new Intent(TeacherReportSelectionActivity.this, ReportActivity.class);
            intent.putExtra("student_id", student.getStudentId());
            startActivity(intent);
        });
        recyclerViewSearchResults.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewSearchResults.setAdapter(searchAdapter);
    }

    private void searchStudents(String query) {
        try {
            String encodedQuery = URLEncoder.encode(query, "UTF-8");
            String url = "https://lionsgoldencircle.com/SmartShiksha/Api/search_students.php?school_id=" + schoolId + "&query=" + encodedQuery;

            Log.d(TAG, "searchStudents: Firing search request to URL: " + url);

            JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                    response -> {
                        Log.d(TAG, "searchStudents: API Response Received: " + response.toString());
                        try {
                            if ("success".equals(response.getString("status"))) {
                                JSONArray studentsArray = response.getJSONArray("data");
                                studentList.clear();
                                Log.d(TAG, "searchStudents: Found " + studentsArray.length() + " students.");
                                for (int i = 0; i < studentsArray.length(); i++) {
                                    JSONObject studentObj = studentsArray.getJSONObject(i);
                                    studentList.add(new Student(
                                            studentObj.getInt("student_id"),
                                            studentObj.getString("full_name"),
                                            studentObj.getString("admission_no"),
                                            null, // emergency_contact is not provided by this search API
                                            -1    // class_id is not provided by this search API
                                    ));
                                }
                                searchAdapter.notifyDataSetChanged();
                            } else {
                                Log.w(TAG, "searchStudents: API returned status 'fail' or other. Message: " + response.optString("message"));
                                studentList.clear();
                                searchAdapter.notifyDataSetChanged();
                            }
                        } catch (JSONException e) {
                            Log.e(TAG, "searchStudents: JSON parsing error", e);
                        }
                    },
                    error -> {
                        Log.e(TAG, "searchStudents: Volley error", error);
                        Toast.makeText(this, "Search failed.", Toast.LENGTH_SHORT).show();
                    });
            requestQueue.add(request);

        } catch (UnsupportedEncodingException e) {
            Log.e(TAG, "searchStudents: URL Encoding error", e);
        }
    }
}
