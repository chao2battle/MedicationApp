
package com.example.medicationapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.medicationapp.database.Medication;
import com.example.medicationapp.database.MedicationDatabase;

import java.time.LocalDate;

public class EditMedicationActivity2 extends AppCompatActivity
{
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_medication2);

        // AM/PM Spinner
        Spinner amPmSpinner = findViewById(R.id.amPmSpinner);

        String[] amPmOptions = {"AM", "PM"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                amPmOptions);

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        amPmSpinner.setAdapter(adapter);

        String choice = getIntent().getStringExtra("ampm");
        if(choice.equals(amPmOptions[0])) {
            amPmSpinner.setSelection(0);
        } else {
            amPmSpinner.setSelection(1);
        }

        // Get Activity 2 inputs
        CheckBox dailyReminder = findViewById(R.id.dailyReminderCheckbox);
        dailyReminder.setChecked(getIntent().getBooleanExtra("reminder", false));

        EditText hourInput = findViewById(R.id.hourInput);
        EditText minuteInput = findViewById(R.id.minuteInput);
        hourInput.setText(getIntent().getIntExtra("hour", 12) + "");
        minuteInput.setText(getIntent().getIntExtra("minute", 30) + "");

        CheckBox localTimeZone = findViewById(R.id.localTimeZoneCheckbox);
        localTimeZone.setChecked(getIntent().getBooleanExtra("local", true));

        EditText prescriptionInput = findViewById(R.id.prescriptionInput);
        EditText pharmacyInput = findViewById(R.id.pharmacyInput);
        prescriptionInput.setText(getIntent().getStringExtra("prescription"));
        pharmacyInput.setText(getIntent().getStringExtra("pharmacy"));

        // Previous button
        findViewById(R.id.previousButton).setOnClickListener(v ->
        {
            finish();
        });

        // Back button
        findViewById(R.id.backButton).setOnClickListener(v ->
        {
            finish();
        });

        // Done button
        findViewById(R.id.doneButton).setOnClickListener(v ->
        {
            // Get medication information from Activity 1
            String name = getIntent().getStringExtra("medicationName");
            String unit = getIntent().getStringExtra("medicationUnit");
            String doseText = getIntent().getStringExtra("medicationDose");
            int dose = Integer.parseInt(doseText);
            int amount = getIntent().getIntExtra("medicationAmount", 0);
            int refillDays = getIntent().getIntExtra("refillNotificationDays", 7);

            if (name == null || dose <= 0 || amount <= 0)
            {
                Toast.makeText(this,
                        "Medication information is missing",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            boolean reminderEnabled = dailyReminder.isChecked();

            String hour = hourInput.getText().toString().trim();
            String minute = minuteInput.getText().toString().trim();

            String amPm = amPmSpinner.getSelectedItem().toString();

            // Validate reminder time
            if (reminderEnabled)
            {
                if (hour.isEmpty() || minute.isEmpty())
                {
                    Toast.makeText(this,
                            "Enter a reminder time",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                try
                {
                    int h = Integer.parseInt(hour);
                    int m = Integer.parseInt(minute);

                    if (h < 1 || h > 12 || m < 0 || m > 59)
                    {
                        Toast.makeText(this,
                                "Enter a valid reminder time",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                }
                catch (NumberFormatException e)
                {
                    Toast.makeText(this,
                            "Enter a valid reminder time",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
            }


            // Create medication
            Bundle c = getIntent().getExtras();
            Medication medication = new Medication();

            medication.id = c.getInt("id");

            medication.medicationName = name;
            medication.medicationDose = dose;
            medication.medicationUnit = unit;
            medication.medicationAmount = amount;
            medication.refillNotificationDays = refillDays;

            medication.dailyReminder = reminderEnabled;
            medication.reminderHour = hour;
            medication.reminderMinute = minute;
            medication.reminderAmPm = amPm;

            medication.useLocalTimeZone = localTimeZone.isChecked();

            medication.prescription =
                    prescriptionInput.getText().toString().trim();

            medication.pharmacy =
                    pharmacyInput.getText().toString().trim();

            // Set medication dates and status
            medication.startDate = LocalDate.now().toString();
            medication.endDate = null;
            medication.isActive = true;

            // Save medication to Room database
            new Thread(() ->
            {
                try
                {
                    MedicationDatabase db =
                            MedicationDatabase.getDatabase(getApplicationContext());
                    db.medicationDao().updateMedication(medication);

                    runOnUiThread(() ->
                    {
                        Toast.makeText(this,
                                "Medication saved!",
                                Toast.LENGTH_SHORT).show();

                        // Close Activity 2 and return to MainActivity
                        Intent intent = new Intent(EditMedicationActivity2.this, MainActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        startActivity(intent);
                        finish();
                    });
                }
                catch (Exception e)
                {
                    runOnUiThread(() ->
                    {
                        Toast.makeText(this,
                                "Error saving medication: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    });
                }
            }).start();
        });
    }
}

