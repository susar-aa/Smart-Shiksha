package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.smartshiksha.Adapters.PaymentAdapter;
import com.example.smartshiksha.Models.Payment;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class ViewPaymentsActivity extends AppCompatActivity {

    private RecyclerView paymentsRecyclerView;
    private PaymentAdapter paymentAdapter;
    private List<Payment> paymentList;
    private TextView textViewEmpty;
    private RequestQueue requestQueue;
    private EditText editTextSearch;
    private Button buttonSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_payments);

        paymentsRecyclerView = findViewById(R.id.paymentsRecyclerView);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        editTextSearch = findViewById(R.id.editTextSearch);
        buttonSearch = findViewById(R.id.buttonSearch);
        requestQueue = Volley.newRequestQueue(this);

        setupRecyclerView();
        fetchPayments(null);

        buttonSearch.setOnClickListener(v -> {
            String searchQuery = editTextSearch.getText().toString().trim();
            fetchPayments(searchQuery);
        });
    }

    private void setupRecyclerView() {
        paymentList = new ArrayList<>();
        paymentAdapter = new PaymentAdapter(paymentList);
        paymentsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        paymentsRecyclerView.setAdapter(paymentAdapter);
    }

    private void fetchPayments(String searchQuery) {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_all_payments.php";
        if (searchQuery != null && !searchQuery.isEmpty()) {
            url += "?search=" + searchQuery;
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONArray data = response.getJSONArray("data");
                            paymentList.clear();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject paymentObj = data.getJSONObject(i);
                                Payment payment = new Payment(
                                        paymentObj.getString("student_name"),
                                        paymentObj.getString("month_year"),
                                        paymentObj.getDouble("amount"),
                                        paymentObj.getString("payment_date"),
                                        paymentObj.getString("status")
                                );
                                paymentList.add(payment);
                            }
                            paymentAdapter.notifyDataSetChanged();
                            textViewEmpty.setVisibility(paymentList.isEmpty() ? View.VISIBLE : View.GONE);
                        } else {
                            Toast.makeText(this, "No payments found.", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing payment data.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Error fetching payments.", Toast.LENGTH_SHORT).show());
        request.setShouldCache(false);
        requestQueue.add(request);
    }
}
