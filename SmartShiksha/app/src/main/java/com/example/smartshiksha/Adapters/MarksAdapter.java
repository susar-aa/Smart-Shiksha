package com.example.smartshiksha.Adapters;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartshiksha.R;

import java.util.List;

public class MarksAdapter extends RecyclerView.Adapter<MarksAdapter.MarkViewHolder> {

    // --- THIS IS THE FIX ---
    // The class and its fields are now public
    public static class StudentMark {
        public int student_id;
        public String full_name;
        public Integer marks_obtained; // Use Integer to allow for null

        public StudentMark(int student_id, String full_name, Integer marks_obtained) {
            this.student_id = student_id;
            this.full_name = full_name;
            this.marks_obtained = marks_obtained;
        }
    }

    private final List<StudentMark> studentMarkList;

    public MarksAdapter(List<StudentMark> studentMarkList) {
        this.studentMarkList = studentMarkList;
    }

    @NonNull
    @Override
    public MarkViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.enter_marks_list_item, parent, false);
        return new MarkViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MarkViewHolder holder, int position) {
        StudentMark currentItem = studentMarkList.get(position);
        holder.bind(currentItem);
    }

    @Override
    public int getItemCount() {
        return studentMarkList.size();
    }

    class MarkViewHolder extends RecyclerView.ViewHolder {
        TextView textViewStudentName;
        EditText editTextMarks;

        public MarkViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewStudentName = itemView.findViewById(R.id.textViewStudentName);
            editTextMarks = itemView.findViewById(R.id.editTextMarks);
        }

        public void bind(final StudentMark studentMark) {
            textViewStudentName.setText(studentMark.full_name);

            if (studentMark.marks_obtained != null) {
                editTextMarks.setText(String.valueOf(studentMark.marks_obtained));
            } else {
                editTextMarks.setText("");
            }

            editTextMarks.removeTextChangedListener((TextWatcher) editTextMarks.getTag());

            TextWatcher textWatcher = new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override
                public void afterTextChanged(Editable s) {
                    try {
                        studentMark.marks_obtained = Integer.parseInt(s.toString());
                    } catch (NumberFormatException e) {
                        studentMark.marks_obtained = null;
                    }
                }
            };
            editTextMarks.addTextChangedListener(textWatcher);
            editTextMarks.setTag(textWatcher);
        }
    }
}
