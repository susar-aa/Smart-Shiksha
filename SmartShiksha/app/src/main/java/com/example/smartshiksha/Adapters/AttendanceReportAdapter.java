package com.example.smartshiksha.Adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartshiksha.R;

import java.util.List;

public class AttendanceReportAdapter extends RecyclerView.Adapter<AttendanceReportAdapter.ReportViewHolder> {

    public static class AttendanceRecord {
        public String attendance_date;
        public String status;
    }

    private final List<AttendanceRecord> recordList;

    public AttendanceReportAdapter(List<AttendanceRecord> recordList) {
        this.recordList = recordList;
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.view_attendance_list_item, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        holder.bind(recordList.get(position));
    }

    @Override
    public int getItemCount() {
        return recordList.size();
    }

    static class ReportViewHolder extends RecyclerView.ViewHolder {
        TextView textViewDate, textViewStatus;

        public ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewDate = itemView.findViewById(R.id.textViewDate);
            textViewStatus = itemView.findViewById(R.id.textViewStatus);
        }

        public void bind(final AttendanceRecord record) {
            textViewDate.setText(record.attendance_date);
            textViewStatus.setText(record.status);

            // Set color based on status
            switch (record.status) {
                case "Present":
                    textViewStatus.setTextColor(Color.parseColor("#4CAF50")); // Green
                    break;
                case "Absent":
                    textViewStatus.setTextColor(Color.parseColor("#F44336")); // Red
                    break;
                case "Late":
                    textViewStatus.setTextColor(Color.parseColor("#FFC107")); // Amber
                    break;
                default:
                    textViewStatus.setTextColor(Color.BLACK);
                    break;
            }
        }
    }
}
