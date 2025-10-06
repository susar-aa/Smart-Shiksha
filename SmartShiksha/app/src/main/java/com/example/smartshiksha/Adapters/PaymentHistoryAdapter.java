package com.example.smartshiksha.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartshiksha.Models.PaymentHistory;
import com.example.smartshiksha.R;
import java.util.List;
import java.util.Locale;

public class PaymentHistoryAdapter extends RecyclerView.Adapter<PaymentHistoryAdapter.PaymentViewHolder> {

    private List<PaymentHistory> paymentList;
    private Context context;

    public PaymentHistoryAdapter(List<PaymentHistory> paymentList, Context context) {
        this.paymentList = paymentList;
        this.context = context;
    }

    @NonNull
    @Override
    public PaymentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_payment_history, parent, false);
        return new PaymentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PaymentViewHolder holder, int position) {
        PaymentHistory payment = paymentList.get(position);

        holder.textViewTitle.setText(payment.getTitle());
        holder.textViewAmount.setText(String.format(Locale.getDefault(), "$%.2f", payment.getAmount()));
        holder.textViewDate.setText(payment.getPaymentDate());
        holder.textViewStatus.setText(payment.getStatus().toUpperCase());

        // Set status color based on the status text
        if ("completed".equalsIgnoreCase(payment.getStatus()) || "paid".equalsIgnoreCase(payment.getStatus())) {
            holder.textViewStatus.setBackground(ContextCompat.getDrawable(context, R.drawable.bg_status_paid));
        } else {
            holder.textViewStatus.setBackground(ContextCompat.getDrawable(context, R.drawable.bg_status_pending));
        }
    }

    @Override
    public int getItemCount() {
        return paymentList.size();
    }

    public static class PaymentViewHolder extends RecyclerView.ViewHolder {
        TextView textViewTitle, textViewAmount, textViewDate, textViewStatus;

        public PaymentViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewTitle = itemView.findViewById(R.id.textViewPaymentTitle);
            textViewAmount = itemView.findViewById(R.id.textViewPaymentAmount);
            textViewDate = itemView.findViewById(R.id.textViewPaymentDate);
            textViewStatus = itemView.findViewById(R.id.textViewPaymentStatus);
        }
    }
}