package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.prolificinteractive.materialcalendarview.CalendarDay;
import com.prolificinteractive.materialcalendarview.DayViewDecorator;
import com.prolificinteractive.materialcalendarview.DayViewFacade;
import com.prolificinteractive.materialcalendarview.MaterialCalendarView;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.threeten.bp.LocalDate;
import org.threeten.bp.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Objects;

public class ParentAttendanceActivity extends AppCompatActivity {

    private static final String TAG = "ParentAttendance"; // Added TAG for logging
    private MaterialCalendarView calendarView;
    private TextView textViewEmpty;
    private RequestQueue requestQueue;
    private int childId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parent_attendance); // Ensure this matches your XML file name

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }

        calendarView = findViewById(R.id.calendarView);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        requestQueue = Volley.newRequestQueue(this);

        // --- ADDED: Log to confirm if calendarView was found ---
        if (calendarView == null) {
            Log.e(TAG, "FATAL: MaterialCalendarView with ID 'calendarView' not found in layout.");
        }

        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        childId = prefs.getInt("child_id", -1);

        if (childId == -1) {
            Toast.makeText(this, "Session error: Child not assigned.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        fetchAttendanceReport();
    }

    private void fetchAttendanceReport() {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_student_attendance_report.php?student_id=" + childId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    Log.d(TAG, "API response received.");
                    // Check if the activity is still running before updating UI
                    if (isFinishing() || isDestroyed()) {
                        Log.w(TAG, "Activity is finishing, skipping UI update.");
                        return;
                    }

                    // --- FIXED: Add a direct null check for calendarView as a safeguard ---
                    if (calendarView == null) {
                        Log.e(TAG, "Cannot update UI because calendarView is null.");
                        return;
                    }

                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONArray data = response.getJSONArray("data");
                            if (data.length() == 0) {
                                textViewEmpty.setVisibility(View.VISIBLE);
                                findViewById(R.id.legendLayout).setVisibility(View.GONE);
                                return;
                            }

                            HashSet<CalendarDay> presentDays = new HashSet<>();
                            HashSet<CalendarDay> absentDays = new HashSet<>();
                            HashSet<CalendarDay> lateDays = new HashSet<>();

                            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

                            for (int i = 0; i < data.length(); i++) {
                                JSONObject recordObj = data.getJSONObject(i);
                                String dateStr = recordObj.getString("attendance_date");
                                String status = recordObj.getString("status");

                                LocalDate localDate = LocalDate.parse(dateStr, formatter);
                                CalendarDay day = CalendarDay.from(localDate);

                                switch (status) {
                                    case "Present":
                                        presentDays.add(day);
                                        break;
                                    case "Absent":
                                        absentDays.add(day);
                                        break;
                                    case "Late":
                                        lateDays.add(day);
                                        break;
                                }
                            }

                            // Use app's color resources for consistency
                            calendarView.addDecorator(new EventDecorator(ContextCompat.getColor(this, R.color.shiksha_success_green), presentDays));
                            calendarView.addDecorator(new EventDecorator(ContextCompat.getColor(this, R.color.red), absentDays));
                            calendarView.addDecorator(new EventDecorator(ContextCompat.getColor(this, R.color.shiksha_accent_orange), lateDays));

                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error fetching attendance.", Toast.LENGTH_SHORT).show());
        request.setShouldCache(false);
        requestQueue.add(request);
    }

    private static class EventDecorator implements DayViewDecorator {
        private final int color;
        private final HashSet<CalendarDay> dates;

        public EventDecorator(int color, HashSet<CalendarDay> dates) {
            this.color = color;
            this.dates = new HashSet<>(dates);
        }

        @Override
        public boolean shouldDecorate(CalendarDay day) {
            return dates.contains(day);
        }

        @Override
        public void decorate(DayViewFacade view) {
            view.addSpan(new com.prolificinteractive.materialcalendarview.spans.DotSpan(5, color));
        }
    }
}
