package com.example.smartshiksha.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartshiksha.Models.Mark;
import com.example.smartshiksha.R;

import java.util.List;

public class ReportCardAdapter extends RecyclerView.Adapter<ReportCardAdapter.ReportViewHolder> {

    private final List<Mark> markList;

    public ReportCardAdapter(List<Mark> markList) {
        this.markList = markList;
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.report_card_list_item, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        Mark currentItem = markList.get(position);
        holder.textViewSubject.setText(currentItem.getSubjectName());
        holder.textViewMarks.setText(String.valueOf(currentItem.getMarksObtained()));
    }

    @Override
    public int getItemCount() {
        return markList.size();
    }

    static class ReportViewHolder extends RecyclerView.ViewHolder {
        TextView textViewSubject, textViewMarks;

        public ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewSubject = itemView.findViewById(R.id.textViewSubjectName);
            textViewMarks = itemView.findViewById(R.id.textViewMarks);
        }
    }
}
