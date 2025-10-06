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
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.example.smartshiksha.Adapters.ParentHomeworkAdapter;
import com.example.smartshiksha.Models.Homework;

public class ParentHomeworkActivity extends AppCompatActivity {

    private static final String TAG = "ParentHomeworkActivity";
    private RequestQueue requestQueue;
    private int parentId;
    private RecyclerView homeworkRecyclerView;
    private ParentHomeworkAdapter adapter;
    private List<Homework> homeworkList = new ArrayList<>();
    private TextView textViewEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parent_homework);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        homeworkRecyclerView = findViewById(R.id.homeworkRecyclerView);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        homeworkRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ParentHomeworkAdapter(homeworkList);
        homeworkRecyclerView.setAdapter(adapter);

        requestQueue = Volley.newRequestQueue(this);

        loadSessionData();
    }

    private void loadSessionData() {
        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        parentId = prefs.getInt("user_id", -1);
        int childId = prefs.getInt("child_id", -1);

        if (parentId == -1 || childId == -1) {
            Toast.makeText(this, "Session or child not assigned. Please log in again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        fetchChildsHomeworks(parentId);
    }

    private void fetchChildsHomeworks(int parentId) {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_homeworks.php?user_id=" + parentId + "&user_type=parent";

        Log.d(TAG, "Fetching homeworks from URL: " + url);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    Log.d(TAG, "API Response: " + response.toString());
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONArray homeworksArray = response.getJSONArray("data");
                            homeworkList.clear();
                            String childName = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE).getString("child_name", "Child");

                            for (int i = 0; i < homeworksArray.length(); i++) {
                                JSONObject homework = homeworksArray.getJSONObject(i);
                                homeworkList.add(new Homework(
                                        homework.getString("title"),
                                        childName,
                                        homework.getString("description"),
                                        homework.getString("due_date")
                                ));
                            }
                            adapter.notifyDataSetChanged();
                            textViewEmpty.setVisibility(homeworkList.isEmpty() ? View.VISIBLE : View.GONE);
                        } else {
                            textViewEmpty.setVisibility(View.VISIBLE);
                            Toast.makeText(this, "No homework found for your child.", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing JSON: " + e.getMessage());
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing homework data.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e(TAG, "Volley Error: " + error.toString());
                    Toast.makeText(this, "Failed to load homeworks.", Toast.LENGTH_SHORT).show();
                });
        requestQueue.add(request);
    }
}
