package com.example.medicationapp.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Medication.class}, version = 1)
public abstract class MedicationDatabase extends RoomDatabase
{
    private static MedicationDatabase INSTANCE;

    public abstract MedicationDao medicationDao();

    public static MedicationDatabase getDatabase(Context context)
    {
        if (INSTANCE == null)
        {
            INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            MedicationDatabase.class,
                            "MedicationDatabase"
                    )
                    .build();
        }

        return INSTANCE;
    }
}



