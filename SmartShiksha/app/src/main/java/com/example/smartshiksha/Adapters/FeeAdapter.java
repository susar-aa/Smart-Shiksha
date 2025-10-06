package com.example.smartshiksha.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartshiksha.R;
import com.example.smartshiksha.Models.Fee;

import java.util.List;

public class FeeAdapter extends RecyclerView.Adapter<FeeAdapter.FeeViewHolder> {

    private List<Fee> feeList;
    private OnPayButtonClickListener listener;

    public interface OnPayButtonClickListener {
        void onPayClick(Fee fee);
    }

    public FeeAdapter(List<Fee> feeList, OnPayButtonClickListener listener) {
        this.feeList = feeList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public FeeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_fee, parent, false);
        return new FeeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FeeViewHolder holder, int position) {
        Fee fee = feeList.get(position);
        holder.textViewFeeTitle.setText(fee.getTitle());
        holder.textViewFeeAmount.setText("Amount: Rs: " + String.format("%.2f", fee.getAmount()));

        holder.buttonPay.setOnClickListener(v -> {
            if (listener != null) {
                listener.onPayClick(fee);
            }
        });
    }

    @Override
    public int getItemCount() {
        return feeList.size();
    }

    public static class FeeViewHolder extends RecyclerView.ViewHolder {
        public TextView textViewFeeTitle, textViewFeeAmount;
        public Button buttonPay;

        public FeeViewHolder(View itemView) {
            super(itemView);
            textViewFeeTitle = itemView.findViewById(R.id.textViewFeeTitle);
            textViewFeeAmount = itemView.findViewById(R.id.textViewFeeAmount);
            buttonPay = itemView.findViewById(R.id.buttonPay);
        }
    }
}
