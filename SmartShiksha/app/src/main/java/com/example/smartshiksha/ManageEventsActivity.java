package com.example.smartshiksha;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.smartshiksha.Adapters.EventAdapter;
import com.example.smartshiksha.Models.Event;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ManageEventsActivity extends AppCompatActivity {

    private EditText editTextEventTitle, editTextEventDescription, editTextEventDate;
    private Button buttonAddEvent;
    private RecyclerView eventsRecyclerView;
    private TextView textViewEmpty;

    private RequestQueue requestQueue;
    private List<Event> eventList = new ArrayList<>();
    private EventAdapter eventAdapter;
    private int teacherId;
    private int teacherClassId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_events);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }

        editTextEventTitle = findViewById(R.id.editTextEventTitle);
        editTextEventDescription = findViewById(R.id.editTextEventDescription);
        editTextEventDate = findViewById(R.id.editTextEventDate);
        buttonAddEvent = findViewById(R.id.buttonAddEvent);
        eventsRecyclerView = findViewById(R.id.eventsRecyclerView);
        textViewEmpty = findViewById(R.id.textViewEmpty);

        requestQueue = Volley.newRequestQueue(this);

        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        teacherId = prefs.getInt("user_id", -1);
        teacherClassId = prefs.getInt("class_id", -1);

        if (teacherId == -1 || teacherClassId == -1) {
            Toast.makeText(this, "Session error or no class assigned.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        setupRecyclerView();
        fetchEventsForClass();

        editTextEventDate.setOnClickListener(v -> showDatePickerDialog(editTextEventDate));
        buttonAddEvent.setOnClickListener(v -> addEvent());
    }

    private void setupRecyclerView() {
        eventAdapter = new EventAdapter(eventList, new EventAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(Event event) {
                showEditDialog(event);
            }

            @Override
            public void onDeleteClick(Event event) {
                new AlertDialog.Builder(ManageEventsActivity.this)
                        .setTitle("Delete Event")
                        .setMessage("Are you sure you want to delete this event?")
                        .setPositiveButton("Delete", (dialog, which) -> deleteEvent(event.getEventId()))
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });
        eventsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        eventsRecyclerView.setNestedScrollingEnabled(false);
        eventsRecyclerView.setAdapter(eventAdapter);
    }

    private void fetchEventsForClass() {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_events.php?class_id=" + teacherClassId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONArray data = response.getJSONArray("data");
                            eventList.clear();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject eventObj = data.getJSONObject(i);
                                eventList.add(new Event(
                                        eventObj.getInt("event_id"),
                                        eventObj.getString("event_title"),
                                        eventObj.getString("event_description"),
                                        eventObj.getString("event_date"),
                                        eventObj.getString("class_name")
                                ));
                            }
                            eventAdapter.notifyDataSetChanged();
                            textViewEmpty.setVisibility(eventList.isEmpty() ? View.VISIBLE : View.GONE);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error fetching events.", Toast.LENGTH_SHORT).show());
        request.setShouldCache(false);
        requestQueue.add(request);
    }

    private void addEvent() {
        String title = editTextEventTitle.getText().toString().trim();
        String description = editTextEventDescription.getText().toString().trim();
        String date = editTextEventDate.getText().toString().trim();

        if (title.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Event title and date are required.", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/add_event.php";
        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        Toast.makeText(this, jsonResponse.getString("message"), Toast.LENGTH_SHORT).show();
                        if ("success".equals(jsonResponse.getString("status"))) {
                            fetchEventsForClass();
                            editTextEventTitle.setText("");
                            editTextEventDescription.setText("");
                            editTextEventDate.setText("");
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error adding event.", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("event_title", title);
                params.put("event_description", description);
                params.put("event_date", date);
                params.put("class_id", String.valueOf(teacherClassId));
                params.put("created_by", String.valueOf(teacherId));
                return params;
            }
        };
        requestQueue.add(request);
    }

    private void showEditDialog(Event event) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_edit_event, null);
        builder.setView(dialogView);

        final EditText etTitle = dialogView.findViewById(R.id.editTextEditEventTitle);
        final EditText etDescription = dialogView.findViewById(R.id.editTextEditEventDescription);
        final EditText etDate = dialogView.findViewById(R.id.editTextEditEventDate);

        etTitle.setText(event.getEventTitle());
        etDescription.setText(event.getEventDescription());
        etDate.setText(event.getEventDate());

        etDate.setOnClickListener(v -> showDatePickerDialog(etDate));

        builder.setTitle("Edit Event");
        builder.setPositiveButton("Save", (dialog, which) -> {
            String newTitle = etTitle.getText().toString().trim();
            String newDescription = etDescription.getText().toString().trim();
            String newDate = etDate.getText().toString().trim();
            updateEvent(event.getEventId(), newTitle, newDescription, newDate);
        });
        builder.setNegativeButton("Cancel", null);
        builder.create().show();
    }

    private void updateEvent(int eventId, String title, String description, String date) {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/update_event.php";
        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        Toast.makeText(this, jsonResponse.getString("message"), Toast.LENGTH_SHORT).show();
                        if ("success".equals(jsonResponse.getString("status"))) {
                            fetchEventsForClass();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error updating event.", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("event_id", String.valueOf(eventId));
                params.put("event_title", title);
                params.put("event_description", description);
                params.put("event_date", date);
                params.put("teacher_id", String.valueOf(teacherId));
                return params;
            }
        };
        requestQueue.add(request);
    }

    private void deleteEvent(int eventId) {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/delete_event.php";
        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        Toast.makeText(this, jsonResponse.getString("message"), Toast.LENGTH_SHORT).show();
                        if ("success".equals(jsonResponse.getString("status"))) {
                            fetchEventsForClass();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error deleting event.", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("event_id", String.valueOf(eventId));
                params.put("teacher_id", String.valueOf(teacherId));
                return params;
            }
        };
        requestQueue.add(request);
    }

    private void showDatePickerDialog(EditText dateField) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    String selectedDate = String.format("%d-%02d-%02d", year, month + 1, dayOfMonth);
                    dateField.setText(selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }
}
