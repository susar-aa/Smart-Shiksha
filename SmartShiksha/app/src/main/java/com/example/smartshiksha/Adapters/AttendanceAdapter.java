package com.example.smartshiksha.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartshiksha.R;

import java.util.List;

public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.AttendanceViewHolder> {

    public static class StudentAttendance {
        public int student_id;
        public String full_name;
        public String status; // "Present", "Absent", "Late"
    }

    private final List<StudentAttendance> studentList;

    public AttendanceAdapter(List<StudentAttendance> studentList) {
        this.studentList = studentList;
    }

    @NonNull
    @Override
    public AttendanceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.take_attendance_list_item, parent, false);
        return new AttendanceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AttendanceViewHolder holder, int position) {
        holder.bind(studentList.get(position));
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    static class AttendanceViewHolder extends RecyclerView.ViewHolder {
        TextView textViewStudentName;
        RadioGroup radioGroupStatus;
        RadioButton radioPresent, radioAbsent, radioLate;

        public AttendanceViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewStudentName = itemView.findViewById(R.id.textViewStudentName);
            radioGroupStatus = itemView.findViewById(R.id.radioGroupStatus);
            radioPresent = itemView.findViewById(R.id.radioPresent);
            radioAbsent = itemView.findViewById(R.id.radioAbsent);
            radioLate = itemView.findViewById(R.id.radioLate);
        }

        public void bind(final StudentAttendance student) {
            textViewStudentName.setText(student.full_name);

            // Set the initial state of the radio buttons
            if (student.status != null) {
                switch (student.status) {
                    case "Present":
                        radioPresent.setChecked(true);
                        break;
                    case "Absent":
                        radioAbsent.setChecked(true);
                        break;
                    case "Late":
                        radioLate.setChecked(true);
                        break;
                    default:
                        radioGroupStatus.clearCheck();
                        break;
                }
            } else {
                // Default to Present if no status is set
                radioPresent.setChecked(true);
                student.status = "Present";
            }

            // Update the student's status when a radio button is clicked
            radioGroupStatus.setOnCheckedChangeListener((group, checkedId) -> {
                if (checkedId == R.id.radioPresent) {
                    student.status = "Present";
                } else if (checkedId == R.id.radioAbsent) {
                    student.status = "Absent";
                } else if (checkedId == R.id.radioLate) {
                    student.status = "Late";
                }
            });
        }
    }
}
