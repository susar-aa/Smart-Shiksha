package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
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
import com.example.smartshiksha.Models.Student;
import com.google.android.material.textfield.TextInputLayout;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class AddEditStudentActivity extends AppCompatActivity {

    private static class SchoolClass {
        int id;
        String displayName;
        public SchoolClass(int id, String displayName) { this.id = id; this.displayName = displayName; }
        @Override public String toString() { return displayName; }
    }

    private EditText editTextFullName, editTextEmail, editTextPassword, editTextAdmissionNo, editTextEmergencyContact;
    private Spinner spinnerClasses;
    private TextView textViewClassLabel;
    private TextInputLayout layoutPassword;
    private Button buttonSave;
    private TextView textViewTitle;
    private RequestQueue requestQueue;

    private Student studentToEdit;
    private List<SchoolClass> classList;
    private ArrayAdapter<SchoolClass> classAdapter;
    private int teacherId = -1;

    private static final String API_URL = "https://lionsgoldencircle.com/SmartShiksha/Api/add_edit_student.php";
    private static final String FETCH_CLASSES_URL = "https://lionsgoldencircle.com/SmartShiksha/Api/fetch_classes.php";
    private static final String FETCH_STUDENT_DETAILS_URL = "https://lionsgoldencircle.com/SmartShiksha/Api/get_student_details.php";
    private static final String TAG = "AddEditStudentActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_student);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }

        editTextFullName = findViewById(R.id.editTextFullName);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        editTextAdmissionNo = findViewById(R.id.editTextAdmissionNo);
        editTextEmergencyContact = findViewById(R.id.editTextEmergencyContact);
        spinnerClasses = findViewById(R.id.spinnerClasses);
        textViewClassLabel = findViewById(R.id.textViewClassLabel);
        layoutPassword = findViewById(R.id.layoutPassword);
        buttonSave = findViewById(R.id.buttonSave);
        textViewTitle = findViewById(R.id.textViewTitle);

        requestQueue = Volley.newRequestQueue(this);

        if (getIntent().hasExtra("TEACHER_ID")) {
            teacherId = getIntent().getIntExtra("TEACHER_ID", -1);
            spinnerClasses.setVisibility(View.GONE);
            textViewClassLabel.setVisibility(View.GONE);
        } else {
            classList = new ArrayList<>();
            classAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, classList);
            classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerClasses.setAdapter(classAdapter);
            fetchClasses();
        }

        if (getIntent().hasExtra("STUDENT_DATA")) {
            studentToEdit = (Student) getIntent().getSerializableExtra("STUDENT_DATA");
            populateFields();
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Edit Student");
        } else {
            textViewTitle.setText("Add New Student");
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Add New Student");
            layoutPassword.setVisibility(View.VISIBLE);
        }

        buttonSave.setOnClickListener(v -> saveStudentData());
    }

    private void fetchClasses() {
        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        int schoolId = prefs.getInt("school_id", -1);
        String url = FETCH_CLASSES_URL + "?school_id=" + schoolId;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONArray data = response.getJSONArray("data");
                            classList.clear();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject classObj = data.getJSONObject(i);
                                String className = classObj.getString("class_name");
                                String section = classObj.optString("section", "");
                                String displayName = className + (section.isEmpty() ? "" : " - " + section);
                                classList.add(new SchoolClass(classObj.getInt("class_id"), displayName));
                            }
                            classAdapter.notifyDataSetChanged();
                            if (studentToEdit != null) {
                                selectSpinnerItemByValue(studentToEdit.getClassId());
                            }
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing classes: " + e.getMessage());
                    }
                },
                error -> Log.e(TAG, "Error fetching classes: " + error.toString()));
        requestQueue.add(request);
    }

    private void populateFields() {
        if (studentToEdit != null) {
            textViewTitle.setText("Edit Student Details");
            editTextFullName.setText(studentToEdit.getFullName());
            editTextAdmissionNo.setText(studentToEdit.getAdmissionNo());
            editTextEmergencyContact.setText(studentToEdit.getEmergencyContact());
            layoutPassword.setVisibility(View.GONE);

            // Fetch full student details to get the email address
            String url = FETCH_STUDENT_DETAILS_URL + "?student_id=" + studentToEdit.getStudentId();
            Log.d(TAG, "populateFields: Fetching full details from " + url); // ADDED LOG
            JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                    response -> {
                        Log.d(TAG, "populateFields: Response received: " + response.toString()); // ADDED LOG
                        try {
                            if ("success".equals(response.getString("status"))) {
                                JSONObject studentData = response.getJSONObject("data");
                                String email = studentData.optString("email", "");
                                Log.d(TAG, "populateFields: Email found in response: '" + email + "'"); // ADDED LOG
                                editTextEmail.setText(email);
                            } else {
                                Log.w(TAG, "populateFields: API returned failure status for student details."); // ADDED LOG
                            }
                        } catch (JSONException e) {
                            Log.e(TAG, "Error parsing student details for email: ", e);
                        }
                    },
                    error -> Log.e(TAG, "Volley error fetching student details for email: ", error));
            requestQueue.add(request);
        }
    }

    private void selectSpinnerItemByValue(int classId) {
        if (classAdapter == null) return;
        for (int i = 0; i < classAdapter.getCount(); i++) {
            if (classAdapter.getItem(i).id == classId) {
                spinnerClasses.setSelection(i);
                break;
            }
        }
    }

    private void saveStudentData() {
        String fullName = editTextFullName.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if (TextUtils.isEmpty(fullName) || TextUtils.isEmpty(email)) {
            Toast.makeText(this, "Name and Email are required.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (studentToEdit == null && TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Password is required for new students.", Toast.LENGTH_SHORT).show();
            return;
        }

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
                params.put("full_name", editTextFullName.getText().toString().trim());
                params.put("email", editTextEmail.getText().toString().trim());
                params.put("admission_no", editTextAdmissionNo.getText().toString().trim());
                params.put("emergency_contact", editTextEmergencyContact.getText().toString().trim());

                if (studentToEdit != null) {
                    params.put("student_id", String.valueOf(studentToEdit.getStudentId()));
                    if (spinnerClasses.getVisibility() == View.VISIBLE) {
                        SchoolClass selectedClass = (SchoolClass) spinnerClasses.getSelectedItem();
                        if (selectedClass != null) {
                            params.put("class_id", String.valueOf(selectedClass.id));
                        }
                    }
                } else {
                    params.put("password", editTextPassword.getText().toString().trim());
                    if (teacherId != -1) {
                        params.put("teacher_id", String.valueOf(teacherId));
                    } else {
                        if (spinnerClasses.getVisibility() == View.VISIBLE) {
                            SchoolClass selectedClass = (SchoolClass) spinnerClasses.getSelectedItem();
                            if (selectedClass != null) {
                                params.put("class_id", String.valueOf(selectedClass.id));
                            }
                        }
                    }
                }
                Log.d(TAG, "Sending params to server: " + params.toString());
                return params;
            }
        };
        requestQueue.add(stringRequest);
    }
}
