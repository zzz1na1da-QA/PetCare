package com.example.petcare;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

@Dao
public interface PetProfileDao {

    @Query("SELECT * FROM pet_profile WHERE id = 1 LIMIT 1")
    PetProfileEntity getProfile();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void saveProfile(PetProfileEntity profile);
}