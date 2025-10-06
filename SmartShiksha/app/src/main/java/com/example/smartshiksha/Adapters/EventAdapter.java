package com.example.smartshiksha.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartshiksha.R;
import com.example.smartshiksha.Models.Event;
import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    private List<Event> eventList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onEditClick(Event event);
        void onDeleteClick(Event event);
    }

    public EventAdapter(List<Event> eventList, OnItemClickListener listener) {
        this.eventList = eventList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = eventList.get(position);
        holder.textViewEventTitle.setText(event.getEventTitle());
        holder.textViewEventDescription.setText(event.getEventDescription());
        holder.textViewEventDate.setText("Date: " + event.getEventDate());
        holder.textViewEventClass.setText("Class: " + event.getClassName());

        holder.buttonEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(event);
            }
        });

        holder.buttonDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(event);
            }
        });
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    public static class EventViewHolder extends RecyclerView.ViewHolder {
        public TextView textViewEventTitle, textViewEventDescription, textViewEventDate, textViewEventClass;
        public ImageButton buttonEdit, buttonDelete;

        public EventViewHolder(View itemView) {
            super(itemView);
            textViewEventTitle = itemView.findViewById(R.id.textViewEventTitle);
            textViewEventDescription = itemView.findViewById(R.id.textViewEventDescription);
            textViewEventDate = itemView.findViewById(R.id.textViewEventDate);
            textViewEventClass = itemView.findViewById(R.id.textViewEventClass);
            buttonEdit = itemView.findViewById(R.id.buttonEditEvent);
            buttonDelete = itemView.findViewById(R.id.buttonDeleteEvent);
        }
    }
}
