package com.example.petcare;

public class PetEvent {

    private final String category;
    private final String title;
    private final String description;
    private final long eventTimeMillis;

    public PetEvent(
            String category,
            String title,
            String description,
            long eventTimeMillis
    ) {
        this.category = category;
        this.title = title;
        this.description = description;
        this.eventTimeMillis = eventTimeMillis;
    }

    public String getCategory() {
        return category;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public long getEventTimeMillis() {
        return eventTimeMillis;
    }
}