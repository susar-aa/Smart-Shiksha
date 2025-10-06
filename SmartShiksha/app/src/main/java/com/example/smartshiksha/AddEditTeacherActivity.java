package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.smartshiksha.Models.Teacher;
import com.google.android.material.textfield.TextInputLayout;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AddEditTeacherActivity extends AppCompatActivity {

    // Simple inner class to hold class data
    private static class SchoolClass {
        int id;
        String displayName;

        public SchoolClass(int id, String displayName) {
            this.id = id;
            this.displayName = displayName;
        }

        @Override
        public String toString() {
            return displayName; // This is what will be shown in the Spinner
        }
    }

    private EditText editTextFullName, editTextEmail, editTextPassword, editTextSubject, editTextPhone;
    private Spinner spinnerClasses;
    private TextInputLayout layoutPassword;
    private Button buttonSave;
    private TextView textViewTitle;
    private RequestQueue requestQueue;

    private Teacher teacherToEdit;
    private List<SchoolClass> classList;
    private ArrayAdapter<SchoolClass> classAdapter;

    private static final String API_URL = "https://lionsgoldencircle.com/SmartShiksha/Api/add_edit_teacher.php";
    private static final String FETCH_CLASSES_URL = "https://lionsgoldencircle.com/SmartShiksha/Api/fetch_classes.php";
    private static final String TAG = "AddEditTeacherActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_teacher);

        // Initialize Views
        editTextFullName = findViewById(R.id.editTextFullName);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        editTextSubject = findViewById(R.id.editTextSubject);
        editTextPhone = findViewById(R.id.editTextPhone);
        spinnerClasses = findViewById(R.id.spinnerClasses);
        layoutPassword = findViewById(R.id.layoutPassword);
        buttonSave = findViewById(R.id.buttonSave);
        textViewTitle = findViewById(R.id.textViewTitle);

        requestQueue = Volley.newRequestQueue(this);
        classList = new ArrayList<>();
        classAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, classList);
        classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerClasses.setAdapter(classAdapter);

        fetchClasses();

        if (getIntent().hasExtra("TEACHER_DATA")) {
            teacherToEdit = (Teacher) getIntent().getSerializableExtra("TEACHER_DATA");
            populateFields();
        } else {
            textViewTitle.setText("Add New Teacher");
            layoutPassword.setVisibility(View.VISIBLE);
        }

        buttonSave.setOnClickListener(v -> saveTeacherData());
    }

    private void fetchClasses() {
        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        int schoolId = prefs.getInt("school_id", -1);
        if (schoolId == -1) {
            Toast.makeText(this, "Could not find School ID.", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = FETCH_CLASSES_URL + "?school_id=" + schoolId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONArray data = response.getJSONArray("data");
                            classList.clear();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject classObj = data.getJSONObject(i);

                                // --- MODIFIED PART ---
                                // Build the display name from the fields your script provides
                                String className = classObj.getString("class_name");
                                String section = classObj.optString("section", ""); // optString handles if section is null
                                String displayName = className + (section.isEmpty() ? "" : " - " + section);

                                classList.add(new SchoolClass(
                                        classObj.getInt("class_id"),
                                        displayName
                                ));
                            }
                            classAdapter.notifyDataSetChanged();
                            // If editing, set the spinner to the teacher's current class
                            if (teacherToEdit != null) {
                                selectSpinnerItemByValue(teacherToEdit.getClassId());
                            }
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing classes: " + e.getMessage());
                    }
                },
                error -> Log.e(TAG, "Error fetching classes: " + error.getMessage()));
        requestQueue.add(request);
    }

    private void populateFields() {
        if (teacherToEdit != null) {
            textViewTitle.setText("Edit Teacher");
            editTextFullName.setText(teacherToEdit.getFullName());
            editTextEmail.setText(teacherToEdit.getEmail());
            editTextSubject.setText(teacherToEdit.getSubject());
            editTextPhone.setText(teacherToEdit.getPhone());
            layoutPassword.setVisibility(View.GONE); // Hide password field when editing
        }
    }

    private void selectSpinnerItemByValue(int classId) {
        for (int i = 0; i < classAdapter.getCount(); i++) {
            if (classAdapter.getItem(i).id == classId) {
                spinnerClasses.setSelection(i);
                break;
            }
        }
    }

    private void saveTeacherData() {
        String fullName = editTextFullName.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String subject = editTextSubject.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if (TextUtils.isEmpty(fullName) || TextUtils.isEmpty(email) || TextUtils.isEmpty(subject)) {
            Toast.makeText(this, "Please fill all required fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (teacherToEdit == null && TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Password is required for new teachers.", Toast.LENGTH_SHORT).show();
            return;
        }

        SchoolClass selectedClass = (SchoolClass) spinnerClasses.getSelectedItem();
        if (selectedClass == null) {
            Toast.makeText(this, "Please select a class.", Toast.LENGTH_SHORT).show();
            return;
        }
        final String classId = String.valueOf(selectedClass.id);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, API_URL,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        Toast.makeText(this, jsonResponse.getString("message"), Toast.LENGTH_LONG).show();
                        if ("success".equals(jsonResponse.getString("status"))) {
                            setResult(RESULT_OK);
                            finish();
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "JSON parsing error: " + e.getMessage());
                    }
                },
                error -> {
                    NetworkResponse networkResponse = error.networkResponse;
                    String errorMessage = "Unknown error";
                    if (networkResponse != null) {
                        String result = new String(networkResponse.data, StandardCharsets.UTF_8);
                        errorMessage = "Server Error " + networkResponse.statusCode;
                        Log.e(TAG, "RAW SERVER RESPONSE:\n" + result);
                    }
                    Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("full_name", fullName);
                params.put("email", email);
                params.put("subject", subject);
                params.put("class_id", classId);
                params.put("phone", editTextPhone.getText().toString().trim());
                if (teacherToEdit != null) {
                    params.put("teacher_id", String.valueOf(teacherToEdit.getTeacherId()));
                } else {
                    params.put("password", password);
                }
                return params;
            }
        };

        requestQueue.add(stringRequest);
    }
}
