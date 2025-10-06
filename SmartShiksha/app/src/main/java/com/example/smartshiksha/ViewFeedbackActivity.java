package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.smartshiksha.Adapters.FeedbackAdapter;
import com.example.smartshiksha.Models.Feedback;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ViewFeedbackActivity extends AppCompatActivity {

    private RecyclerView recyclerViewFeedback;
    private FeedbackAdapter feedbackAdapter;
    private List<Feedback> feedbackList = new ArrayList<>();
    private TextView textViewEmpty;
    private RequestQueue requestQueue;
    private int studentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_feedback);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }

        recyclerViewFeedback = findViewById(R.id.recyclerViewFeedback);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        requestQueue = Volley.newRequestQueue(this);

        studentId = getIntent().getIntExtra("student_id", -1);
        if (studentId == -1) {
            SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
            studentId = prefs.getInt("user_id", -1);
        }

        if (studentId == -1) {
            Toast.makeText(this, "Could not identify student.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        setupRecyclerView();
        fetchFeedback();
    }

    private void setupRecyclerView() {
        feedbackAdapter = new FeedbackAdapter(feedbackList);
        recyclerViewFeedback.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewFeedback.setAdapter(feedbackAdapter);
    }

    private void fetchFeedback() {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_feedback.php?student_id=" + studentId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONArray data = response.getJSONArray("data");
                            feedbackList.clear();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject feedbackObj = data.getJSONObject(i);
                                feedbackList.add(new Feedback(
                                        feedbackObj.getString("feedback_text"),
                                        feedbackObj.getString("teacher_name"),
                                        feedbackObj.getString("created_at")
                                ));
                            }
                            feedbackAdapter.notifyDataSetChanged();
                            textViewEmpty.setVisibility(feedbackList.isEmpty() ? View.VISIBLE : View.GONE);
                        } else {
                            textViewEmpty.setVisibility(View.VISIBLE);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Failed to load feedback.", Toast.LENGTH_SHORT).show());
        requestQueue.add(request);
    }
}
