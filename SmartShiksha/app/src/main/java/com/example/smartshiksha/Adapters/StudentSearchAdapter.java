// File 3: adapters/StudentSearchAdapter.java
// This is a new adapter to manage the search results in the RecyclerView.
package com.example.smartshiksha.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartshiksha.Models.Student; // You will need to create this model
import com.example.smartshiksha.R;
import java.util.List;

public class StudentSearchAdapter extends RecyclerView.Adapter<StudentSearchAdapter.StudentViewHolder> {

    private List<Student> studentList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Student student);
    }

    public StudentSearchAdapter(List<Student> studentList, OnItemClickListener listener) {
        this.studentList = studentList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student_search_result, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = studentList.get(position);
        holder.bind(student, listener);
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    static class StudentViewHolder extends RecyclerView.ViewHolder {
        TextView textViewStudentName, textViewAdmissionNo;

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewStudentName = itemView.findViewById(R.id.textViewStudentName);
            textViewAdmissionNo = itemView.findViewById(R.id.textViewAdmissionNo);
        }

        public void bind(final Student student, final OnItemClickListener listener) {
            textViewStudentName.setText(student.getFullName());
            textViewAdmissionNo.setText("Admission No: " + student.getAdmissionNo());
            itemView.setOnClickListener(v -> listener.onItemClick(student));
        }
    }
}
