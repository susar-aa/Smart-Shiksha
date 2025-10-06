package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONException;
import org.json.JSONObject;

public class ResetPasswordActivity extends AppCompatActivity {

    private TextInputEditText editTextToken, editTextNewPassword, editTextConfirmPassword;
    private Button resetPasswordButton;
    private ProgressBar progressBar;
    private RequestQueue requestQueue;

    private static final String RESET_PASSWORD_URL = "https://lionsgoldencircle.com/SmartShiksha/Api/reset_password.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        editTextToken = findViewById(R.id.editTextToken);
        editTextNewPassword = findViewById(R.id.editTextNewPassword);
        editTextConfirmPassword = findViewById(R.id.editTextConfirmPassword);
        resetPasswordButton = findViewById(R.id.resetPasswordButton);
        progressBar = findViewById(R.id.progressBar);

        requestQueue = Volley.newRequestQueue(this);

        // Check if a token was passed from the previous activity
        if (getIntent().hasExtra("RESET_TOKEN")) {
            String token = getIntent().getStringExtra("RESET_TOKEN");
            editTextToken.setText(token);
        }

        resetPasswordButton.setOnClickListener(v -> {
            if (validateInput()) {
                String token = editTextToken.getText().toString().trim();
                String newPassword = editTextNewPassword.getText().toString().trim();
                performPasswordReset(token, newPassword);
            }
        });
    }

    private boolean validateInput() {
        String token = editTextToken.getText().toString().trim();
        String newPassword = editTextNewPassword.getText().toString().trim();
        String confirmPassword = editTextConfirmPassword.getText().toString().trim();

        if (token.isEmpty()) {
            editTextToken.setError("Token is required");
            editTextToken.requestFocus();
            return false;
        }
        if (newPassword.length() < 6) {
            editTextNewPassword.setError("Password must be at least 6 characters");
            editTextNewPassword.requestFocus();
            return false;
        }
        if (!newPassword.equals(confirmPassword)) {
            editTextConfirmPassword.setError("Passwords do not match");
            editTextConfirmPassword.requestFocus();
            return false;
        }
        return true;
    }

    private void performPasswordReset(String token, String newPassword) {
        setLoading(true);

        JSONObject requestBody = new JSONObject();
        try {
            requestBody.put("token", token);
            requestBody.put("new_password", newPassword);
        } catch (JSONException e) {
            e.printStackTrace();
            setLoading(false);
            return;
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, RESET_PASSWORD_URL, requestBody,
                response -> {
                    setLoading(false);
                    try {
                        String status = response.getString("status");
                        String message = response.getString("message");
                        Toast.makeText(ResetPasswordActivity.this, message, Toast.LENGTH_LONG).show();

                        if ("success".equals(status)) {
                            // Navigate back to the login screen
                            Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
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
                    Toast.makeText(ResetPasswordActivity.this, "Request failed. Check connection.", Toast.LENGTH_LONG).show();
                });

        requestQueue.add(jsonObjectRequest);
    }

    private void setLoading(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            resetPasswordButton.setVisibility(View.GONE);
        } else {
            progressBar.setVisibility(View.GONE);
            resetPasswordButton.setVisibility(View.VISIBLE);
        }
    }
}
