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
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.smartshiksha.Adapters.FeeAdapter;
import com.example.smartshiksha.Models.Fee;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import com.stripe.android.paymentsheet.PaymentSheet;
import com.stripe.android.paymentsheet.PaymentSheetResult;
import com.stripe.android.PaymentConfiguration;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import androidx.appcompat.app.AlertDialog;
import android.view.LayoutInflater;

public class ParentPaymentActivity extends AppCompatActivity implements FeeAdapter.OnPayButtonClickListener {

    private static final String TAG = "ParentPaymentActivity";
    private RecyclerView feesRecyclerView;
    private FeeAdapter feeAdapter;
    private List<Fee> feeList;
    private TextView textViewEmpty;
    private RequestQueue requestQueue;
    private int childId;

    private PaymentSheet paymentSheet;
    private String paymentIntentClientSecret;
    private Fee currentFee;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parent_payment);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        PaymentConfiguration.init(getApplicationContext(), getString(R.string.stripe_publishable_key));

        feesRecyclerView = findViewById(R.id.feesRecyclerView);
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
        fetchPendingFees();

        paymentSheet = new PaymentSheet(this, this::onPaymentSheetResult);
    }

    private void setupRecyclerView() {
        feeList = new ArrayList<>();
        feeAdapter = new FeeAdapter(feeList, this);
        feesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        feesRecyclerView.setAdapter(feeAdapter);
    }

    private void fetchPendingFees() {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/get_pending_fees.php?student_id=" + childId;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    Log.d(TAG, "API Response: " + response.toString());
                    try {
                        if ("success".equals(response.getString("status"))) {
                            JSONArray data = response.getJSONArray("data");
                            feeList.clear();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject feeObj = data.getJSONObject(i);
                                Fee fee = new Fee(
                                        feeObj.getInt("fee_id"),
                                        feeObj.getString("title"),
                                        "N/A",
                                        feeObj.getDouble("amount")
                                );
                                feeList.add(fee);
                            }
                            feeAdapter.notifyDataSetChanged();
                            textViewEmpty.setVisibility(feeList.isEmpty() ? View.VISIBLE : View.GONE);
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "JSON parsing error: " + e.getMessage());
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing fee data.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e(TAG, "Volley Error fetching fees: " + error.toString());
                    Toast.makeText(this, "Error fetching pending fees.", Toast.LENGTH_SHORT).show();
                });
        requestQueue.add(request);
    }

    @Override
    public void onPayClick(Fee fee) {
        Toast.makeText(this, "Processing payment for " + fee.getTitle(), Toast.LENGTH_SHORT).show();
        currentFee = fee;
        fetchPaymentIntent(fee.getAmount(), fee.getFeeId());
    }

    private void fetchPaymentIntent(double amount, int feeId) {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/create_payment_intent.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        if ("success".equals(jsonResponse.getString("status"))) {
                            paymentIntentClientSecret = jsonResponse.getString("paymentIntent");
                            presentPaymentSheet();
                        } else {
                            Toast.makeText(this, "Error creating payment intent.", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error setting up payment.", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("student_id", String.valueOf(childId));
                params.put("fee_id", String.valueOf(feeId));
                params.put("amount", String.valueOf(amount));
                return params;
            }
        };
        requestQueue.add(request);
    }

    private void presentPaymentSheet() {
        PaymentSheet.Configuration configuration = new PaymentSheet.Configuration.Builder("SmartShiksha")
                .allowsDelayedPaymentMethods(true)
                .build();

        paymentSheet.presentWithPaymentIntent(paymentIntentClientSecret, configuration);
    }

    private void onPaymentSheetResult(PaymentSheetResult paymentSheetResult) {
        if (paymentSheetResult instanceof PaymentSheetResult.Canceled) {
            Toast.makeText(this, "Payment was canceled.", Toast.LENGTH_SHORT).show();
        } else if (paymentSheetResult instanceof PaymentSheetResult.Failed) {
            PaymentSheetResult.Failed failedResult = (PaymentSheetResult.Failed) paymentSheetResult;
            Toast.makeText(this, "Payment failed: " + failedResult.getError().getMessage(), Toast.LENGTH_SHORT).show();
        } else if (paymentSheetResult instanceof PaymentSheetResult.Completed) {
            recordPayment(currentFee);
        }
    }

    private void recordPayment(Fee fee) {
        String url = "https://lionsgoldencircle.com/SmartShiksha/Api/add_payment.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        Toast.makeText(this, jsonResponse.getString("message"), Toast.LENGTH_SHORT).show();
                        if ("success".equals(jsonResponse.getString("status"))) {
                            fetchPendingFees();
                            showReceiptDialog(fee);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error recording payment.", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("student_id", String.valueOf(childId));
                params.put("fee_id", String.valueOf(fee.getFeeId()));
                params.put("amount", String.valueOf(fee.getAmount()));
                params.put("title", fee.getTitle());
                params.put("transaction_id", paymentIntentClientSecret);
                return params;
            }
        };
        requestQueue.add(request);
    }

    private void showReceiptDialog(Fee fee) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_receipt, null);
        builder.setView(dialogView);

        TextView tvTitle = dialogView.findViewById(R.id.textViewReceiptTitle);
        TextView tvAmount = dialogView.findViewById(R.id.textViewReceiptAmount);
        TextView tvDate = dialogView.findViewById(R.id.textViewReceiptDate);

        tvTitle.setText(fee.getTitle());
        tvAmount.setText("Rs: " + String.format("%.2f", fee.getAmount()));
        tvDate.setText("Paid on: " + java.time.LocalDate.now().toString());

        builder.setPositiveButton("Close", null);
        AlertDialog dialog = builder.create();
        dialog.show();
    }
}
