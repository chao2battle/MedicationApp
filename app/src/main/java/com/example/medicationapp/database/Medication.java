package com.example.medicationapp.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;

@Entity(tableName = "Medication")
public class Medication
{
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String medicationName;
    public int medicationDose;
    public int medicationAmount;
    public String medicationUnit;
    public int refillNotificationDays;

    public boolean dailyReminder;
    public String reminderHour;
    public String reminderMinute;
    public String reminderAmPm;
    public boolean useLocalTimeZone;

    public String prescription;
    public String pharmacy;

    @ColumnInfo(name = "notes")
    public String notes;


    public String startDate;

    public String endDate;

    @ColumnInfo(defaultValue = "1")
    public boolean isActive;
}
