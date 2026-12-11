package com.example.petcare;

public class PetEvent {

    private final long id;
    private final String category;
    private final String title;
    private final String description;
    private final long eventTimeMillis;

    public PetEvent(
            long id,
            String category,
            String title,
            String description,
            long eventTimeMillis
    ) {
        this.id = id;
        this.category = category;
        this.title = title;
        this.description = description;
        this.eventTimeMillis = eventTimeMillis;
    }

    public long getId() {
        return id;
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