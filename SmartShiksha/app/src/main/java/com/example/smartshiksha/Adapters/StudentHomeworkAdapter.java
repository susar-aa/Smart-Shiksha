package com.example.smartshiksha.Adapters;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartshiksha.R;
import com.example.smartshiksha.Models.Homework;

import java.util.List;

public class StudentHomeworkAdapter extends RecyclerView.Adapter<StudentHomeworkAdapter.HomeworkViewHolder> {

    private List<Homework> homeworkList;
    private static final String TAG = "StudentHomeworkAdapter"; // TAG for logging

    public StudentHomeworkAdapter(List<Homework> homeworkList) {
        this.homeworkList = homeworkList;
    }

    @NonNull
    @Override
    public HomeworkViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Log.d(TAG, "onCreateViewHolder: Creating new view holder.");
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student_homework, parent, false);
        return new HomeworkViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HomeworkViewHolder holder, int position) {
        Homework homework = homeworkList.get(position);
        Log.d(TAG, "onBindViewHolder: Binding data for position " + position + " - Homework: " + homework.getTitle());

        holder.titleTextView.setText(homework.getTitle());
        holder.descriptionTextView.setText(homework.getDescription());
        holder.dueDateTextView.setText("Due: " + homework.getDueDate());

        // --- FIXED: Removed all references to the non-existent button ---
        holder.statusTextView.setVisibility(View.VISIBLE);

        String status = homework.getStatus();
        if (status != null && !status.isEmpty()) {
            holder.statusTextView.setText(status.toUpperCase());
            Log.d(TAG, "onBindViewHolder: Status for '" + homework.getTitle() + "' is " + status.toUpperCase());
        } else {
            holder.statusTextView.setText("TO DO"); // Default text if status is null or empty
            Log.w(TAG, "onBindViewHolder: Status for '" + homework.getTitle() + "' was null or empty. Defaulting to TO DO.");
        }
    }

    @Override
    public int getItemCount() {
        return homeworkList.size();
    }

    public static class HomeworkViewHolder extends RecyclerView.ViewHolder {
        public TextView titleTextView, descriptionTextView, dueDateTextView, statusTextView;
        // The Button has been completely removed from the ViewHolder

        public HomeworkViewHolder(View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.textViewTitle);
            descriptionTextView = itemView.findViewById(R.id.textViewDescription);
            dueDateTextView = itemView.findViewById(R.id.textViewDueDate);
            statusTextView = itemView.findViewById(R.id.textViewStatus);
            // The findViewById call for the button is now removed.
        }
    }
}
