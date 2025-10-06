package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.smartshiksha.Adapters.ReportCardAdapter;
import com.example.smartshiksha.Models.Mark;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ReportCardActivity extends AppCompatActivity {

    private static final String TAG = "ReportCardActivity";

    private RecyclerView marksRecyclerView;
    private ReportCardAdapter reportCardAdapter;
    private List<Mark> markList;
    private TextView textViewEmpty, textViewExamName;
    private RequestQueue requestQueue;
    private int studentId;
    private int examId;
    private String examName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_card);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        marksRecyclerView = findViewById(R.id.marksRecyclerView);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        textViewExamName = findViewById(R.id.textViewExamName);
        requestQueue = Volley.newRequestQueue(this);

        studentId = getIntent().getIntExtra("STUDENT_ID", -1);
        examId = getIntent().getIntExtra("EXAM_ID", -1);
        examName = getIntent().getStringExtra("EXAM_NAME");

        if (studentId == -1 || examId == -1) {
            Toast.makeText(this, "Error: Missing student or exam data.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Set the title on the toolbar and the TextView
        getSupportActionBar().setTitle(examName);
        textViewExamName.setText(examName);

        setupRecyclerView();
        fetchMarks();
    }

    private void setupRecyclerView() {
        markList = new ArrayList<>();
        reportCardAdapter = new ReportCardAdapter(markList);
        marksRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        marksRecyclerView.setAdapter(reportCardAdapter);
    }

    private void fetchMarks() {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_student_marks_report.php?student_id=" + studentId + "&exam_id=" + examId;
        Log.d(TAG, "Fetching marks from URL: " + url);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    Log.d(TAG, "API Response: " + response.toString());
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONArray data = response.getJSONArray("data");
                            markList.clear();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject markObj = data.getJSONObject(i);
                                Mark item = new Mark();
                                item.setSubjectName(markObj.getString("subject_name"));
                                item.setMarksObtained(markObj.getInt("marks_obtained"));
                                markList.add(item);
                            }
                            reportCardAdapter.notifyDataSetChanged();
                            textViewEmpty.setVisibility(markList.isEmpty() ? View.VISIBLE : View.GONE);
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
                    Toast.makeText(this, "Error fetching report card.", Toast.LENGTH_SHORT).show();
                });
        request.setShouldCache(false);
        requestQueue.add(request);
    }
}
