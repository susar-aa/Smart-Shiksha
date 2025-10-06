package com.example.smartshiksha.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartshiksha.Models.Feedback;
import com.example.smartshiksha.R;
import java.util.List;

public class FeedbackAdapter extends RecyclerView.Adapter<FeedbackAdapter.FeedbackViewHolder> {
    private List<Feedback> feedbackList;

    public FeedbackAdapter(List<Feedback> feedbackList) {
        this.feedbackList = feedbackList;
    }

    @NonNull
    @Override
    public FeedbackViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_feedback, parent, false);
        return new FeedbackViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FeedbackViewHolder holder, int position) {
        Feedback feedback = feedbackList.get(position);
        holder.textViewFeedbackText.setText(feedback.getFeedbackText());
        holder.textViewTeacherName.setText(feedback.getTeacherName());
        holder.textViewDate.setText(feedback.getCreatedAt());
    }

    @Override
    public int getItemCount() {
        return feedbackList.size();
    }

    public static class FeedbackViewHolder extends RecyclerView.ViewHolder {
        TextView textViewFeedbackText, textViewTeacherName, textViewDate;
        public FeedbackViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewFeedbackText = itemView.findViewById(R.id.textViewFeedbackText);
            textViewTeacherName = itemView.findViewById(R.id.textViewTeacherName);
            textViewDate = itemView.findViewById(R.id.textViewDate);
        }
    }
}