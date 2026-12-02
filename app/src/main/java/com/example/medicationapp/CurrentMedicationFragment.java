
package com.example.medicationapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;

import com.example.medicationapp.database.Medication;
import com.example.medicationapp.database.MedicationDatabase;

import java.util.List;

/** Screen 1: list of current medications. */
public class CurrentMedicationFragment extends Fragment
{
    private RecyclerView medicationRecyclerView;
    private MedicationAdapter medicationAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState)
    {
        return inflater.inflate(R.layout.fragment_current_medication, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState)
    {
        super.onViewCreated(view, savedInstanceState);

        medicationRecyclerView = view.findViewById(R.id.currentMedicationRecyclerView);
        medicationRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        // Add Medication
        view.findViewById(R.id.rowAddMedication).setOnClickListener(v ->
        {
            Intent intent = new Intent(requireContext(), AddMedicationActivity.class);
            startActivity(intent);
        });

        loadMedications();
    }

    private void loadMedications()
    {
        new Thread(() ->
        {
            MedicationDatabase db =
                    MedicationDatabase.getDatabase(requireContext());

            List<Medication> medications = db.medicationDao().getAllMedications();

            // Only display current medications
            medications.removeIf(medication -> !medication.isActive);

            if (getActivity() != null)
            {
                requireActivity().runOnUiThread(() ->
                {
                    if (isAdded())
                    {
                        medicationAdapter = new MedicationAdapter(requireContext(), medications);
                        medicationRecyclerView.setAdapter(medicationAdapter);
                    }
                });
            }
        }).start();
    }

    @Override
    public void onResume()
    {
        super.onResume();

        if (medicationRecyclerView != null)
        {
            loadMedications();
        }
    }

    /** Edit/Delete row menu, kept for the RecyclerView adapter's three-dot button. */
    @SuppressWarnings("unused")
    private void showEditDeleteMenu(View anchor)
    {
        PopupMenu menu = new PopupMenu(requireContext(), anchor);
        menu.getMenu().add("Edit");
        menu.getMenu().add("Delete");
        menu.setOnMenuItemClickListener(item ->
        {
            Toast.makeText(requireContext(), item.getTitle() + " - coming soon",
                    Toast.LENGTH_SHORT).show();
            return true;
        });
        menu.show();
    }
}

