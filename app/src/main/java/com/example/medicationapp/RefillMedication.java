package com.example.medicationapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.medicationapp.database.Medication;
import com.example.medicationapp.database.MedicationDao;
import com.example.medicationapp.database.MedicationDatabase;

/**
 * Refill Medication screen. Opened from Medication Info with the medication's id
 * (MainActivity.EXTRA_MEDICATION_ID).
 *
 * - Name and Dose are filled in from the database and read-only (a refill is the same medication).
 * - Amount is how many were picked up; it is ADDED to what is left (see RefillLogic).
 * - Notification is pre-filled with the current refill-reminder days and can be changed.
 * - Next saves to the database and returns to Medication Info.
 */
public class RefillMedication extends AppCompatActivity {

    private int medicationId;

    private EditText nameInput;
    private EditText doseInput;
    private TextView units;
    private EditText amountInput;
    private EditText notificationDaysInput;
    private Button nextButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_refill_medication);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Back arrow returns to Medication Info without saving
        findViewById(R.id.imageView).setOnClickListener(v -> finish());

        nameInput = findViewById(R.id.editTextText);
        doseInput = findViewById(R.id.editTextNumber);
        units = findViewById(R.id.refillUnit);
        amountInput = findViewById(R.id.editTextNumber2);
        notificationDaysInput = findViewById(R.id.editTextNumber3);
        nextButton = findViewById(R.id.button2);

        nameInput.setEnabled(false);
        doseInput.setEnabled(false);
        amountInput.setHint("Amount to add");

        medicationId = getIntent().getIntExtra(MainActivity.EXTRA_MEDICATION_ID, -1);
        if (medicationId == -1) {
            Toast.makeText(this, "No medication selected", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Nothing to save until the current values have loaded
        nextButton.setEnabled(false);
        nextButton.setOnClickListener(v -> saveRefill());
        loadMedication();
    }

    /** Fill the screen with this medication's current values. */
    private void loadMedication() {
        new Thread(() -> {
            Medication medication = dao().getMedicationById(medicationId);
            runOnUiThread(() -> {
                if (isFinishing()) {
                    return;
                }
                if (medication == null) {
                    Toast.makeText(this, "Medication not found", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                nameInput.setText(medication.medicationName);
                String doseText = "" + medication.medicationDose;
                doseInput.setText(doseText);
                units.setText(medication.medicationUnit);
                amountInput.setHint("Amount to add (" + medication.medicationAmount + " left)");
                notificationDaysInput.setText(String.valueOf(medication.refillNotificationDays));
                nextButton.setEnabled(true);
            });
        }).start();
    }

    /** Validate the inputs, add the refill to the stored amount, and save. */
    private void saveRefill() {
        int refillAmount = RefillLogic.parseRefillAmount(amountInput.getText().toString());
        if (refillAmount == RefillLogic.INVALID) {
            amountInput.setError("Enter a whole number greater than 0");
            return;
        }

        String daysText = notificationDaysInput.getText().toString();
        // Checked here with a placeholder current value; the real current value is used below.
        if (RefillLogic.parseNotificationDays(daysText, 0) == RefillLogic.INVALID) {
            notificationDaysInput.setError("Enter a whole number of days (0 or more)");
            return;
        }

        nextButton.setEnabled(false);

        new Thread(() -> {
            // Re-read the row so the refill is added to the latest stored amount
            Medication medication = dao().getMedicationById(medicationId);
            if (medication == null) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Medication not found", Toast.LENGTH_SHORT).show();
                    finish();
                });
                return;
            }

            int newAmount = RefillLogic.applyRefill(medication.medicationAmount, refillAmount);
            if (newAmount == RefillLogic.INVALID) {
                runOnUiThread(() -> {
                    amountInput.setError("Amount is too large");
                    nextButton.setEnabled(true);
                });
                return;
            }

            medication.medicationAmount = newAmount;
            medication.refillNotificationDays =
                    RefillLogic.parseNotificationDays(daysText, medication.refillNotificationDays);
            dao().updateMedication(medication);

            runOnUiThread(() -> {
                Toast.makeText(this, "Refilled! " + newAmount + " now on hand",
                        Toast.LENGTH_SHORT).show();
                finish(); // back to Medication Info
            });
        }).start();
    }

    private MedicationDao dao() {
        return MedicationDatabase.getDatabase(this).medicationDao();
    }
}
