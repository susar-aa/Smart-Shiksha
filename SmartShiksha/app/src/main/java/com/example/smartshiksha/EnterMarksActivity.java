package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.smartshiksha.Adapters.MarksAdapter;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class EnterMarksActivity extends AppCompatActivity {

    private RecyclerView marksRecyclerView;
    private MarksAdapter marksAdapter;
    private List<MarksAdapter.StudentMark> studentMarkList;
    private Button buttonSaveChanges;
    private RequestQueue requestQueue;

    private int examId, subjectId, teacherId;

    private static final String TAG = "EnterMarksActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_enter_marks);

        TextView textViewHeader = findViewById(R.id.textViewHeader);
        TextView textViewSubHeader = findViewById(R.id.textViewSubHeader);
        marksRecyclerView = findViewById(R.id.marksRecyclerView);
        buttonSaveChanges = findViewById(R.id.buttonSaveChanges);
        requestQueue = Volley.newRequestQueue(this);

        examId = getIntent().getIntExtra("EXAM_ID", -1);
        subjectId = getIntent().getIntExtra("SUBJECT_ID", -1);
        String examName = getIntent().getStringExtra("EXAM_NAME");
        String subjectName = getIntent().getStringExtra("SUBJECT_NAME");

        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        teacherId = prefs.getInt("user_id", -1);

        if (examId == -1 || subjectId == -1 || teacherId == -1) {
            Toast.makeText(this, "Error: Missing required data.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        textViewHeader.setText("Enter Marks");
        textViewSubHeader.setText("Exam: " + examName + ", Subject: " + subjectName);

        setupRecyclerView();
        fetchStudentList();

        buttonSaveChanges.setOnClickListener(v -> saveMarks());
    }

    private void setupRecyclerView() {
        studentMarkList = new ArrayList<>();
        marksAdapter = new MarksAdapter(studentMarkList);
        marksRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        marksRecyclerView.setAdapter(marksAdapter);
    }

    private void fetchStudentList() {
        // --- THIS IS THE FIX ---
        // The URL now correctly sends the teacher_id instead of a placeholder class_id.
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_student_marks.php?teacher_id=" + teacherId + "&exam_id=" + examId + "&subject_id=" + subjectId;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONArray data = response.getJSONArray("data");
                            studentMarkList.clear();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject student = data.getJSONObject(i);
                                Integer marks = student.isNull("marks_obtained") ? null : student.getInt("marks_obtained");
                                studentMarkList.add(new MarksAdapter.StudentMark(
                                        student.getInt("student_id"),
                                        student.getString("full_name"),
                                        marks
                                ));
                            }
                            marksAdapter.notifyDataSetChanged();
                        } else {
                            Toast.makeText(this, response.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "JSON parsing error: " + e.getMessage());
                    }
                },
                error -> Log.e(TAG, "Error fetching student list: " + error.getMessage()));
        request.setShouldCache(false);
        requestQueue.add(request);
    }

    private void saveMarks() {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/save_student_marks.php";

        JSONObject payload = new JSONObject();
        try {
            payload.put("exam_id", examId);
            payload.put("subject_id", subjectId);
            JSONArray marksArray = new JSONArray();
            for (MarksAdapter.StudentMark studentMark : studentMarkList) {
                if (studentMark.marks_obtained != null) {
                    JSONObject mark = new JSONObject();
                    mark.put("student_id", studentMark.student_id);
                    mark.put("marks_obtained", studentMark.marks_obtained);
                    marksArray.put(mark);
                }
            }
            payload.put("marks", marksArray);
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
                    Log.e(TAG, "Error saving marks: " + error.getMessage());
                    Toast.makeText(this, "Failed to save marks.", Toast.LENGTH_SHORT).show();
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
