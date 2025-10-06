package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.smartshiksha.Adapters.FeesListAdapter;
import com.example.smartshiksha.Models.Fee;
import com.example.smartshiksha.Models.SchoolClass;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class ViewFeesActivity extends AppCompatActivity {

    private RecyclerView feesRecyclerView;
    private FeesListAdapter feesListAdapter;
    private List<Fee> feeList = new ArrayList<>();
    private TextView textViewEmpty;
    private Spinner spinnerClass;
    private RequestQueue requestQueue;

    private List<String> classNames = new ArrayList<>();
    private List<Integer> classIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_fees);

        feesRecyclerView = findViewById(R.id.feesRecyclerView);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        spinnerClass = findViewById(R.id.spinnerClass);
        requestQueue = Volley.newRequestQueue(this);

        if (feesRecyclerView != null && spinnerClass != null) {
            setupRecyclerView();
            fetchClasses();

            spinnerClass.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    int selectedClassId = classIds.get(position);
                    fetchFees(selectedClassId);
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                    // Do nothing
                }
            });
        } else {
            Toast.makeText(this, "Layout Error: A required view was not found.", Toast.LENGTH_LONG).show();
            // Optional: You could finish the activity here if the UI is non-functional without these views.
        }
    }

    private void setupRecyclerView() {
        feesListAdapter = new FeesListAdapter(feeList);
        feesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        feesRecyclerView.setAdapter(feesListAdapter);
    }

    private void fetchClasses() {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_classes.php";

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONArray classesArray = response.getJSONArray("data");
                            classNames.clear();
                            classIds.clear();
                            // Add an "All Classes" option
                            classNames.add("All Classes");
                            classIds.add(0); // Use 0 as a special ID for "All"
                            for (int i = 0; i < classesArray.length(); i++) {
                                JSONObject classObj = classesArray.getJSONObject(i);
                                classIds.add(classObj.getInt("class_id"));
                                classNames.add(classObj.getString("class_name"));
                            }
                            ArrayAdapter<String> classAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, classNames);
                            classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            spinnerClass.setAdapter(classAdapter);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing classes.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Failed to load classes.", Toast.LENGTH_SHORT).show());
        requestQueue.add(request);
    }

    private void fetchFees(int classId) {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_fees_list.php";
        if (classId > 0) {
            url += "?class_id=" + classId;
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONArray data = response.getJSONArray("data");
                            feeList.clear();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject feeObj = data.getJSONObject(i);
                                Fee fee = new Fee(
                                        feeObj.getInt("fee_id"),
                                        feeObj.getString("title"),
                                        "N/A", // This is no longer in the fees table directly
                                        feeObj.getDouble("amount")
                                );
                                feeList.add(fee);
                            }
                            feesListAdapter.notifyDataSetChanged();
                            textViewEmpty.setVisibility(feeList.isEmpty() ? View.VISIBLE : View.GONE);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing fee data.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Error fetching fees.", Toast.LENGTH_SHORT).show());
        requestQueue.add(request);
    }
}
