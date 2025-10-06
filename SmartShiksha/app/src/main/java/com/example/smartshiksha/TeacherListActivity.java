package com.example.smartshiksha;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.smartshiksha.Adapters.TeacherAdapter;
import com.example.smartshiksha.Models.Teacher;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class TeacherListActivity extends AppCompatActivity {

    private RecyclerView teachersRecyclerView;
    private TeacherAdapter teacherAdapter;
    private List<Teacher> teacherList;
    private RequestQueue requestQueue;
    private ProgressBar progressBar;
    private TextView textViewEmpty;
    private int schoolId;

    private static final String FETCH_URL = "https://lionsgoldencircle.com/SmartShiksha/Api/fetch_teachers.php";
    private static final String DELETE_URL = "https://lionsgoldencircle.com/SmartShiksha/Api/delete_teacher.php";

    private ActivityResultLauncher<Intent> addEditTeacherLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_list);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }

        teachersRecyclerView = findViewById(R.id.teachersRecyclerView);
        progressBar = findViewById(R.id.progressBar);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        FloatingActionButton fabAddTeacher = findViewById(R.id.fabAddTeacher);

        teachersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        teacherList = new ArrayList<>();
        requestQueue = Volley.newRequestQueue(this);

        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        schoolId = prefs.getInt("school_id", -1);

        if (schoolId == -1) {
            Toast.makeText(this, "School ID not found. Please log in again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        addEditTeacherLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        fetchTeachers();
                    }
                }
        );

        setupAdapter();
        fetchTeachers();

        fabAddTeacher.setOnClickListener(v -> {
            Intent intent = new Intent(TeacherListActivity.this, AddEditTeacherActivity.class);
            addEditTeacherLauncher.launch(intent);
        });
    }

    private void setupAdapter() {
        teacherAdapter = new TeacherAdapter(teacherList, new TeacherAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(int position) {
                Teacher teacherToEdit = teacherList.get(position);
                Intent intent = new Intent(TeacherListActivity.this, AddEditTeacherActivity.class);
                intent.putExtra("TEACHER_DATA", teacherToEdit);
                addEditTeacherLauncher.launch(intent);
            }

            @Override
            public void onDeleteClick(int position) {
                new AlertDialog.Builder(TeacherListActivity.this)
                        .setTitle("Delete Teacher")
                        .setMessage("Are you sure you want to delete this teacher?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            deleteTeacher(teacherList.get(position).getTeacherId(), position);
                        })
                        .setNegativeButton("No", null)
                        .show();
            }
        });
        teachersRecyclerView.setAdapter(teacherAdapter);
    }

    private void fetchTeachers() {
        progressBar.setVisibility(View.VISIBLE);
        textViewEmpty.setVisibility(View.GONE);
        teachersRecyclerView.setVisibility(View.GONE);

        String url = FETCH_URL + "?school_id=" + schoolId;

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    try {
                        if ("success".equals(response.getString("status"))) {
                            teacherList.clear();
                            JSONArray teachersArray = response.getJSONArray("data");
                            for (int i = 0; i < teachersArray.length(); i++) {
                                JSONObject tObj = teachersArray.getJSONObject(i);
                                teacherList.add(new Teacher(
                                        tObj.getInt("teacher_id"),
                                        tObj.getString("full_name"),
                                        tObj.optString("date_of_birth", null),
                                        tObj.optString("gender", null),
                                        tObj.optString("address", null),
                                        tObj.optString("phone", null),
                                        tObj.getString("email"),
                                        tObj.getString("subject"),
                                        tObj.getInt("class_id")
                                ));
                            }
                            teacherAdapter.notifyDataSetChanged();
                            textViewEmpty.setVisibility(teacherList.isEmpty() ? View.VISIBLE : View.GONE);
                            teachersRecyclerView.setVisibility(teacherList.isEmpty() ? View.GONE : View.VISIBLE);
                        } else {
                            Toast.makeText(this, response.getString("message"), Toast.LENGTH_SHORT).show();
                            textViewEmpty.setVisibility(View.VISIBLE);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        textViewEmpty.setVisibility(View.VISIBLE);
                        Toast.makeText(this, "Error parsing data.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    textViewEmpty.setVisibility(View.VISIBLE);
                    Toast.makeText(this, "Error fetching data. Check connection.", Toast.LENGTH_SHORT).show();
                });

        jsonObjectRequest.setShouldCache(false);
        requestQueue.add(jsonObjectRequest);
    }

    private void deleteTeacher(int teacherId, final int position) {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, DELETE_URL,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        if ("success".equals(jsonResponse.getString("status"))) {
                            Toast.makeText(this, "Teacher deleted successfully.", Toast.LENGTH_SHORT).show();
                            teacherList.remove(position);
                            teacherAdapter.notifyItemRemoved(position);
                            teacherAdapter.notifyItemRangeChanged(position, teacherList.size());
                            textViewEmpty.setVisibility(teacherList.isEmpty() ? View.VISIBLE : View.GONE);
                        } else {
                            Toast.makeText(this, jsonResponse.getString("message"), Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing delete response.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Delete failed. Check connection.", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("teacher_id", String.valueOf(teacherId));
                return params;
            }
        };
        requestQueue.add(stringRequest);
    }
}
