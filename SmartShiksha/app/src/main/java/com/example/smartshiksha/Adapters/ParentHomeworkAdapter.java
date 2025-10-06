package com.example.smartshiksha.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartshiksha.R;
import com.example.smartshiksha.Models.Homework;

import java.util.List;

public class ParentHomeworkAdapter extends RecyclerView.Adapter<ParentHomeworkAdapter.HomeworkViewHolder> {

    private List<Homework> homeworkList;

    public ParentHomeworkAdapter(List<Homework> homeworkList) {
        this.homeworkList = homeworkList;
    }

    @NonNull
    @Override
    public HomeworkViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_homework, parent, false);
        return new HomeworkViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HomeworkViewHolder holder, int position) {
        Homework homework = homeworkList.get(position);
        holder.titleTextView.setText(homework.getTitle());
        holder.studentNameTextView.setText("Student: " + homework.getStudentName());
        holder.descriptionTextView.setText(homework.getDescription());
        holder.dueDateTextView.setText("Due: " + homework.getDueDate());
    }

    @Override
    public int getItemCount() {
        return homeworkList.size();
    }

    public static class HomeworkViewHolder extends RecyclerView.ViewHolder {
        public TextView titleTextView, studentNameTextView, descriptionTextView, dueDateTextView;

        public HomeworkViewHolder(View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.textViewTitle);
            studentNameTextView = itemView.findViewById(R.id.textViewStudentName);
            descriptionTextView = itemView.findViewById(R.id.textViewDescription);
            dueDateTextView = itemView.findViewById(R.id.textViewDueDate);
        }
    }
}
