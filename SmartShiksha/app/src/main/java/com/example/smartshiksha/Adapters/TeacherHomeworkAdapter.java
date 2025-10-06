package com.example.smartshiksha.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartshiksha.R;
import com.example.smartshiksha.Models.Homework;

import java.util.List;

public class TeacherHomeworkAdapter extends RecyclerView.Adapter<TeacherHomeworkAdapter.HomeworkViewHolder> {

    private List<Homework> homeworkList;
    private OnHomeworkActionListener listener;

    public interface OnHomeworkActionListener {
        void onEditClick(Homework homework);
        void onDeleteClick(Homework homework);
    }

    public TeacherHomeworkAdapter(List<Homework> homeworkList, OnHomeworkActionListener listener) {
        this.homeworkList = homeworkList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public HomeworkViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_teacher_homework, parent, false);
        return new HomeworkViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HomeworkViewHolder holder, int position) {
        Homework homework = homeworkList.get(position);
        holder.titleTextView.setText(homework.getTitle());
        holder.descriptionTextView.setText(homework.getDescription());
        holder.dueDateTextView.setText("Due: " + homework.getDueDate());

        holder.buttonEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(homework);
            }
        });

        holder.buttonDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(homework);
            }
        });
    }

    @Override
    public int getItemCount() {
        return homeworkList.size();
    }

    public static class HomeworkViewHolder extends RecyclerView.ViewHolder {
        public TextView titleTextView, descriptionTextView, dueDateTextView;
        public ImageButton buttonEdit, buttonDelete;

        public HomeworkViewHolder(View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.textViewTitle);
            descriptionTextView = itemView.findViewById(R.id.textViewDescription);
            dueDateTextView = itemView.findViewById(R.id.textViewDueDate);
            buttonEdit = itemView.findViewById(R.id.buttonEdit);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
        }
    }
}
