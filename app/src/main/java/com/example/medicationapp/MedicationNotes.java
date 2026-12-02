
package com.example.medicationapp;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;

import com.example.medicationapp.database.Medication;
import com.example.medicationapp.database.MedicationDatabase;

public class MedicationNotes extends AppCompatActivity {

    private EditText notes;
    private Button editNotesButton;
    private Medication medication;
    private int medicationId;
    private boolean isEditing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_medication_notes);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Back arrow returns to the Medication Info screen
        findViewById(R.id.imageView).setOnClickListener(v -> finish());

        // Notes field and Edit Notes button
        notes = findViewById(R.id.editTextTextMultiLine);
        editNotesButton = findViewById(R.id.button);

        // Initially prevent editing
        notes.setFocusable(false);
        notes.setFocusableInTouchMode(false);
        notes.setCursorVisible(false);

        // Get this medication's id
        medicationId = getIntent().getIntExtra(
                MainActivity.EXTRA_MEDICATION_ID, -1);

        if (medicationId == -1) {
            Toast.makeText(this, "No medication selected",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load this medication's notes
        loadNotes();

        // Allow editing when button is pressed
        editNotesButton.setOnClickListener(v ->
        {
            if (!isEditing) {
                notes.setFocusable(true);
                notes.setFocusableInTouchMode(true);
                notes.setCursorVisible(true);
                notes.requestFocus();

                isEditing = true;
                editNotesButton.setText("Save Notes");
            }
            else {
                saveNotes();
            }
        });
    }

    private void loadNotes()
    {
        new Thread(() ->
        {
            MedicationDatabase db =
                    MedicationDatabase.getDatabase(this);

            medication = db.medicationDao()
                    .getMedicationById(medicationId);

            runOnUiThread(() ->
            {
                if (medication != null) {
                    notes.setText(medication.notes);
                }
                else {
                    Toast.makeText(this, "Medication not found",
                            Toast.LENGTH_SHORT).show();
                    finish();
                }
            });

        }).start();
    }

    private void saveNotes()
    {
        String savedNotes = notes.getText().toString();

        new Thread(() ->
        {
            medication.notes = savedNotes;

            MedicationDatabase db =
                    MedicationDatabase.getDatabase(this);

            db.medicationDao().updateMedication(medication);

            runOnUiThread(() ->
            {
                // Initially prevent editing
                notes.setFocusable(false);
                notes.setFocusableInTouchMode(false);
                notes.setCursorVisible(false);

                isEditing = false;
                editNotesButton.setText("Edit Notes");

                Toast.makeText(this, "Notes saved!",
                        Toast.LENGTH_SHORT).show();
            });

        }).start();
    }
}
