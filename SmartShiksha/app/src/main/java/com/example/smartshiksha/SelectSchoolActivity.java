package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;

public class SelectSchoolActivity extends AppCompatActivity {

    private Spinner spinnerSchools;
    private TextInputEditText editTextRegNumber;
    private Button buttonAssignSchool, buttonRegisterNewSchool;
    private ProgressBar progressBar;
    private RequestQueue requestQueue;

    private List<String> schoolNames = new ArrayList<>();
    private List<Integer> schoolIds = new ArrayList<>();

    private static final String FETCH_SCHOOLS_URL = "https://lionsgoldencircle.com/SmartShiksha/Api/fetch_schools.php";
    private static final String ASSIGN_SCHOOL_URL = "https://lionsgoldencircle.com/SmartShiksha/Api/assign_school.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_school);

        spinnerSchools = findViewById(R.id.spinnerSchools);
        editTextRegNumber = findViewById(R.id.editTextRegNumber);
        buttonAssignSchool = findViewById(R.id.buttonAssignSchool);
        buttonRegisterNewSchool = findViewById(R.id.buttonRegisterNewSchool);
        progressBar = findViewById(R.id.progressBar);

        requestQueue = Volley.newRequestQueue(this);

        buttonAssignSchool.setOnClickListener(v -> {
            assignSchool();
        });

        buttonRegisterNewSchool.setOnClickListener(v -> {
            Intent intent = new Intent(SelectSchoolActivity.this, SchoolRegistrationActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Fetch the list of schools every time the activity is shown.
        // This ensures the list is fresh after returning from the registration screen.
        fetchSchools();
    }

    private void fetchSchools() {
        setLoading(true);
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, FETCH_SCHOOLS_URL, null,
                response -> {
                    setLoading(false);
                    try {
                        schoolNames.clear();
                        schoolIds.clear();
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject school = response.getJSONObject(i);
                            schoolNames.add(school.getString("school_name"));
                            schoolIds.add(school.getInt("school_id"));
                        }
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, schoolNames);
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        spinnerSchools.setAdapter(adapter);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    setLoading(false);
                    Toast.makeText(this, "Failed to fetch schools", Toast.LENGTH_SHORT).show();
                });
        requestQueue.add(jsonArrayRequest);
    }

    private void assignSchool() {
        String regNumber = editTextRegNumber.getText().toString().trim();
        if (spinnerSchools.getSelectedItemPosition() < 0 || regNumber.isEmpty()) {
            Toast.makeText(this, "Please select a school and enter the registration number", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedSchoolId = schoolIds.get(spinnerSchools.getSelectedItemPosition());
        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        int principalUserId = prefs.getInt("user_id", -1);

        if (principalUserId == -1) {
            Toast.makeText(this, "Error: User session not found.", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);

        JSONObject requestBody = new JSONObject();
        try {
            requestBody.put("principal_user_id", principalUserId);
            requestBody.put("school_id", selectedSchoolId);
            requestBody.put("registration_number", regNumber);
        } catch (JSONException e) {
            e.printStackTrace();
            setLoading(false);
            return;
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, ASSIGN_SCHOOL_URL, requestBody,
                response -> {
                    setLoading(false);
                    try {
                        String status = response.getString("status");
                        String message = response.getString("message");
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show();

                        if ("success".equals(status)) {
                            // Update the local session to reflect that the school is now assigned
                            SharedPreferences.Editor editor = prefs.edit();
                            editor.putBoolean("is_school_assigned", true);
                            editor.apply();

                            // Assignment successful, navigate to the main dashboard
                            Intent intent = new Intent(SelectSchoolActivity.this, PrincipalDashboardActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                            finish();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    setLoading(false);
                    // --- IMPROVED ERROR HANDLING ---
                    String errorMessage = "Verification failed. Check your details.";
                    NetworkResponse networkResponse = error.networkResponse;
                    if (networkResponse != null && networkResponse.data != null) {
                        try {
                            String responseBody = new String(networkResponse.data, "utf-8");
                            JSONObject data = new JSONObject(responseBody);
                            errorMessage = data.optString("message", errorMessage);
                        } catch (UnsupportedEncodingException | JSONException e) {
                            // Could not parse the error response.
                        }
                    }
                    Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
                });
        requestQueue.add(jsonObjectRequest);
    }

    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        buttonAssignSchool.setEnabled(!isLoading);
        buttonRegisterNewSchool.setEnabled(!isLoading);
    }
}
