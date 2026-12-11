package com.example.petcare;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "pet_profile")
public class PetProfileEntity {

    public static final int PROFILE_ID = 1;

    public static final String SPECIES_CAT = "cat";
    public static final String SPECIES_DOG = "dog";

    @PrimaryKey
    public int id = PROFILE_ID;

    public String name;
    public String species;
    public String breed;

    // null означает, что пользователь не указал значение.
    public Long birthDateMillis;
    public Double weightKg;
}