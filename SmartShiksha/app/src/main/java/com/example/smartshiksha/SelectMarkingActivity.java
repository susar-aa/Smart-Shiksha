package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class SelectMarkingActivity extends AppCompatActivity {

    private static class DropdownItem implements Serializable {
        int id;
        String name;
        public DropdownItem(int id, String name) { this.id = id; this.name = name; }
        @Override public String toString() { return name; }
    }

    private Spinner spinnerExams, spinnerSubjects;
    private Button buttonProceed;
    private RequestQueue requestQueue;
    private List<DropdownItem> examList, subjectList;
    private ArrayAdapter<DropdownItem> examAdapter, subjectAdapter;

    private static final String TAG = "SelectMarkingActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_marking);

        spinnerExams = findViewById(R.id.spinnerExams);
        spinnerSubjects = findViewById(R.id.spinnerSubjects);
        buttonProceed = findViewById(R.id.buttonProceed);
        requestQueue = Volley.newRequestQueue(this);

        setupSpinners();
        fetchDropdownData();

        buttonProceed.setOnClickListener(v -> {
            DropdownItem selectedExam = (DropdownItem) spinnerExams.getSelectedItem();
            DropdownItem selectedSubject = (DropdownItem) spinnerSubjects.getSelectedItem();

            if (selectedExam == null || selectedSubject == null) {
                Toast.makeText(this, "Please make a selection.", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(SelectMarkingActivity.this, EnterMarksActivity.class);
            intent.putExtra("EXAM_ID", selectedExam.id);
            intent.putExtra("EXAM_NAME", selectedExam.name);
            intent.putExtra("SUBJECT_ID", selectedSubject.id);
            intent.putExtra("SUBJECT_NAME", selectedSubject.name);
            startActivity(intent);
        });
    }

    private void setupSpinners() {
        examList = new ArrayList<>();
        subjectList = new ArrayList<>();
        examAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, examList);
        subjectAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, subjectList);
        examAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        subjectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerExams.setAdapter(examAdapter);
        spinnerSubjects.setAdapter(subjectAdapter);
    }

    private void fetchDropdownData() {
        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        int schoolId = prefs.getInt("school_id", -1);
        if (schoolId == -1) {
            Toast.makeText(this, "School ID not found.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Fetch Exams
        String examsUrl = "https://lionsgoldencircle.com/SmartShiksha/Api/get_school_exams.php?school_id=" + schoolId;
        JsonObjectRequest examsRequest = new JsonObjectRequest(Request.Method.GET, examsUrl, null,
                response -> parseDropdownResponse(response, examList, examAdapter, "exam_id", "exam_name"),
                error -> Log.e(TAG, "Error fetching exams: " + error.getMessage()));

        // Fetch Subjects
        String subjectsUrl = "https://lionsgoldencircle.com/SmartShiksha/Api/get_teacher_subjects.php?school_id=" + schoolId;
        JsonObjectRequest subjectsRequest = new JsonObjectRequest(Request.Method.GET, subjectsUrl, null,
                response -> parseDropdownResponse(response, subjectList, subjectAdapter, "subject_id", "subject_name"),
                error -> Log.e(TAG, "Error fetching subjects: " + error.getMessage()));

        requestQueue.add(examsRequest);
        requestQueue.add(subjectsRequest);
    }

    private void parseDropdownResponse(JSONObject response, List<DropdownItem> list, ArrayAdapter<DropdownItem> adapter, String idKey, String nameKey) {
        try {
            if ("success".equals(response.getString("status"))) {
                JSONArray data = response.getJSONArray("data");
                list.clear();
                for (int i = 0; i < data.length(); i++) {
                    JSONObject item = data.getJSONObject(i);
                    list.add(new DropdownItem(item.getInt(idKey), item.getString(nameKey)));
                }
                adapter.notifyDataSetChanged();
            }
        } catch (JSONException e) {
            Log.e(TAG, "JSON parsing error: " + e.getMessage());
        }
    }
}
