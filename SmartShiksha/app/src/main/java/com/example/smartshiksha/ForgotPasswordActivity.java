package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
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

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputEditText editTextEmail;
    private Button sendResetLinkButton;
    private ProgressBar progressBar;
    private TextView textViewBackToLogin;
    private RequestQueue requestQueue;

    private static final String FORGOT_PASSWORD_URL = "https://lionsgoldencircle.com/SmartShiksha/Api/forgot_password.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        editTextEmail = findViewById(R.id.editTextEmail);
        sendResetLinkButton = findViewById(R.id.sendResetLinkButton);
        progressBar = findViewById(R.id.progressBar);
        textViewBackToLogin = findViewById(R.id.textViewBackToLogin);

        requestQueue = Volley.newRequestQueue(this);

        sendResetLinkButton.setOnClickListener(v -> {
            String email = editTextEmail.getText().toString().trim();
            if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                editTextEmail.setError("Please enter a valid email");
                editTextEmail.requestFocus();
            } else {
                sendResetRequest(email);
            }
        });

        textViewBackToLogin.setOnClickListener(v -> finish());
    }

    private void sendResetRequest(String email) {
        setLoading(true);

        JSONObject requestBody = new JSONObject();
        try {
            requestBody.put("email", email);
        } catch (JSONException e) {
            e.printStackTrace();
            setLoading(false);
            return;
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, FORGOT_PASSWORD_URL, requestBody,
                response -> {
                    setLoading(false);
                    try {
                        String message = response.getString("message");
                        Toast.makeText(ForgotPasswordActivity.this, message, Toast.LENGTH_LONG).show();

                        // For testing, we retrieve the token from the response and navigate
                        String token = response.optString("token");
                        if (!token.isEmpty()) {
                            // Navigate to ResetPasswordActivity and pass the token
                            Intent intent = new Intent(ForgotPasswordActivity.this, ResetPasswordActivity.class);
                            intent.putExtra("RESET_TOKEN", token);
                            startActivity(intent);
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(ForgotPasswordActivity.this, "Error parsing response.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    setLoading(false);
                    Toast.makeText(ForgotPasswordActivity.this, "Request failed. Check connection.", Toast.LENGTH_LONG).show();
                });

        requestQueue.add(jsonObjectRequest);
    }

    private void setLoading(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            sendResetLinkButton.setVisibility(View.GONE);
        } else {
            progressBar.setVisibility(View.GONE);
            sendResetLinkButton.setVisibility(View.VISIBLE);
        }
    }
}
