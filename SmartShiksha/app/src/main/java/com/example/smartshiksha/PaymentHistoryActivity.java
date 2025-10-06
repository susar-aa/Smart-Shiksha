package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.smartshiksha.Adapters.PaymentHistoryAdapter;
import com.example.smartshiksha.Models.PaymentHistory;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PaymentHistoryActivity extends AppCompatActivity {

    private static final String TAG = "PaymentHistoryActivity";
    private RecyclerView paymentHistoryRecyclerView;
    private PaymentHistoryAdapter paymentHistoryAdapter;
    private List<PaymentHistory> paymentHistoryList;
    private TextView textViewEmpty;
    private RequestQueue requestQueue;
    private int childId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_history);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        paymentHistoryRecyclerView = findViewById(R.id.paymentHistoryRecyclerView);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        requestQueue = Volley.newRequestQueue(this);

        SharedPreferences prefs = getSharedPreferences("SmartShikshaPrefs", MODE_PRIVATE);
        childId = prefs.getInt("child_id", -1);

        if (childId == -1) {
            Toast.makeText(this, "Child not assigned.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupRecyclerView();
        fetchPaymentHistory();
    }

    private void setupRecyclerView() {
        paymentHistoryList = new ArrayList<>();
        paymentHistoryAdapter = new PaymentHistoryAdapter(paymentHistoryList, this);
        paymentHistoryRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        paymentHistoryRecyclerView.setAdapter(paymentHistoryAdapter);
    }

    private void fetchPaymentHistory() {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_payment_history.php?student_id=" + childId;
        Log.d(TAG, "Fetching payment history from URL: " + url);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    Log.d(TAG, "API Response: " + response.toString());
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONArray data = response.getJSONArray("data");
                            paymentHistoryList.clear();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject paymentObj = data.getJSONObject(i);
                                PaymentHistory payment = new PaymentHistory(
                                        paymentObj.getInt("payment_id"),
                                        paymentObj.getString("title"),
                                        paymentObj.getDouble("amount"),
                                        paymentObj.getString("payment_date"),
                                        paymentObj.getString("status")
                                );
                                paymentHistoryList.add(payment);
                            }
                            paymentHistoryAdapter.notifyDataSetChanged();
                            textViewEmpty.setVisibility(paymentHistoryList.isEmpty() ? View.VISIBLE : View.GONE);
                        } else {
                            textViewEmpty.setVisibility(View.VISIBLE);
                            Toast.makeText(this, "No payment history found.", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "JSON parsing error: " + e.getMessage());
                        e.printStackTrace();
                    }
                },
                error -> {
                    Log.e(TAG, "Volley Error: " + error.toString());
                    Toast.makeText(this, "Error fetching payment history.", Toast.LENGTH_SHORT).show();
                });
        request.setShouldCache(false);
        requestQueue.add(request);
    }
}
