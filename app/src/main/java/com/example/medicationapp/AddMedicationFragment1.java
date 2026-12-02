
package com.example.medicationapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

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

        EditText nameInput =
                view.findViewById(R.id.medicationNameInput);

        EditText doseInput =
                view.findViewById(R.id.medicationDoseInput);

        EditText amountInput =
                view.findViewById(R.id.medicationAmountInput);

        EditText refillInput =
                view.findViewById(R.id.refillNotificationInput);

        // Back button
        view.findViewById(R.id.backButton).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());

        // Next button
        view.findViewById(R.id.nextButton).setOnClickListener(v ->
        {
            String name = nameInput.getText().toString().trim();
            String dose = doseInput.getText().toString().trim();
            String amountText = amountInput.getText().toString().trim();
            String refillText = refillInput.getText().toString().trim();

            if (name.isEmpty() || dose.isEmpty() || amountText.isEmpty())
            {
                Toast.makeText(requireContext(),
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
                    Toast.makeText(requireContext(),
                            "Enter valid amounts",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            catch (NumberFormatException e)
            {
                Toast.makeText(requireContext(),
                        "Enter valid numbers",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Pass medication information to the next fragment
            Bundle bundle = new Bundle();

            bundle.putString("medicationName", name);
            bundle.putString("medicationDose", dose);
            bundle.putInt("medicationAmount", amount);
            bundle.putInt("refillNotificationDays", refillDays);

            AddMedicationFragment2 fragment =
                    new AddMedicationFragment2();

            fragment.setArguments(bundle);

            // Navigate through MainActivity
            ((MainActivity) requireActivity()).showScreen(fragment, true);
        });
    }
}
