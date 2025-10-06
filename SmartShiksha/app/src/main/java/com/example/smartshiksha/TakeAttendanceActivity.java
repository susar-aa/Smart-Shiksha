package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.smartshiksha.Adapters.AttendanceAdapter;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class TakeAttendanceActivity extends AppCompatActivity {

    private RecyclerView attendanceRecyclerView;
    private AttendanceAdapter attendanceAdapter;
    private List<AttendanceAdapter.StudentAttendance> studentList;
    private TextView textViewDate;
    private Button buttonSaveChanges;
    private ProgressBar progressBar;
    private RequestQueue requestQueue;
    private int teacherId;
    private String currentDate;

    private static final String TAG = "TakeAttendanceActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_take_attendance);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }

        textViewDate = findViewById(R.id.textViewDate);
        attendanceRecyclerView = findViewById(R.id.attendanceRecyclerView);
        buttonSaveChanges = findViewById(R.id.buttonSaveChanges);
        progressBar = findViewById(R.id.progressBar);
        requestQueue = Volley.newRequestQueue(this);

        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        teacherId = prefs.getInt("user_id", -1);

        if (teacherId == -1) {
            Toast.makeText(this, "Session error. Please log in again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        setupRecyclerView();
        setCurrentDate();

        textViewDate.setOnClickListener(v -> showDatePickerDialog());
        buttonSaveChanges.setOnClickListener(v -> saveAttendance());
    }

    private void setupRecyclerView() {
        studentList = new ArrayList<>();
        attendanceAdapter = new AttendanceAdapter(studentList);
        attendanceRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        attendanceRecyclerView.setAdapter(attendanceAdapter);
    }

    private void setCurrentDate() {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        currentDate = dateFormat.format(calendar.getTime());
        textViewDate.setText("Date: " + currentDate);
        fetchStudentsForDate(currentDate);
    }

    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            calendar.set(year, month, dayOfMonth);
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            currentDate = dateFormat.format(calendar.getTime());
            textViewDate.setText("Date: " + currentDate);
            fetchStudentsForDate(currentDate);
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void fetchStudentsForDate(String date) {
        progressBar.setVisibility(View.VISIBLE);
        attendanceRecyclerView.setVisibility(View.GONE);
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_students_for_attendance.php?teacher_id=" + teacherId + "&date=" + date;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    attendanceRecyclerView.setVisibility(View.VISIBLE);
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONArray data = response.getJSONArray("data");
                            studentList.clear();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject studentObj = data.getJSONObject(i);
                                AttendanceAdapter.StudentAttendance student = new AttendanceAdapter.StudentAttendance();
                                student.student_id = studentObj.getInt("student_id");
                                student.full_name = studentObj.getString("full_name");
                                student.status = studentObj.isNull("status") ? "Present" : studentObj.getString("status"); // Default to Present
                                studentList.add(student);
                            }
                            attendanceAdapter.notifyDataSetChanged();
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "JSON parsing error: " + e.getMessage());
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    Log.e(TAG, "Error fetching students: " + error.toString());
                });
        request.setShouldCache(false);
        requestQueue.add(request);
    }

    private void saveAttendance() {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/save_attendance.php";

        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        int classId = prefs.getInt("class_id", -1);

        if (classId == -1) {
            Toast.makeText(this, "Could not find your class ID. Please try again.", Toast.LENGTH_SHORT).show();
            return;
        }

        JSONObject payload = new JSONObject();
        try {
            payload.put("class_id", classId);
            payload.put("date", currentDate);
            JSONArray attendanceArray = new JSONArray();
            for (AttendanceAdapter.StudentAttendance student : studentList) {
                JSONObject record = new JSONObject();
                record.put("student_id", student.student_id);
                record.put("status", student.status);
                attendanceArray.put(record);
            }
            payload.put("attendance", attendanceArray);
        } catch (JSONException e) {
            e.printStackTrace();
            return;
        }

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        Toast.makeText(this, jsonResponse.getString("message"), Toast.LENGTH_SHORT).show();
                        if ("success".equals(jsonResponse.getString("status"))) {
                            finish();
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing save response: " + e.getMessage());
                    }
                },
                error -> {
                    Log.e(TAG, "Error saving attendance: " + error.toString());
                    Toast.makeText(this, "Failed to save attendance.", Toast.LENGTH_SHORT).show();
                }) {
            @Override
            public byte[] getBody() {
                return payload.toString().getBytes();
            }
            @Override
            public String getBodyContentType() {
                return "application/json; charset=utf-8";
            }
        };
        requestQueue.add(request);
    }
}
