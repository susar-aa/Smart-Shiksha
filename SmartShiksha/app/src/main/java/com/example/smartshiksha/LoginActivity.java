package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONException;
import org.json.JSONObject;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText editTextEmail;
    private TextInputEditText editTextPassword;
    private Button loginButton;
    private TextView textViewForgotPassword;
    private ProgressBar progressBar;
    private RequestQueue requestQueue;

    private static final String LOGIN_URL = "https://lionsgoldencircle.com/SmartShiksha/Api/login.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        loginButton = findViewById(R.id.loginButton);
        textViewForgotPassword = findViewById(R.id.textViewForgotPassword);
        progressBar = findViewById(R.id.progressBar);

        requestQueue = Volley.newRequestQueue(this);

        loginButton.setOnClickListener(v -> {
            String email = editTextEmail.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Please enter both email and password", Toast.LENGTH_SHORT).show();
            } else {
                loginUser(email, password);
            }
        });

        textViewForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });
    }

    private void loginUser(String email, String password) {
        setLoading(true);

        JSONObject requestBody = new JSONObject();
        try {
            requestBody.put("email", email);
            requestBody.put("password", password);
        } catch (JSONException e) {
            e.printStackTrace();
            setLoading(false);
            return;
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, LOGIN_URL, requestBody,
                response -> {
                    setLoading(false);
                    try {
                        String status = response.getString("status");
                        if ("success".equals(status)) {
                            JSONObject userData = response.getJSONObject("user_data");
                            saveUserSession(userData);

                            String name = userData.getString("name");
                            String role = userData.getString("role");
                            boolean isSchoolAssigned = userData.getBoolean("is_school_assigned");

                            Toast.makeText(LoginActivity.this, "Welcome " + name, Toast.LENGTH_SHORT).show();

                            if ("Principal".equals(role) && !isSchoolAssigned) {
                                Intent intent = new Intent(LoginActivity.this, SelectSchoolActivity.class);
                                startActivity(intent);
                                finish();
                            } else {
                                navigateToDashboard(role);
                            }
                        } else {
                            String message = response.getString("message");
                            Toast.makeText(LoginActivity.this, message, Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(LoginActivity.this, "Error parsing response.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    setLoading(false);
                    Toast.makeText(LoginActivity.this, "Login failed. Check connection.", Toast.LENGTH_LONG).show();
                });

        requestQueue.add(jsonObjectRequest);
    }

    private void saveUserSession(JSONObject userData) throws JSONException {
        SharedPreferences sharedPreferences = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        editor.putBoolean("isLoggedIn", true);
        editor.putInt("user_id", userData.getInt("user_id"));
        editor.putString("name", userData.getString("name"));
        editor.putString("role", userData.getString("role"));
        editor.putBoolean("is_school_assigned", userData.getBoolean("is_school_assigned"));

        editor.putInt("school_id", userData.optInt("school_id", -1));
        editor.putString("school_name", userData.optString("school_name", "No School Assigned"));

        editor.apply();
    }

    private void navigateToDashboard(String role) {
        Intent intent;
        switch (role.toLowerCase()) {
            case "principal":
                intent = new Intent(LoginActivity.this, PrincipalDashboardActivity.class);
                break;
            case "teacher":
                intent = new Intent(LoginActivity.this, TeacherDashboardActivity.class);
                break;
            case "student":
                intent = new Intent(LoginActivity.this, StudentDashboardActivity.class);
                break;
            case "parent":
                intent = new Intent(LoginActivity.this, ParentDashboardActivity.class);
                break;
            case "administrator":
                intent = new Intent(LoginActivity.this, AdministratorDashboardActivity.class);
                break;
            default:
                Toast.makeText(this, "Unknown user role.", Toast.LENGTH_SHORT).show();
                return;
        }
        startActivity(intent);
        finish();
    }

    private void setLoading(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            loginButton.setVisibility(View.INVISIBLE); // Use INVISIBLE to keep layout space
        } else {
            progressBar.setVisibility(View.GONE);
            loginButton.setVisibility(View.VISIBLE);
        }
    }
}
