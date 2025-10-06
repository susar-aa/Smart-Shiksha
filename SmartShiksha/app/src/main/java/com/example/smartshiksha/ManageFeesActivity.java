package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.smartshiksha.Models.SchoolClass;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ManageFeesActivity extends AppCompatActivity {

    private static final String TAG = "ManageFeesActivity";
    private Spinner spinnerClass;
    private EditText editTextFeeAmount, editTextFeeTitle;
    private Button buttonSaveFee;
    private RequestQueue requestQueue;

    private List<String> classNames = new ArrayList<>();
    private List<Integer> classIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_fees);

        spinnerClass = findViewById(R.id.spinnerClass);
        editTextFeeAmount = findViewById(R.id.editTextFeeAmount);
        editTextFeeTitle = findViewById(R.id.editTextFeeTitle);
        buttonSaveFee = findViewById(R.id.buttonSaveFee);

        requestQueue = Volley.newRequestQueue(this);

        fetchClasses();

        buttonSaveFee.setOnClickListener(v -> saveFee());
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
                        Log.e(TAG, "Error parsing classes: " + e.getMessage());
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing classes.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e(TAG, "Volley Error fetching classes: " + error.toString());
                    Toast.makeText(this, "Failed to load classes.", Toast.LENGTH_SHORT).show();
                });
        requestQueue.add(request);
    }

    private void saveFee() {
        int selectedClassIndex = spinnerClass.getSelectedItemPosition();
        if (selectedClassIndex == Spinner.INVALID_POSITION) {
            Toast.makeText(this, "Please select a class.", Toast.LENGTH_SHORT).show();
            return;
        }

        int classId = classIds.get(selectedClassIndex);
        String amountStr = editTextFeeAmount.getText().toString().trim();
        String titleStr = editTextFeeTitle.getText().toString().trim();

        if (amountStr.isEmpty() || titleStr.isEmpty()) {
            Toast.makeText(this, "Please enter a fee amount and title.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Log the data being sent to the server
        Log.d(TAG, "Attempting to save fee with parameters:");
        Log.d(TAG, "  class_id: " + classId);
        Log.d(TAG, "  amount: " + amountStr);
        Log.d(TAG, "  title: " + titleStr);

        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/add_or_update_fee.php";
        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        Log.d(TAG, "Server Response: " + response);
                        Toast.makeText(this, jsonResponse.getString("message"), Toast.LENGTH_SHORT).show();
                    } catch (JSONException e) {
                        Log.e(TAG, "JSON parsing error: " + e.getMessage());
                        e.printStackTrace();
                        Toast.makeText(this, "Error processing server response.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e(TAG, "Volley error during fee save: " + error.toString());
                    Toast.makeText(this, "Error saving fee.", Toast.LENGTH_SHORT).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("class_id", String.valueOf(classId));
                params.put("amount", amountStr);
                params.put("title", titleStr);
                return params;
            }
        };
        requestQueue.add(request);
    }
}
