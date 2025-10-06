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
import com.example.smartshiksha.Adapters.StudentAdapter;
import com.example.smartshiksha.Models.Student;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class TeacherStudentListActivity extends AppCompatActivity {

    private RecyclerView studentsRecyclerView;
    private StudentAdapter studentAdapter;
    private List<Student> studentList;
    private RequestQueue requestQueue;
    private ProgressBar progressBar;
    private TextView textViewEmpty;
    private int teacherId;

    private static final String FETCH_URL = "https://lionsgoldencircle.com/SmartShiksha/Api/fetch_teacher_students.php";
    private static final String DELETE_URL = "https://lionsgoldencircle.com/SmartShiksha/Api/delete_student.php";

    private ActivityResultLauncher<Intent> addEditStudentLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_student_list);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }

        studentsRecyclerView = findViewById(R.id.studentsRecyclerView);
        progressBar = findViewById(R.id.progressBar);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        FloatingActionButton fabAddStudent = findViewById(R.id.fabAddStudent);

        studentsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        studentList = new ArrayList<>();
        requestQueue = Volley.newRequestQueue(this);

        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        teacherId = prefs.getInt("user_id", -1);

        if (teacherId == -1) {
            Toast.makeText(this, "Session error. Please log in again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        addEditStudentLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        fetchStudents();
                    }
                }
        );

        setupAdapter();
        fetchStudents();

        fabAddStudent.setOnClickListener(v -> {
            Intent intent = new Intent(TeacherStudentListActivity.this, AddEditStudentActivity.class);
            intent.putExtra("TEACHER_ID", teacherId);
            addEditStudentLauncher.launch(intent);
        });
    }

    private void setupAdapter() {
        studentAdapter = new StudentAdapter(studentList, new StudentAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(int position) {
                Intent intent = new Intent(TeacherStudentListActivity.this, AddEditStudentActivity.class);
                intent.putExtra("STUDENT_DATA", studentList.get(position));
                intent.putExtra("TEACHER_ID", teacherId);
                addEditStudentLauncher.launch(intent);
            }

            @Override
            public void onDeleteClick(int position) {
                new AlertDialog.Builder(TeacherStudentListActivity.this)
                        .setTitle("Delete Student")
                        .setMessage("Are you sure you want to delete this student?")
                        .setPositiveButton("Yes", (dialog, which) -> deleteStudent(studentList.get(position).getStudentId(), position))
                        .setNegativeButton("No", null)
                        .show();
            }
        });
        studentsRecyclerView.setAdapter(studentAdapter);
    }

    private void fetchStudents() {
        progressBar.setVisibility(View.VISIBLE);
        textViewEmpty.setVisibility(View.GONE);
        studentsRecyclerView.setVisibility(View.GONE);

        String url = FETCH_URL + "?teacher_id=" + teacherId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    try {
                        if ("success".equals(response.getString("status"))) {
                            studentList.clear();
                            JSONArray studentsArray = response.getJSONArray("data");
                            for (int i = 0; i < studentsArray.length(); i++) {
                                JSONObject sObj = studentsArray.getJSONObject(i);
                                studentList.add(new Student(
                                        sObj.getInt("student_id"),
                                        sObj.getString("full_name"),
                                        sObj.optString("admission_no"),
                                        sObj.optString("emergency_contact"),
                                        sObj.getInt("class_id")
                                ));
                            }
                            studentAdapter.notifyDataSetChanged();
                            textViewEmpty.setVisibility(studentList.isEmpty() ? View.VISIBLE : View.GONE);
                            studentsRecyclerView.setVisibility(studentList.isEmpty() ? View.GONE : View.VISIBLE);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Error fetching students.", Toast.LENGTH_SHORT).show();
                });
        request.setShouldCache(false);
        requestQueue.add(request);
    }

    private void deleteStudent(int studentId, final int position) {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, DELETE_URL,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        if ("success".equals(jsonResponse.getString("status"))) {
                            Toast.makeText(this, "Student deleted.", Toast.LENGTH_SHORT).show();
                            studentList.remove(position);
                            studentAdapter.notifyItemRemoved(position);
                            studentAdapter.notifyItemRangeChanged(position, studentList.size());
                            textViewEmpty.setVisibility(studentList.isEmpty() ? View.VISIBLE : View.GONE);
                        } else {
                            Toast.makeText(this, jsonResponse.getString("message"), Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Delete failed.", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("student_id", String.valueOf(studentId));
                return params;
            }
        };
        requestQueue.add(stringRequest);
    }
}
