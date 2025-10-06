package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class PredictionActivity extends AppCompatActivity {

    private TextView textViewStudentName, textViewProbability, textViewPredictionResult;
    private ProgressBar progressBarPrediction;
    private RequestQueue requestQueue;
    private int studentId;
    private static final String TAG = "PredictionActivity";

    // --- IMPORTANT ---
    // This IP address has been updated to match your computer's local IP.
    // Your phone must be on the same Wi-Fi network for this to work.
    private static final String PREDICTION_API_URL = "http://192.168.1.18:5000/predict";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_prediction);

        textViewStudentName = findViewById(R.id.textViewStudentName);
        textViewProbability = findViewById(R.id.textViewProbability);
        textViewPredictionResult = findViewById(R.id.textViewPredictionResult);
        progressBarPrediction = findViewById(R.id.progressBarPrediction);

        requestQueue = Volley.newRequestQueue(this);
        studentId = getIntent().getIntExtra("student_id", -1);

        if (studentId == -1) {
            Toast.makeText(this, "Student ID not found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        String studentName = prefs.getString("name", "Student");
        textViewStudentName.setText("For: " + studentName);

        // Start the prediction process
        fetchStudentDataForPrediction();
    }

    private void fetchStudentDataForPrediction() {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_student_data_for_ml.php?student_id=" + studentId;
        Log.d(TAG, "Fetching student data from: " + url);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONObject studentData = response.getJSONObject("data");
                            // Once we have the data, send it to the ML model for prediction
                            getPredictionFromModel(studentData);
                        } else {
                            Toast.makeText(this, "Could not fetch student data for prediction.", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing student data JSON", e);
                    }
                },
                error -> {
                    Log.e(TAG, "Error fetching student data", error);
                    Toast.makeText(this, "Failed to get student data.", Toast.LENGTH_SHORT).show();
                });
        requestQueue.add(request);
    }

    private void getPredictionFromModel(JSONObject studentData) {
        Log.d(TAG, "Sending data to prediction API: " + studentData.toString());

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, PREDICTION_API_URL, studentData,
                response -> {
                    try {
                        String result = response.getString("prediction");
                        double probability = response.getDouble("probability");
                        displayPrediction(result, probability);
                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing prediction response", e);
                    }
                },
                error -> {
                    Log.e(TAG, "Error getting prediction from model", error);
                    Toast.makeText(this, "Failed to get prediction from the model.", Toast.LENGTH_LONG).show();
                });
        requestQueue.add(request);
    }

    private void displayPrediction(String result, double probability) {
        int probabilityPercent = (int) probability;

        textViewProbability.setText(probabilityPercent + "%");
        textViewPredictionResult.setText(result);
        progressBarPrediction.setProgress(probabilityPercent);

        if ("Pass".equalsIgnoreCase(result)) {
            textViewPredictionResult.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        } else {
            textViewPredictionResult.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        }
    }
}
