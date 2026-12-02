
package com.example.medicationapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.medicationapp.database.Medication;
import com.example.medicationapp.database.MedicationDatabase;

import java.time.LocalDate;

public class AddMedicationFragment2 extends Fragment
{
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState)
    {
        return inflater.inflate(R.layout.activity_add_medication2,
                container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState)
    {
        super.onViewCreated(view, savedInstanceState);

        // AM/PM Spinner
        Spinner amPmSpinner = view.findViewById(R.id.amPmSpinner);

        String[] amPmOptions = {"AM", "PM"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                amPmOptions);

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        amPmSpinner.setAdapter(adapter);

        // Back buttons
        view.findViewById(R.id.backButton).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());

        view.findViewById(R.id.previousButton).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());

        // Done button
        view.findViewById(R.id.doneButton).setOnClickListener(v ->
        {
            Bundle bundle = getArguments();

            if (bundle == null)
            {
                Toast.makeText(requireContext(),
                        "Medication information is missing",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            String name = bundle.getString("medicationName");
            String dose = bundle.getString("medicationDose");
            int amount = bundle.getInt("medicationAmount");
            int refillDays = bundle.getInt("refillNotificationDays");

            CheckBox dailyReminder =
                    view.findViewById(R.id.dailyReminderCheckbox);

            EditText hourInput = view.findViewById(R.id.hourInput);
            EditText minuteInput = view.findViewById(R.id.minuteInput);

            CheckBox localTimeZone =
                    view.findViewById(R.id.localTimeZoneCheckbox);

            EditText prescriptionInput =
                    view.findViewById(R.id.prescriptionInput);

            EditText pharmacyInput =
                    view.findViewById(R.id.pharmacyInput);

            boolean reminderEnabled = dailyReminder.isChecked();

            String hour = hourInput.getText().toString().trim();
            String minute = minuteInput.getText().toString().trim();

            String amPm = amPmSpinner.getSelectedItem().toString();

            // Validate reminder time
            if (reminderEnabled)
            {
                if (hour.isEmpty() || minute.isEmpty())
                {
                    Toast.makeText(requireContext(),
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
                        Toast.makeText(requireContext(),
                                "Enter a valid reminder time",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                }
                catch (NumberFormatException e)
                {
                    Toast.makeText(requireContext(),
                            "Enter a valid reminder time",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            // Create medication
            Medication medication = new Medication();

            medication.medicationName = name;
            medication.medicationDose = dose;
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

            MainActivity activity = (MainActivity) requireActivity();

            // Save medication to Room database
            new Thread(() ->
            {
                try
                {
                    MedicationDatabase db =
                            MedicationDatabase.getDatabase(activity);

                    db.medicationDao().insertMedication(medication);

                    activity.runOnUiThread(() ->
                    {
                        Toast.makeText(activity,
                                "Medication saved!",
                                Toast.LENGTH_SHORT).show();

                        // Return to the original medication list
                        activity.getSupportFragmentManager()
                                .popBackStack(null,
                                        FragmentManager.POP_BACK_STACK_INCLUSIVE);
                    });
                }
                catch (Exception e)
                {
                    activity.runOnUiThread(() ->
                            Toast.makeText(activity,
                                    "Error saving medication: " + e.getMessage(),
                                    Toast.LENGTH_LONG).show());
                }
            }).start();
        });
    }
}

