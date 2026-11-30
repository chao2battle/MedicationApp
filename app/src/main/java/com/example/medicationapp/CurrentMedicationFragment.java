
package com.example.medicationapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.medicationapp.database.Medication;
import com.example.medicationapp.database.MedicationDatabase;

import java.util.List;

public class CurrentMedicationFragment extends Fragment
{
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState)
    {
        return inflater.inflate(R.layout.fragment_current_medication,
                container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState)
    {
        super.onViewCreated(view, savedInstanceState);

        // Three-dot menus
        int[] moreButtons = {
                R.id.btnMore1,
                R.id.btnMore2,
                R.id.btnMore3
        };

        for (int id : moreButtons)
        {
            view.findViewById(id).setOnClickListener(this::showEditDeleteMenu);
        }

        // Add Medication
        view.findViewById(R.id.rowAddMedication).setOnClickListener(v ->
                ((MainActivity) requireActivity())
                        .showScreen(new AddMedicationFragment1(), true));

        // Bottom tab: switch to Past
        view.findViewById(R.id.tabPast).setOnClickListener(v ->
                ((MainActivity) requireActivity())
                        .showScreen(new PastMedicationFragment(), false));
    }

    @Override
    public void onResume()
    {
        super.onResume();

        View view = getView();

        if (view != null)
        {
            loadMedications(view);
        }
    }

    private void loadMedications(View view)
    {
        MainActivity activity = (MainActivity) requireActivity();

        new Thread(() ->
        {
            try
            {
                MedicationDatabase db =
                        MedicationDatabase.getDatabase(activity);

                List<Medication> medications =
                        db.medicationDao().getAllMedications();

                activity.runOnUiThread(() ->
                {
                    if (!isAdded())
                    {
                        return;
                    }

                    int[] rowIds = {
                            R.id.rowMedication1,
                            R.id.rowMedication2,
                            R.id.rowMedication3
                    };

                    int[] nameIds = {
                            R.id.tvMedName1,
                            R.id.tvMedName2,
                            R.id.tvMedName3
                    };

                    int[] doseIds = {
                            R.id.tvDose1,
                            R.id.tvDose2,
                            R.id.tvDose3
                    };

                    int[] amountIds = {
                            R.id.tvAmount1,
                            R.id.tvAmount2,
                            R.id.tvAmount3
                    };

                    for (int i = 0; i < rowIds.length; i++)
                    {
                        View row = view.findViewById(rowIds[i]);

                        if (i < medications.size())
                        {
                            Medication medication = medications.get(i);

                            row.setVisibility(View.VISIBLE);

                            TextView name =
                                    view.findViewById(nameIds[i]);

                            TextView dose =
                                    view.findViewById(doseIds[i]);

                            TextView amount =
                                    view.findViewById(amountIds[i]);

                            name.setText(medication.medicationName);

                            dose.setText("Dose: " +
                                    medication.medicationDose);

                            amount.setText("Amount: " +
                                    medication.medicationAmount);
                        }
                        else
                        {
                            row.setVisibility(View.GONE);
                        }
                    }
                });
            }
            catch (Exception e)
            {
                activity.runOnUiThread(() ->
                {
                    if (isAdded())
                    {
                        Toast.makeText(requireContext(),
                                "Error loading medications: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
            }
        }).start();
    }

    private void showEditDeleteMenu(View anchor)
    {
        PopupMenu menu = new PopupMenu(requireContext(), anchor);

        menu.getMenu().add("Edit");
        menu.getMenu().add("Delete");

        menu.setOnMenuItemClickListener(item ->
        {
            Toast.makeText(requireContext(),
                    item.getTitle() + " - coming soon",
                    Toast.LENGTH_SHORT).show();

            return true;
        });

        menu.show();
    }
}

