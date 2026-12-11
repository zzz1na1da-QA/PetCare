package com.example.petcare;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PetEventAdapter
        extends RecyclerView.Adapter<PetEventAdapter.EventViewHolder> {

    public static final String EXTRA_EVENT_ID = "event_id";

    private final List<PetEvent> events = new ArrayList<>();

    private final SimpleDateFormat dateFormat = new SimpleDateFormat(
            "dd.MM.yyyy, HH:mm",
            Locale.getDefault()
    );

    public void setEvents(List<PetEvent> newEvents) {
        events.clear();
        events.addAll(newEvents);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pet_event, parent, false);

        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull EventViewHolder holder,
            int position
    ) {
        PetEvent event = events.get(position);

        holder.textCategory.setText(event.getCategory());
        holder.textTitle.setText(event.getTitle());

        holder.textDate.setText(
                dateFormat.format(new Date(event.getEventTimeMillis()))
        );

        String description = event.getDescription();

        holder.textDescription.setText(
                description == null || description.trim().isEmpty()
                        ? "Описание не указано"
                        : description
        );

        holder.itemView.setOnClickListener(view -> {
            Intent intent = new Intent(
                    view.getContext(),
                    EventDetailsActivity.class
            );

            intent.putExtra(EXTRA_EVENT_ID, (long) event.getId());
            intent.putExtra(
                    EventDetailsActivity.EXTRA_CATEGORY,
                    event.getCategory()
            );
            intent.putExtra(
                    EventDetailsActivity.EXTRA_TITLE,
                    event.getTitle()
            );
            intent.putExtra(
                    EventDetailsActivity.EXTRA_DESCRIPTION,
                    event.getDescription()
            );
            intent.putExtra(
                    EventDetailsActivity.EXTRA_TIME,
                    event.getEventTimeMillis()
            );

            view.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {

        final TextView textCategory;
        final TextView textTitle;
        final TextView textDate;
        final TextView textDescription;

        EventViewHolder(@NonNull View itemView) {
            super(itemView);

            textCategory = itemView.findViewById(R.id.textEventCategory);
            textTitle = itemView.findViewById(R.id.textEventTitle);
            textDate = itemView.findViewById(R.id.textEventDate);
            textDescription = itemView.findViewById(
                    R.id.textEventDescription
            );
        }
    }
}