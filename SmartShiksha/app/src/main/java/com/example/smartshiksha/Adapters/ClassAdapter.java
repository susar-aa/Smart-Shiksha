// File Location: C:\Users\suzx2\Documents\SuzxLabs\SmartShiksha\app\src\main\java\com\example\smartshiksha\Adapters\ClassAdapter.java

package com.example.smartshiksha.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartshiksha.Models.Class; // Correct import for the Class model
import com.example.smartshiksha.R;
import java.util.List;

// This is the adapter that connects your data (classList) to the RecyclerView.
public class ClassAdapter extends RecyclerView.Adapter<ClassAdapter.ClassViewHolder> {

    private final List<Class> classList;
    private final Context context;
    private final OnEditClickListener onEditClickListener;
    private final OnDeleteClickListener onDeleteClickListener;

    // Interfaces for click listeners
    public interface OnEditClickListener {
        void onEditClick(Class classToEdit);
    }

    public interface OnDeleteClickListener {
        void onDeleteClick(Class classToDelete);
    }

    public ClassAdapter(List<Class> classList, Context context, OnEditClickListener onEditClickListener, OnDeleteClickListener onDeleteClickListener) {
        this.classList = classList;
        this.context = context;
        this.onEditClickListener = onEditClickListener;
        this.onDeleteClickListener = onDeleteClickListener;
    }

    @NonNull
    @Override
    public ClassViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_class, parent, false);
        return new ClassViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ClassViewHolder holder, int position) {
        Class currentClass = classList.get(position);
        holder.tvClassName.setText(currentClass.getClassName());
        holder.tvSection.setText(currentClass.getSection());

        // Set click listeners for the edit and delete icons
        holder.ivEdit.setOnClickListener(v -> {
            if (onEditClickListener != null) {
                onEditClickListener.onEditClick(currentClass);
            }
        });

        holder.ivDelete.setOnClickListener(v -> {
            if (onDeleteClickListener != null) {
                onDeleteClickListener.onDeleteClick(currentClass);
            }
        });
    }

    @Override
    public int getItemCount() {
        return classList.size();
    }

    // This is the ViewHolder class. It holds the view references for each item in the list.
    public static class ClassViewHolder extends RecyclerView.ViewHolder {
        public TextView tvClassName;
        public TextView tvSection;
        public ImageView ivEdit;
        public ImageView ivDelete;

        public ClassViewHolder(@NonNull View itemView) {
            super(itemView);
            tvClassName = itemView.findViewById(R.id.tvClassName);
            tvSection = itemView.findViewById(R.id.tvSection);
            ivEdit = itemView.findViewById(R.id.ivEdit);
            ivDelete = itemView.findViewById(R.id.ivDelete);
        }
    }
}
