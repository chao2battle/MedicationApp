
package com.example.medicationapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class AddMedicationFragment1 extends Fragment
{
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState)
    {
        return inflater.inflate(R.layout.activity_add_medication1,
                container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState)
    {
        super.onViewCreated(view, savedInstanceState);

        // Back button
        view.findViewById(R.id.backButton).setOnClickListener(v ->
                ((MainActivity) requireActivity())
                        .showScreen(new CurrentMedicationFragment(), false));

        // Next button
        view.findViewById(R.id.nextButton).setOnClickListener(v ->
        {
            // Get information from the input fields
            EditText nameInput =
                    view.findViewById(R.id.medicationNameInput);

            EditText doseInput =
                    view.findViewById(R.id.medicationDoseInput);

            EditText unitInput =
                    view.findViewById(R.id.medicationUnitInput);

            EditText amountInput =
                    view.findViewById(R.id.medicationAmountInput);

            EditText refillInput =
                    view.findViewById(R.id.refillNotificationInput);

            String name = nameInput.getText().toString().trim();
            String dose = doseInput.getText().toString().trim();
            String unit = unitInput.getText().toString().trim();
            String amount = amountInput.getText().toString().trim();
            String refill = refillInput.getText().toString().trim();

            // Validate required fields
            if (name.isEmpty())
            {
                nameInput.setError("Enter medication name");
                return;
            }

            if (dose.isEmpty())
            {
                doseInput.setError("Enter medication dose");
                return;
            }

            if(unit.isEmpty())
            {
                unitInput.setError("Enter units");
                return;
            }

            if (amount.isEmpty())
            {
                amountInput.setError("Enter medication amount");
                return;
            }

            // Validate numeric fields
            int medicationDose;
            int medicationAmount;
            int refillDays;

            try
            {
                medicationDose = Integer.parseInt(dose);
                medicationAmount = Integer.parseInt(amount);
                refillDays = refill.isEmpty() ? 7 :
                        Integer.parseInt(refill);

                if (medicationAmount <= 0 || refillDays < 0)
                {
                    amountInput.setError("Enter a valid amount");
                    return;
                }
            }
            catch (NumberFormatException e)
            {
                amountInput.setError("Enter a valid number");
                return;
            }

            // Transfer information to Page 2
            Bundle bundle = new Bundle();

            bundle.putString("medicationName", name);
            bundle.putInt("medicationDose", medicationDose);
            bundle.putString("medicationUnit", unit);
            bundle.putInt("medicationAmount", medicationAmount);
            bundle.putInt("refillNotificationDays", refillDays);

            // Open Page 2
            AddMedicationFragment2 fragment =
                    new AddMedicationFragment2();

            fragment.setArguments(bundle);

            ((MainActivity) requireActivity())
                    .showScreen(fragment, true);
        });
    }
}
