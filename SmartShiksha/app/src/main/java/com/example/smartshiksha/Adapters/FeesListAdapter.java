package com.example.smartshiksha.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartshiksha.R;
import com.example.smartshiksha.Models.Fee;
import java.util.List;

public class FeesListAdapter extends RecyclerView.Adapter<FeesListAdapter.FeeViewHolder> {

    private List<Fee> feeList;

    public FeesListAdapter(List<Fee> feeList) {
        this.feeList = feeList;
    }

    @NonNull
    @Override
    public FeeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_fees_list, parent, false);
        return new FeeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FeeViewHolder holder, int position) {
        Fee fee = feeList.get(position);
        holder.textViewFeeTitle.setText("Title: " + fee.getTitle());
        holder.textViewFeeAmount.setText("Amount: Rs: " + String.format("%.2f", fee.getAmount()));
    }

    @Override
    public int getItemCount() {
        return feeList.size();
    }

    public static class FeeViewHolder extends RecyclerView.ViewHolder {
        public TextView textViewFeeTitle, textViewFeeAmount;

        public FeeViewHolder(View itemView) {
            super(itemView);
            textViewFeeTitle = itemView.findViewById(R.id.textViewFeeTitle);
            textViewFeeAmount = itemView.findViewById(R.id.textViewFeeAmount);
        }
    }
}
