package com.example.medicationapp.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MedicationDao
{
    // Insert a new medication
    @Insert
    void insertMedication(Medication medication);

    // Retrieve all medications
    @Query("SELECT * FROM Medication")
    List<Medication> getAllMedications();

    // Retrieve a medication by its ID
    @Query("SELECT * FROM Medication WHERE id = :medicationId")
    Medication getMedicationById(int medicationId);

    // Update an existing medication
    @Update
    void updateMedication(Medication medication);

    // Delete a medication
    @Delete
    void deleteMedication(Medication medication);
}
