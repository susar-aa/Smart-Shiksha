package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import com.example.smartshiksha.Adapters.StudentHomeworkAdapter;
import com.example.smartshiksha.Models.Homework;

public class StudentHomeworkActivity extends AppCompatActivity {

    private RequestQueue requestQueue;
    private int studentId;
    private RecyclerView homeworkRecyclerView;
    private StudentHomeworkAdapter adapter;
    private List<Homework> homeworkList = new ArrayList<>();
    private TextView textViewEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_homework);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }

        homeworkRecyclerView = findViewById(R.id.homeworkRecyclerView);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        homeworkRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // The listener has been removed from the adapter constructor
        adapter = new StudentHomeworkAdapter(homeworkList);
        homeworkRecyclerView.setAdapter(adapter);

        requestQueue = Volley.newRequestQueue(this);

        loadSessionData();
    }

    private void loadSessionData() {
        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        studentId = prefs.getInt("user_id", -1);

        if (studentId == -1) {
            Toast.makeText(this, "Session error. Please log in again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        fetchHomeworks();
    }

    private void fetchHomeworks() {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_homeworks.php?user_id=" + studentId + "&user_type=student";

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONArray homeworksArray = response.getJSONArray("data");
                            homeworkList.clear();
                            for (int i = 0; i < homeworksArray.length(); i++) {
                                JSONObject homework = homeworksArray.getJSONObject(i);
                                homeworkList.add(new Homework(
                                        homework.getInt("homework_id"),
                                        homework.getString("title"),
                                        homework.getString("description"),
                                        homework.optString("status", "To Do"),
                                        homework.optString("feedback", "No feedback yet."),
                                        homework.getString("due_date"),
                                        homework.optString("submission_document_url", "")
                                ));
                            }
                            adapter.notifyDataSetChanged();
                            textViewEmpty.setVisibility(homeworkList.isEmpty() ? View.VISIBLE : View.GONE);
                        } else {
                            textViewEmpty.setVisibility(View.VISIBLE);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Failed to load homeworks.", Toast.LENGTH_SHORT).show());
        requestQueue.add(request);
    }

    // The onSubmitClick and submitHomework methods have been removed as they are no longer needed.
}
