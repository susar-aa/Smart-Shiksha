package com.example.smartshiksha;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartshiksha.Adapters.ClassAdapter;
import com.example.smartshiksha.Models.Class;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ClassListActivity extends AppCompatActivity implements ClassAdapter.OnEditClickListener, ClassAdapter.OnDeleteClickListener {

    private static final String TAG = "ClassListActivity";
    private int schoolId;

    private RecyclerView recyclerView;
    private FloatingActionButton fabAddClass;
    private ProgressBar progressBar;
    private TextView tvNoClasses;

    private ClassAdapter classAdapter;
    private List<Class> classList;
    private final OkHttpClient client = new OkHttpClient();

    private static final String FETCH_CLASSES_URL = "https://lionsgoldencircle.com/SmartShiksha/Api/fetch_classes.php";
    private static final String ADD_CLASS_URL = "https://lionsgoldencircle.com/SmartShiksha/Api/add_class.php";
    private static final String UPDATE_CLASS_URL = "https://lionsgoldencircle.com/SmartShiksha/Api/update_class.php";
    private static final String DELETE_CLASS_URL = "https://lionsgoldencircle.com/SmartShiksha/Api/delete_class.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_class_list);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }

        recyclerView = findViewById(R.id.recyclerView);
        fabAddClass = findViewById(R.id.fabAddClass);
        progressBar = findViewById(R.id.progressBar);
        tvNoClasses = findViewById(R.id.tvNoClasses);

        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        schoolId = prefs.getInt("school_id", -1);
        if (schoolId == -1) {
            Toast.makeText(this, "School ID not found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        classList = new ArrayList<>();
        classAdapter = new ClassAdapter(classList, this, this, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(classAdapter);

        fabAddClass.setOnClickListener(v -> showAddClassDialog());

        fetchClasses();
    }

    private void fetchClasses() {
        showLoading(true);
        Request request = new Request.Builder()
                .url(FETCH_CLASSES_URL + "?school_id=" + schoolId)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(ClassListActivity.this, "Failed to connect to server.", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                final String responseBody = response.body().string();
                runOnUiThread(() -> handleClassesResponse(responseBody));
            }
        });
    }

    private void handleClassesResponse(String response) {
        showLoading(false);
        try {
            JSONObject jsonResponse = new JSONObject(response);
            if ("success".equals(jsonResponse.getString("status"))) {
                classList.clear();
                JSONArray dataArray = jsonResponse.getJSONArray("data");
                for (int i = 0; i < dataArray.length(); i++) {
                    JSONObject classObject = dataArray.getJSONObject(i);
                    classList.add(new Class(
                            classObject.getInt("class_id"),
                            classObject.getString("class_name"),
                            classObject.getString("section")
                    ));
                }
                classAdapter.notifyDataSetChanged();
                tvNoClasses.setVisibility(classList.isEmpty() ? View.VISIBLE : View.GONE);
                recyclerView.setVisibility(classList.isEmpty() ? View.GONE : View.VISIBLE);
            } else {
                tvNoClasses.setText(jsonResponse.getString("message"));
                tvNoClasses.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            }
        } catch (JSONException e) {
            tvNoClasses.setText("Failed to parse server response.");
            tvNoClasses.setVisibility(View.VISIBLE);
        }
    }

    private void showAddClassDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_edit_class, null);
        builder.setView(dialogView);
        builder.setTitle("Add New Class");

        final EditText etClassName = dialogView.findViewById(R.id.etClassName);
        final EditText etSection = dialogView.findViewById(R.id.etSection);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String className = etClassName.getText().toString().trim();
            String section = etSection.getText().toString().trim();
            if (className.isEmpty() || section.isEmpty()) {
                Toast.makeText(this, "Please fill all fields.", Toast.LENGTH_SHORT).show();
            } else {
                performAdd(className, section);
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.create().show();
    }

    private void performAdd(String className, String section) {
        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("school_id", schoolId);
            jsonBody.put("class_name", className);
            jsonBody.put("section", section);
        } catch (JSONException e) { return; }

        RequestBody body = RequestBody.create(jsonBody.toString(), MediaType.get("application/json; charset=utf-8"));
        Request request = new Request.Builder().url(ADD_CLASS_URL).post(body).build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(ClassListActivity.this, "Failed to connect to server.", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                final String responseBody = response.body().string();
                runOnUiThread(() -> handleEditDeleteResponse(responseBody));
            }
        });
    }

    @Override
    public void onEditClick(Class classToEdit) {
        showEditClassDialog(classToEdit);
    }

    @Override
    public void onDeleteClick(Class classToDelete) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Class")
                .setMessage("Are you sure you want to delete class " + classToDelete.getClassName() + " (" + classToDelete.getSection() + ")?")
                .setPositiveButton("Yes", (dialog, which) -> performDelete(classToDelete.getClassId()))
                .setNegativeButton("No", null)
                .show();
    }

    private void showEditClassDialog(Class classToEdit) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_edit_class, null);
        builder.setView(dialogView);
        builder.setTitle("Edit Class");

        final EditText etClassName = dialogView.findViewById(R.id.etClassName);
        final EditText etSection = dialogView.findViewById(R.id.etSection);

        etClassName.setText(classToEdit.getClassName());
        etSection.setText(classToEdit.getSection());

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newClassName = etClassName.getText().toString().trim();
            String newSection = etSection.getText().toString().trim();
            if (newClassName.isEmpty() || newSection.isEmpty()) {
                Toast.makeText(this, "Please fill all fields.", Toast.LENGTH_SHORT).show();
            } else {
                performEdit(classToEdit.getClassId(), newClassName, newSection);
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.create().show();
    }

    private void performEdit(int classId, String className, String section) {
        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("class_id", classId);
            jsonBody.put("class_name", className);
            jsonBody.put("section", section);
        } catch (JSONException e) { return; }

        RequestBody body = RequestBody.create(jsonBody.toString(), MediaType.get("application/json; charset=utf-8"));
        Request request = new Request.Builder().url(UPDATE_CLASS_URL).post(body).build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(ClassListActivity.this, "Failed to connect to server.", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                final String responseBody = response.body().string();
                runOnUiThread(() -> handleEditDeleteResponse(responseBody));
            }
        });
    }

    private void performDelete(int classId) {
        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("class_id", classId);
        } catch (JSONException e) { return; }

        RequestBody body = RequestBody.create(jsonBody.toString(), MediaType.get("application/json; charset=utf-8"));
        Request request = new Request.Builder().url(DELETE_CLASS_URL).post(body).build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(ClassListActivity.this, "Failed to connect to server.", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                final String responseBody = response.body().string();
                runOnUiThread(() -> handleEditDeleteResponse(responseBody));
            }
        });
    }

    private void handleEditDeleteResponse(String response) {
        try {
            JSONObject jsonResponse = new JSONObject(response);
            Toast.makeText(this, jsonResponse.getString("message"), Toast.LENGTH_SHORT).show();
            if ("success".equals(jsonResponse.getString("status"))) {
                fetchClasses();
            }
        } catch (JSONException e) {
            Toast.makeText(this, "Failed to parse server response.", Toast.LENGTH_SHORT).show();
        }
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(show ? View.GONE : recyclerView.getVisibility());
        tvNoClasses.setVisibility(show ? View.GONE : tvNoClasses.getVisibility());
    }
}
