package com.example.smartshiksha;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import com.example.smartshiksha.Adapters.TeacherHomeworkAdapter;
import com.example.smartshiksha.Models.Homework;

public class TeacherHomeworkActivity extends AppCompatActivity implements TeacherHomeworkAdapter.OnHomeworkActionListener {

    private EditText editTextTitle, editTextDescription, editTextDueDate;
    private Button buttonCreateHomework;
    private Spinner spinnerClass, spinnerSubject;
    private RequestQueue requestQueue;
    private int teacherId;

    private List<String> subjectNames = new ArrayList<>();
    private List<Integer> subjectIds = new ArrayList<>();
    private List<String> classNames = new ArrayList<>();
    private List<Integer> classIds = new ArrayList<>();

    private RecyclerView homeworkRecyclerView;
    private TeacherHomeworkAdapter adapter;
    private List<Homework> homeworkList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_homework);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }

        spinnerClass = findViewById(R.id.spinnerClass);
        spinnerSubject = findViewById(R.id.spinnerSubject);
        editTextTitle = findViewById(R.id.editTextTitle);
        editTextDescription = findViewById(R.id.editTextDescription);
        editTextDueDate = findViewById(R.id.editTextDueDate);
        buttonCreateHomework = findViewById(R.id.buttonCreateHomework);
        homeworkRecyclerView = findViewById(R.id.homeworkRecyclerView);

        homeworkRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        homeworkRecyclerView.setNestedScrollingEnabled(false); // Important for ScrollView
        adapter = new TeacherHomeworkAdapter(homeworkList, this);
        homeworkRecyclerView.setAdapter(adapter);

        requestQueue = Volley.newRequestQueue(this);

        loadSessionData();
        fetchClasses();
        fetchSubjects();

        buttonCreateHomework.setOnClickListener(v -> createHomework());
    }

    private void loadSessionData() {
        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        teacherId = prefs.getInt("user_id", -1);

        if (teacherId == -1) {
            Toast.makeText(this, "Session error. Please log in again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        fetchAssignedHomeworks();
    }

    private void fetchClasses() {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_classes.php";
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONArray classesArray = response.getJSONArray("data");
                            classNames.clear();
                            classIds.clear();
                            for (int i = 0; i < classesArray.length(); i++) {
                                JSONObject classObj = classesArray.getJSONObject(i);
                                classIds.add(classObj.getInt("class_id"));
                                classNames.add(classObj.getString("class_name"));
                            }
                            ArrayAdapter<String> classAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, classNames);
                            classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            spinnerClass.setAdapter(classAdapter);

                            SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
                            int assignedClassId = prefs.getInt("class_id", -1);
                            if (assignedClassId != -1) {
                                int position = classIds.indexOf(assignedClassId);
                                if (position != -1) {
                                    spinnerClass.setSelection(position);
                                }
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Failed to load classes.", Toast.LENGTH_SHORT).show());
        requestQueue.add(request);
    }

    private void fetchSubjects() {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_subjects.php";
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONArray subjectsArray = response.getJSONArray("data");
                            subjectNames.clear();
                            subjectIds.clear();
                            for (int i = 0; i < subjectsArray.length(); i++) {
                                JSONObject subjectObj = subjectsArray.getJSONObject(i);
                                subjectIds.add(subjectObj.getInt("subject_id"));
                                subjectNames.add(subjectObj.getString("subject_name"));
                            }
                            ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, subjectNames);
                            subjectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            spinnerSubject.setAdapter(subjectAdapter);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Failed to load subjects.", Toast.LENGTH_SHORT).show());
        requestQueue.add(request);
    }

    private void createHomework() {
        final String title = editTextTitle.getText().toString().trim();
        final String description = editTextDescription.getText().toString().trim();
        final String dueDate = editTextDueDate.getText().toString().trim();

        int selectedClassIndex = spinnerClass.getSelectedItemPosition();
        int selectedSubjectIndex = spinnerSubject.getSelectedItemPosition();

        if (selectedClassIndex == Spinner.INVALID_POSITION || selectedSubjectIndex == Spinner.INVALID_POSITION) {
            Toast.makeText(this, "Please select a class and subject.", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedClassId = classIds.get(selectedClassIndex);
        int selectedSubjectId = subjectIds.get(selectedSubjectIndex);

        if (title.isEmpty() || dueDate.isEmpty()) {
            Toast.makeText(this, "Title and Due Date are required.", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/create_homework.php";
        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        Toast.makeText(this, jsonResponse.getString("message"), Toast.LENGTH_SHORT).show();
                        if ("success".equals(jsonResponse.getString("status"))) {
                            editTextTitle.setText("");
                            editTextDescription.setText("");
                            editTextDueDate.setText("");
                            fetchAssignedHomeworks();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Network error.", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("title", title);
                params.put("description", description);
                params.put("due_date", dueDate);
                params.put("teacher_id", String.valueOf(teacherId));
                params.put("class_id", String.valueOf(selectedClassId));
                params.put("subject_id", String.valueOf(selectedSubjectId));
                params.put("document_url", "null");
                return params;
            }
        };
        requestQueue.add(request);
    }

    private void fetchAssignedHomeworks() {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_homeworks.php?user_id=" + teacherId + "&user_type=teacher";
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
                                        homework.getString("due_date")
                                ));
                            }
                            adapter.notifyDataSetChanged();
                        } else {
                            homeworkList.clear();
                            adapter.notifyDataSetChanged();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Failed to load homeworks.", Toast.LENGTH_SHORT).show());
        requestQueue.add(request);
    }

    @Override
    public void onEditClick(Homework homework) {
        showEditDialog(homework);
    }

    @Override
    public void onDeleteClick(Homework homework) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Homework")
                .setMessage("Are you sure you want to delete this homework?")
                .setPositiveButton("Delete", (dialog, which) -> deleteHomework(homework.getHomeworkId()))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showEditDialog(Homework homework) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_edit_homework, null);
        builder.setView(dialogView);

        final EditText etTitle = dialogView.findViewById(R.id.editTextTitle);
        final EditText etDescription = dialogView.findViewById(R.id.editTextDescription);
        final EditText etDueDate = dialogView.findViewById(R.id.editTextDueDate);

        etTitle.setText(homework.getTitle());
        etDescription.setText(homework.getDescription());
        etDueDate.setText(homework.getDueDate());

        builder.setTitle("Edit Homework");
        builder.setPositiveButton("Save", (dialog, which) -> {
            String newTitle = etTitle.getText().toString().trim();
            String newDescription = etDescription.getText().toString().trim();
            String newDueDate = etDueDate.getText().toString().trim();
            updateHomework(homework.getHomeworkId(), newTitle, newDescription, newDueDate);
        });
        builder.setNegativeButton("Cancel", null);
        builder.create().show();
    }

    private void updateHomework(int homeworkId, String title, String description, String dueDate) {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/update_homework.php";
        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        Toast.makeText(this, jsonResponse.getString("message"), Toast.LENGTH_SHORT).show();
                        if ("success".equals(jsonResponse.getString("status"))) {
                            fetchAssignedHomeworks();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Network error.", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("homework_id", String.valueOf(homeworkId));
                params.put("title", title);
                params.put("description", description);
                params.put("due_date", dueDate);
                return params;
            }
        };
        requestQueue.add(request);
    }

    private void deleteHomework(int homeworkId) {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/delete_homework.php";
        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        Toast.makeText(this, jsonResponse.getString("message"), Toast.LENGTH_SHORT).show();
                        if ("success".equals(jsonResponse.getString("status"))) {
                            fetchAssignedHomeworks();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Network error.", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("homework_id", String.valueOf(homeworkId));
                return params;
            }
        };
        requestQueue.add(request);
    }
}
