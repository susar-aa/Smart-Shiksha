package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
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

public class ViewMarksActivity extends AppCompatActivity {

    private RecyclerView examsRecyclerView;
    private ExamAdapter examAdapter;
    private List<ExamAdapter.Exam> examList;
    private TextView textViewEmpty;
    private RequestQueue requestQueue;
    private int studentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_marks);

        examsRecyclerView = findViewById(R.id.examsRecyclerView);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        requestQueue = Volley.newRequestQueue(this);

        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        studentId = prefs.getInt("user_id", -1);

        if (studentId == -1) {
            Toast.makeText(this, "Session error.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupRecyclerView();
        fetchExams();
    }

    private void setupRecyclerView() {
        examList = new ArrayList<>();
        examAdapter = new ExamAdapter(examList, exam -> {
            Intent intent = new Intent(ViewMarksActivity.this, ReportCardActivity.class);
            intent.putExtra("EXAM_ID", exam.exam_id);
            intent.putExtra("EXAM_NAME", exam.exam_name);
            // Pass the studentId in the Intent
            intent.putExtra("STUDENT_ID", studentId);
            startActivity(intent);
        });
        examsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        examsRecyclerView.setAdapter(examAdapter);
    }

    private void fetchExams() {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_student_marks_summary.php?student_id=" + studentId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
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
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error fetching exams.", Toast.LENGTH_SHORT).show());
        request.setShouldCache(false);
        requestQueue.add(request);
    }
}
