package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;

public class SchoolRegistrationActivity extends AppCompatActivity {

    private TextInputEditText editTextSchoolName, editTextSchoolAddress, editTextSchoolPhone, editTextSchoolEmail, editTextSchoolRegNumber;
    private Button buttonRegister;
    private ProgressBar progressBar;
    private RequestQueue requestQueue;

    private static final String REGISTER_SCHOOL_URL = "https://lionsgoldencircle.com/SmartShiksha/Api/register_new_school.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_school_registration);

        editTextSchoolName = findViewById(R.id.editTextSchoolName);
        editTextSchoolAddress = findViewById(R.id.editTextSchoolAddress);
        editTextSchoolPhone = findViewById(R.id.editTextSchoolPhone);
        editTextSchoolEmail = findViewById(R.id.editTextSchoolEmail);
        editTextSchoolRegNumber = findViewById(R.id.editTextSchoolRegNumber);
        buttonRegister = findViewById(R.id.buttonRegister);
        progressBar = findViewById(R.id.progressBar);

        requestQueue = Volley.newRequestQueue(this);

        buttonRegister.setOnClickListener(v -> {
            if (validateInput()) {
                registerNewSchool();
            }
        });
    }

    private boolean validateInput() {
        if (editTextSchoolName.getText().toString().trim().isEmpty()) {
            editTextSchoolName.setError("School name is required");
            return false;
        }
        if (editTextSchoolRegNumber.getText().toString().trim().isEmpty()) {
            editTextSchoolRegNumber.setError("Registration number is required");
            return false;
        }
        return true;
    }

    private void registerNewSchool() {
        setLoading(true);

        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        int principalUserId = prefs.getInt("user_id", -1);

        if (principalUserId == -1) {
            Toast.makeText(this, "Error: User session not found. Please log in again.", Toast.LENGTH_LONG).show();
            setLoading(false);
            return;
        }

        JSONObject requestBody = new JSONObject();
        try {
            requestBody.put("school_name", editTextSchoolName.getText().toString().trim());
            requestBody.put("address", editTextSchoolAddress.getText().toString().trim());
            requestBody.put("contact_number", editTextSchoolPhone.getText().toString().trim());
            requestBody.put("email", editTextSchoolEmail.getText().toString().trim());
            requestBody.put("registration_number", editTextSchoolRegNumber.getText().toString().trim());
            requestBody.put("principal_user_id", principalUserId);
        } catch (JSONException e) {
            e.printStackTrace();
            setLoading(false);
            return;
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, REGISTER_SCHOOL_URL, requestBody,
                response -> {
                    setLoading(false);
                    try {
                        String status = response.getString("status");
                        String message = response.getString("message");
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show();

                        if ("success".equals(status)) {
                            // Finish this activity and return to the previous one (SelectSchoolActivity)
                            finish();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    setLoading(false);
                    String errorMessage = "Registration failed. Please check your connection or try again.";
                    NetworkResponse networkResponse = error.networkResponse;
                    if (networkResponse != null && networkResponse.data != null) {
                        try {
                            String responseBody = new String(networkResponse.data, "utf-8");
                            JSONObject data = new JSONObject(responseBody);
                            errorMessage = data.optString("message", errorMessage);
                        } catch (UnsupportedEncodingException | JSONException e) {
                            // Could not parse the error response, use the generic message.
                        }
                    }
                    Toast.makeText(SchoolRegistrationActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                });

        requestQueue.add(jsonObjectRequest);
    }

    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        buttonRegister.setEnabled(!isLoading);
    }
}
