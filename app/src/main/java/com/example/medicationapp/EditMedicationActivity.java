
package com.example.medicationapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;


public class EditMedicationActivity extends AppCompatActivity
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

        setContentView(R.layout.activity_edit_medication1);
        medicationNameInput = findViewById(R.id.medicationNameInput);
        medicationDoseInput = findViewById(R.id.medicationDoseInput);
        medicationUnitInput = findViewById(R.id.medicationUnitInput);
        medicationAmountInput = findViewById(R.id.medicationAmountInput);
        refillNotificationInput = findViewById(R.id.refillNotificationInput);

        Bundle b = getIntent().getExtras();
        medicationNameInput.setText(b.getString("name"));
        medicationDoseInput.setText(b.getInt("dose")+"");
        medicationUnitInput.setText(b.getString("unit"));
        medicationAmountInput.setText(b.getInt("amount")+"");
        refillNotificationInput.setText(b.getInt("refill")+"");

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
                Toast.makeText(EditMedicationActivity.this,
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
                    Toast.makeText(EditMedicationActivity.this,
                            "Enter valid amounts",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            catch (NumberFormatException e)
            {
                Toast.makeText(EditMedicationActivity.this,
                        "Enter valid numbers",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Pass medication information to Activity 2
            Intent intent = new Intent(EditMedicationActivity.this, EditMedicationActivity2.class);

            intent.putExtra("medicationName", name);
            intent.putExtra("medicationDose", dose);
            intent.putExtra("medicationUnit", unit);
            intent.putExtra("medicationAmount", amount);
            intent.putExtra("refillNotificationDays", refillDays);
            intent.putExtra("reminder", b.getBoolean("reminder"));
            intent.putExtra("hour", b.getString("hour"));
            intent.putExtra("minute", b.getString("minute"));
            intent.putExtra("ampm", b.getString("ampm"));
            intent.putExtra("local", b.getBoolean("local"));
            intent.putExtra("prescription", b.getString("prescription"));
            intent.putExtra("pharmacy", b.getString("pharmacy"));
            intent.putExtra("id", b.getInt("id"));

            startActivity(intent);
        });
    }
}

