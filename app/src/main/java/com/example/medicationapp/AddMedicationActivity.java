
package com.example.medicationapp;

import android.os.Bundle;
import android.view.View;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import android.widget.Toast;
import android.widget.EditText;



public class AddMedicationActivity extends AppCompatActivity
{
    private EditText medicationNameInput;
    private EditText medicationDoseInput;

    private EditText medicationUnitInput;
    private EditText medicationAmountInput;
    private EditText refillNotificationInput;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_add_medication1);
        medicationNameInput = findViewById(R.id.medicationNameInput);
        medicationDoseInput = findViewById(R.id.medicationDoseInput);
        medicationUnitInput = findViewById(R.id.medicationUnitInput);
        medicationAmountInput = findViewById(R.id.medicationAmountInput);
        refillNotificationInput = findViewById(R.id.refillNotificationInput);

        // Back button
        findViewById(R.id.backButton).setOnClickListener(v -> finish());

        // Next button
        findViewById(R.id.nextButton).setOnClickListener(v ->
        {
            String name = medicationNameInput.getText().toString().trim();
            String dose = medicationDoseInput.getText().toString().trim();
            String unit = medicationUnitInput.getText().toString().trim();
            String amountText = medicationAmountInput.getText().toString().trim();
            String refillText = refillNotificationInput.getText().toString().trim();

            if (name.isEmpty() || dose.isEmpty() || amountText.isEmpty() || unit.isEmpty())
            {
                Toast.makeText(AddMedicationActivity.this,
                        "Please fill in all required fields",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            int amount;
            int refillDays = 7;

            try
            {
                amount = Integer.parseInt(amountText);

                if (!refillText.isEmpty())
                {
                    refillDays = Integer.parseInt(refillText);
                }

                if (amount <= 0 || refillDays < 0)
                {
                    Toast.makeText(AddMedicationActivity.this,
                            "Enter valid amounts",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            catch (NumberFormatException e)
            {
                Toast.makeText(AddMedicationActivity.this,
                        "Enter valid numbers",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Pass medication information to Activity 2
            Intent intent = new Intent(AddMedicationActivity.this, AddMedicationActivity2.class);

            intent.putExtra("medicationName", name);
            intent.putExtra("medicationDose", dose);
            intent.putExtra("medicationUnit", unit);
            intent.putExtra("medicationAmount", amount);
            intent.putExtra("refillNotificationDays", refillDays);

            startActivity(intent);
        });
    }
}

