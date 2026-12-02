package com.example.medicationapp;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.widget.TextView;
import com.example.medicationapp.database.Medication;
import com.example.medicationapp.database.MedicationDatabase;

/**
 * Medication Info screen (layout: activity_medication_view).
 *
 * NAVIGATION ONLY for now: the back arrow and the Calendar / Notes / Refill buttons.
 * Showing the medication's details (name, dose, amount, start date, pharmacy) is part of the
 * Medication Info page task. Load them in onResume() using the id below, so the amount
 * updates after returning from Refill.
 */
public class MedicationView extends AppCompatActivity {

    private int medicationId;

    /**
     * Use this to open Medication Info for one medication, e.g. from a home list row click:
     *     startActivity(MedicationView.newIntent(context, medication.id));
     */
    public static Intent newIntent(Context context, int medicationId) {
        Intent intent = new Intent(context, MedicationView.class);
        intent.putExtra(MainActivity.EXTRA_MEDICATION_ID, medicationId);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_medication_view);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        medicationId = getIntent().getIntExtra(MainActivity.EXTRA_MEDICATION_ID, -1);
        if (medicationId == -1) {
            Toast.makeText(this, "No medication selected", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Back arrow returns to the home list
        findViewById(R.id.backButton).setOnClickListener(v -> finish());

        // Each button opens its screen for this same medication
        findViewById(R.id.notesButton).setOnClickListener(v -> openForMedication(MedicationNotes.class));
        findViewById(R.id.refillButton).setOnClickListener(v -> openForMedication(RefillMedication.class));
    }

    @Override
    protected void onResume()
    {
        super.onResume();
        loadMedicationDetails();
    }
    private void openForMedication(Class<?> screen) {
        Intent intent = new Intent(this, screen);
        intent.putExtra(MainActivity.EXTRA_MEDICATION_ID, medicationId);
        startActivity(intent);
    }

    private void loadMedicationDetails()
    {
        new Thread(() ->
        {
            MedicationDatabase db = MedicationDatabase.getDatabase(this);
            Medication medication = db.medicationDao().getMedicationById(medicationId);

            runOnUiThread(() ->
            {
                if (medication != null)
                {
                    ((TextView) findViewById(R.id.title)).setText(medication.medicationName);
                    ((TextView) findViewById(R.id.medicationNameValue)).setText(medication.medicationName);
                    ((TextView) findViewById(R.id.doseValue)).setText(String.valueOf(medication.medicationDose));

                    ((TextView) findViewById(R.id.amountValue)).setText(
                            medication.medicationAmount + " " +
                                    (medication.medicationUnit == null ? "" : medication.medicationUnit)
                    );
                    ((TextView) findViewById(R.id.startDateInput)).setText(medication.startDate);
                    ((TextView) findViewById(R.id.pharmacyLink)).setText(medication.pharmacy);
                }
            });

        }).start();
    }
}
