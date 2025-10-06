package com.example.smartshiksha.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartshiksha.R;

import java.io.Serializable;
import java.util.List;

public class ExamAdapter extends RecyclerView.Adapter<ExamAdapter.ExamViewHolder> {

    public static class Exam implements Serializable {
        public int exam_id;
        public String exam_name;
        public String exam_date;
    }

    private final List<Exam> examList;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Exam exam);
    }

    public ExamAdapter(List<Exam> examList, OnItemClickListener listener) {
        this.examList = examList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ExamViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.exam_list_item, parent, false);
        return new ExamViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExamViewHolder holder, int position) {
        holder.bind(examList.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return examList.size();
    }

    static class ExamViewHolder extends RecyclerView.ViewHolder {
        TextView textViewExamName, textViewExamDate;

        public ExamViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewExamName = itemView.findViewById(R.id.textViewExamName);
            textViewExamDate = itemView.findViewById(R.id.textViewExamDate);
        }

        public void bind(final Exam exam, final OnItemClickListener listener) {
            textViewExamName.setText(exam.exam_name);
            textViewExamDate.setText("Date: " + exam.exam_date);
            itemView.setOnClickListener(v -> listener.onItemClick(exam));
        }
    }
}
