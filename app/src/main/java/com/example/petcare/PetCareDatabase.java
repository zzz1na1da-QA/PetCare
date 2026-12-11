package com.example.petcare;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {
                PetProfileEntity.class,
                PetEventEntity.class
        },
        version = 2,
        exportSchema = false
)
public abstract class PetCareDatabase extends RoomDatabase {

    private static volatile PetCareDatabase instance;

    public static final ExecutorService databaseExecutor =
            Executors.newSingleThreadExecutor();

    private static final Migration MIGRATION_1_2 =
            new Migration(1, 2) {
                @Override
                public void migrate(
                        @NonNull SupportSQLiteDatabase database
                ) {
                    database.execSQL(
                            "CREATE TABLE IF NOT EXISTS `pet_events` ("
                                    + "`id` INTEGER PRIMARY KEY "
                                    + "AUTOINCREMENT NOT NULL, "
                                    + "`category` TEXT, "
                                    + "`title` TEXT, "
                                    + "`description` TEXT, "
                                    + "`eventTimeMillis` INTEGER NOT NULL"
                                    + ")"
                    );
                }
            };

    public abstract PetProfileDao petProfileDao();

    public abstract PetEventDao petEventDao();

    public static PetCareDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (PetCareDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    PetCareDatabase.class,
                                    "petcare_database"
                            )
                            .addMigrations(MIGRATION_1_2)
                            .build();
                }
            }
        }

        return instance;
    }
}