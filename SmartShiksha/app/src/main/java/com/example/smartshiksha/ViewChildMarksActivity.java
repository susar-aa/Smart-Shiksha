package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.smartshiksha.Adapters.ExamAdapter;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ViewChildMarksActivity extends AppCompatActivity {

    private static final String TAG = "ViewChildMarksActivity";

    private RecyclerView examsRecyclerView;
    private ExamAdapter examAdapter;
    private List<ExamAdapter.Exam> examList;
    private TextView textViewEmpty;
    private RequestQueue requestQueue;
    private int childId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_marks); // Ensure this matches your XML file name

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        examsRecyclerView = findViewById(R.id.examsRecyclerView);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        requestQueue = Volley.newRequestQueue(this);

        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        childId = prefs.getInt("child_id", -1);

        if (childId == -1) {
            Toast.makeText(this, "Child not assigned.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupRecyclerView();
        fetchExams();
    }

    private void setupRecyclerView() {
        examList = new ArrayList<>();
        examAdapter = new ExamAdapter(examList, exam -> {
            Intent intent = new Intent(ViewChildMarksActivity.this, ReportCardActivity.class);
            intent.putExtra("EXAM_ID", exam.exam_id);
            intent.putExtra("EXAM_NAME", exam.exam_name);
            intent.putExtra("STUDENT_ID", childId);
            startActivity(intent);
        });
        examsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        examsRecyclerView.setAdapter(examAdapter);
    }

    private void fetchExams() {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_student_marks_summary.php?student_id=" + childId;
        Log.d(TAG, "Fetching exams from URL: " + url);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    Log.d(TAG, "API Response: " + response.toString());
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONArray data = response.getJSONArray("data");
                            examList.clear();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject examObj = data.getJSONObject(i);
                                ExamAdapter.Exam exam = new ExamAdapter.Exam();
                                exam.exam_id = examObj.getInt("exam_id");
                                exam.exam_name = examObj.getString("exam_name");
                                exam.exam_date = examObj.getString("exam_date");
                                examList.add(exam);
                            }
                            examAdapter.notifyDataSetChanged();
                            textViewEmpty.setVisibility(examList.isEmpty() ? View.VISIBLE : View.GONE);
                        } else {
                            textViewEmpty.setVisibility(View.VISIBLE);
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "JSON parsing error: " + e.getMessage());
                        e.printStackTrace();
                    }
                },
                error -> {
                    Log.e(TAG, "Volley Error: " + error.toString());
                    Toast.makeText(this, "Error fetching exams.", Toast.LENGTH_SHORT).show();
                });
        request.setShouldCache(false);
        requestQueue.add(request);
    }
}
