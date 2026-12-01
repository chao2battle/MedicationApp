
package com.example.medicationapp.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {Medication.class}, version = 4)
public abstract class MedicationDatabase extends RoomDatabase
{
    private static MedicationDatabase INSTANCE;

    public abstract MedicationDao medicationDao();

    // Upgrade database from version 1 to version 2
    private static final Migration MIGRATION_1_2 =
            new Migration(1, 2)
            {
                @Override
                public void migrate(SupportSQLiteDatabase database)
                {
                    database.execSQL(
                            "ALTER TABLE Medication ADD COLUMN startDate INTEGER NOT NULL DEFAULT 0");

                    database.execSQL(
                            "ALTER TABLE Medication ADD COLUMN endDate INTEGER");

                    database.execSQL(
                            "ALTER TABLE Medication ADD COLUMN isActive INTEGER NOT NULL DEFAULT 1");

                    database.execSQL(
                            "UPDATE Medication SET startDate = " +
                                    "(strftime('%s', 'now') * 1000) " +
                                    "WHERE startDate = 0");
                }
            };

    // Upgrade database from version 2 to version 3
    private static final Migration MIGRATION_2_3 =
            new Migration(2, 3)
            {
                @Override
                public void migrate(SupportSQLiteDatabase database)
                {
                    // Create new table with TEXT date columns
                    database.execSQL(
                            "CREATE TABLE Medication_new (" +
                                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                    "medicationName TEXT, " +
                                    "medicationDose TEXT, " +
                                    "medicationAmount INTEGER NOT NULL, " +
                                    "refillNotificationDays INTEGER NOT NULL, " +
                                    "dailyReminder INTEGER NOT NULL, " +
                                    "reminderHour TEXT, " +
                                    "reminderMinute TEXT, " +
                                    "reminderAmPm TEXT, " +
                                    "useLocalTimeZone INTEGER NOT NULL, " +
                                    "prescription TEXT, " +
                                    "pharmacy TEXT, " +
                                    "startDate TEXT, " +
                                    "endDate TEXT, " +
                                    "isActive INTEGER NOT NULL DEFAULT 1)");

                    // Copy existing medications into the new table
                    database.execSQL(
                            "INSERT INTO Medication_new (" +
                                    "id, medicationName, medicationDose, " +
                                    "medicationAmount, refillNotificationDays, " +
                                    "dailyReminder, reminderHour, reminderMinute, " +
                                    "reminderAmPm, useLocalTimeZone, prescription, " +
                                    "pharmacy, startDate, endDate, isActive) " +
                                    "SELECT id, medicationName, medicationDose, " +
                                    "medicationAmount, refillNotificationDays, " +
                                    "dailyReminder, reminderHour, reminderMinute, " +
                                    "reminderAmPm, useLocalTimeZone, prescription, " +
                                    "pharmacy, " +
                                    "date(startDate / 1000, 'unixepoch', 'localtime'), " +
                                    "CASE WHEN endDate IS NULL THEN NULL " +
                                    "ELSE date(endDate / 1000, 'unixepoch', 'localtime') END, " +
                                    "isActive FROM Medication");

                    // Replace the old table
                    database.execSQL("DROP TABLE Medication");

                    database.execSQL(
                            "ALTER TABLE Medication_new RENAME TO Medication");
                }
            };

    private static final Migration MIGRATION_3_4 =
            new Migration(3, 4)
            {
                @Override
                public void migrate(SupportSQLiteDatabase database)
                {
                    // Create new table with TEXT date columns
                    database.execSQL(
                            "CREATE TABLE Medication_new (" +
                                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                    "medicationName TEXT, " +
                                    "medicationDose INTEGER NOT NULL, " +
                                    "medicationAmount INTEGER NOT NULL, " +
                                    "medicationUnit TEXT, " +
                                    "refillNotificationDays INTEGER NOT NULL, " +
                                    "dailyReminder INTEGER NOT NULL, " +
                                    "reminderHour TEXT, " +
                                    "reminderMinute TEXT, " +
                                    "reminderAmPm TEXT, " +
                                    "useLocalTimeZone INTEGER NOT NULL, " +
                                    "prescription TEXT, " +
                                    "pharmacy TEXT, " +
                                    "startDate TEXT, " +
                                    "endDate TEXT, " +
                                    "isActive INTEGER NOT NULL DEFAULT 1)");

                    // Copy existing medications into the new table
                    database.execSQL(
                            "INSERT INTO Medication_new (" +
                                    "id, medicationName, medicationDose, " +
                                    "medicationAmount, refillNotificationDays, " +
                                    "dailyReminder, reminderHour, reminderMinute, " +
                                    "reminderAmPm, useLocalTimeZone, prescription, " +
                                    "pharmacy, startDate, endDate, isActive, medicationUnit) " +
                                    "SELECT id, medicationName, 10, " +
                                    "medicationAmount, refillNotificationDays, " +
                                    "dailyReminder, reminderHour, reminderMinute, " +
                                    "reminderAmPm, useLocalTimeZone, prescription, " +
                                    "pharmacy, " +
                                    "date(startDate / 1000, 'unixepoch', 'localtime'), " +
                                    "CASE WHEN endDate IS NULL THEN NULL " +
                                    "ELSE date(endDate / 1000, 'unixepoch', 'localtime') END, " +
                                    "isActive FROM Medication, 'mg'");

                    // Replace the old table
                    database.execSQL("DROP TABLE Medication");

                    database.execSQL(
                            "ALTER TABLE Medication_new RENAME TO Medication");
                }
            };

    public static MedicationDatabase getDatabase(Context context)
    {
        if (INSTANCE == null)
        {
            INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            MedicationDatabase.class,
                            "MedicationDatabase"
                    )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build();
        }

        return INSTANCE;
    }
}


