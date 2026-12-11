package com.example.petcare;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "pet_events")
public class PetEventEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public String category;
    public String title;
    public String description;

    public long eventTimeMillis;
}