package com.example.petcare;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface PetEventDao {

    @Insert
    long insert(PetEventEntity event);

    @Update
    int update(PetEventEntity event);

    @Query("SELECT * FROM pet_events WHERE id = :id LIMIT 1")
    PetEventEntity getById(long id);

    @Query("SELECT * FROM pet_events ORDER BY eventTimeMillis DESC, id DESC")
    List<PetEventEntity> getAll();

    @Query("DELETE FROM pet_events WHERE id = :id")
    int deleteById(long id);

    @Query("SELECT COUNT(*) FROM pet_events "
            + "WHERE eventTimeMillis >= :startMillis "
            + "AND eventTimeMillis < :endMillis")
    int countBetween(long startMillis, long endMillis);

    @Query("SELECT * FROM pet_events ORDER BY id DESC LIMIT 1")
    PetEventEntity getLastAdded();
}