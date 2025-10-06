package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Objects;

public class ReportActivity extends AppCompatActivity {

    private TextView textViewStudentName, textViewClassName, textViewAttendancePercentage, textViewMarksStats;
    private PieChart pieChartAttendance;
    private BarChart barChartMarks;
    private RequestQueue requestQueue;
    private int studentId;
    private static final String TAG = "ReportActivity";

    // --- Views for Prediction ---
    private CardView cardViewPrediction;
    private TextView textViewProbability, textViewPredictionResult;
    private ProgressBar progressBarPrediction;

    // --- Prediction API URL ---
    // Make sure your computer's IP address is correct and your phone is on the same Wi-Fi
    private static final String PREDICTION_API_URL = "http://192.168.1.18:5000/predict";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);
        Log.d(TAG, "onCreate: Activity started.");

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }

        // Initialize views
        textViewStudentName = findViewById(R.id.textViewStudentName);
        textViewClassName = findViewById(R.id.textViewClassName);
        textViewAttendancePercentage = findViewById(R.id.textViewAttendancePercentage);
        textViewMarksStats = findViewById(R.id.textViewMarksStats);
        pieChartAttendance = findViewById(R.id.pieChartAttendance);
        barChartMarks = findViewById(R.id.barChartMarks);

        // --- Initialize Prediction Views ---
        cardViewPrediction = findViewById(R.id.cardViewPrediction);
        textViewProbability = findViewById(R.id.textViewProbability);
        textViewPredictionResult = findViewById(R.id.textViewPredictionResult);
        progressBarPrediction = findViewById(R.id.progressBarPrediction);

        requestQueue = Volley.newRequestQueue(this);
        studentId = getIntent().getIntExtra("student_id", -1);
        Log.d(TAG, "onCreate: Received student_id: " + studentId);

        if (studentId == -1) {
            Toast.makeText(this, "Student ID not found.", Toast.LENGTH_LONG).show();
            Log.e(TAG, "onCreate: student_id is -1. Finishing activity.");
            finish();
            return;
        }

        fetchReportData();
        fetchStudentDataForPrediction();
    }

    private void fetchReportData() {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_student_report.php?student_id=" + studentId;
        Log.d(TAG, "fetchReportData: Fetching report from URL: " + url);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    Log.d(TAG, "fetchReportData: API Response Received: " + response.toString());
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONObject data = response.getJSONObject("data");
                            populateUI(data);
                        } else {
                            String message = response.optString("message", "An unknown error occurred.");
                            Log.w(TAG, "fetchReportData: API returned failure status: " + message);
                            Toast.makeText(this, "Failed to load report: " + message, Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "fetchReportData: JSON parsing error", e);
                        Toast.makeText(this, "Error parsing report data.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e(TAG, "fetchReportData: Volley error", error);
                    Toast.makeText(this, "Failed to load report.", Toast.LENGTH_SHORT).show();
                });
        requestQueue.add(request);
    }

    private void populateUI(JSONObject data) throws JSONException {
        Log.d(TAG, "populateUI: Populating UI with data.");
        // Student Info
        JSONObject studentInfo = data.getJSONObject("student_info");
        Log.d(TAG, "populateUI: Student Info: " + studentInfo.toString());
        textViewStudentName.setText(studentInfo.getString("full_name") + "'s Report");
        textViewClassName.setText("Class: " + studentInfo.getString("class_name"));

        // Attendance Summary
        JSONObject attendanceSummary = data.getJSONObject("attendance_summary");
        Log.d(TAG, "populateUI: Attendance Summary: " + attendanceSummary.toString());
        setupAttendanceChart(attendanceSummary);
        textViewAttendancePercentage.setText(String.format("Overall: %.2f%%", attendanceSummary.getDouble("attendance_percentage")));

        // Marks Summary
        JSONObject marksSummary = data.getJSONObject("marks_summary");
        JSONArray marksBySubject = data.getJSONArray("marks_by_subject");
        Log.d(TAG, "populateUI: Marks Summary: " + marksSummary.toString());
        Log.d(TAG, "populateUI: Marks by Subject: " + marksBySubject.toString());
        setupMarksChart(marksBySubject);
        textViewMarksStats.setText(String.format("Avg: %.2f | High: %s | Low: %s",
                marksSummary.getDouble("average_score"),
                marksSummary.optString("highest_score", "N/A"),
                marksSummary.optString("lowest_score", "N/A")));
    }

    private void setupAttendanceChart(JSONObject summary) throws JSONException {
        // ... (this method remains unchanged)
    }

    private void setupMarksChart(JSONArray marksData) throws JSONException {
        // ... (this method remains unchanged)
    }

    // --- METHODS FOR PREDICTION ---
    private void fetchStudentDataForPrediction() {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_student_data_for_ml.php?student_id=" + studentId;
        Log.d(TAG, "Fetching student data for ML from: " + url);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONObject studentData = response.getJSONObject("data");
                            getPredictionFromModel(studentData);
                        } else {
                            Log.w(TAG, "API returned error for ML data: " + response.optString("message"));
                            cardViewPrediction.setVisibility(View.GONE);
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing student data JSON for ML", e);
                        cardViewPrediction.setVisibility(View.GONE);
                    }
                },
                error -> {
                    Log.e(TAG, "Error fetching student data for ML", error);
                    cardViewPrediction.setVisibility(View.GONE);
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
                        cardViewPrediction.setVisibility(View.VISIBLE);
                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing prediction response", e);
                        cardViewPrediction.setVisibility(View.GONE);
                    }
                },
                error -> {
                    Log.e(TAG, "Error getting prediction from model", error);
                    Toast.makeText(this, "Could not connect to prediction model.", Toast.LENGTH_LONG).show();
                    cardViewPrediction.setVisibility(View.GONE);
                });
        requestQueue.add(request);
    }

    private void displayPrediction(String result, double probability) {
        int probabilityPercent = (int) probability;

        textViewProbability.setText(probabilityPercent + "%");
        textViewPredictionResult.setText(result);
        progressBarPrediction.setProgress(probabilityPercent);

        if ("Pass".equalsIgnoreCase(result)) {
            textViewPredictionResult.setTextColor(ContextCompat.getColor(this, R.color.shiksha_success_green));
        } else {
            textViewPredictionResult.setTextColor(ContextCompat.getColor(this, R.color.red));
        }
    }
}
