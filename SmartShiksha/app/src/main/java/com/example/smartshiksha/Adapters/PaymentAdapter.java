package com.example.smartshiksha.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartshiksha.R;
import com.example.smartshiksha.Models.Payment;

import java.util.List;

public class PaymentAdapter extends RecyclerView.Adapter<PaymentAdapter.PaymentViewHolder> {

    private List<Payment> paymentList;

    public PaymentAdapter(List<Payment> paymentList) {
        this.paymentList = paymentList;
    }

    @NonNull
    @Override
    public PaymentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_payment, parent, false);
        return new PaymentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PaymentViewHolder holder, int position) {
        Payment payment = paymentList.get(position);
        holder.textViewStudentName.setText(payment.getStudentName());
        holder.textViewMonth.setText("Month: " + payment.getMonthYear());
        holder.textViewAmount.setText("Amount: Rs: " + String.format("%.2f", payment.getAmount()));
        holder.textViewPaymentDate.setText("Date: " + payment.getPaymentDate());
        holder.textViewStatus.setText("Status: " + payment.getStatus());
    }

    @Override
    public int getItemCount() {
        return paymentList.size();
    }

    public static class PaymentViewHolder extends RecyclerView.ViewHolder {
        public TextView textViewStudentName, textViewMonth, textViewAmount, textViewPaymentDate, textViewStatus;

        public PaymentViewHolder(View itemView) {
            super(itemView);
            textViewStudentName = itemView.findViewById(R.id.textViewStudentName);
            textViewMonth = itemView.findViewById(R.id.textViewMonth);
            textViewAmount = itemView.findViewById(R.id.textViewAmount);
            textViewPaymentDate = itemView.findViewById(R.id.textViewPaymentDate);
            textViewStatus = itemView.findViewById(R.id.textViewStatus);
        }
    }
}
