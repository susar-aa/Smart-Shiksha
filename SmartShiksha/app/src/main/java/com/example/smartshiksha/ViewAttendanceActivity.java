package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.OvalShape;
import android.os.Bundle;
import android.text.style.ForegroundColorSpan;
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

public class ViewAttendanceActivity extends AppCompatActivity {

    private MaterialCalendarView calendarView;
    private TextView textViewEmpty;
    private RequestQueue requestQueue;
    private int studentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_attendance);

        calendarView = findViewById(R.id.calendarView);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        requestQueue = Volley.newRequestQueue(this);

        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        studentId = prefs.getInt("user_id", -1);

        if (studentId == -1) {
            Toast.makeText(this, "Session error.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        fetchAttendanceReport();
    }

    private void fetchAttendanceReport() {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_student_attendance_report.php?student_id=" + studentId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONArray data = response.getJSONArray("data");
                            if (data.length() == 0) {
                                textViewEmpty.setVisibility(View.VISIBLE);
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

                            calendarView.addDecorator(new EventDecorator(Color.GREEN, presentDays));
                            calendarView.addDecorator(new EventDecorator(Color.RED, absentDays));
                            calendarView.addDecorator(new EventDecorator(Color.parseColor("#FFC107"), lateDays));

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
            this.dates = dates;
        }

        @Override
        public boolean shouldDecorate(CalendarDay day) {
            return dates.contains(day);
        }

        @Override
        public void decorate(DayViewFacade view) {
            // Corrected to draw a circular colored background
            Drawable circleDrawable = createCircleDrawable(color);
            view.setBackgroundDrawable(circleDrawable);
        }

        private Drawable createCircleDrawable(int color) {
            ShapeDrawable drawable = new ShapeDrawable(new OvalShape());
            drawable.getPaint().setColor(color);
            // Adjust the size of the circle
            drawable.setIntrinsicHeight(40);
            drawable.setIntrinsicWidth(40);
            return drawable;
        }
    }
}
