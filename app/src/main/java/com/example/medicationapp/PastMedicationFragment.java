
package com.example.medicationapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medicationapp.database.Medication;
import com.example.medicationapp.database.MedicationDatabase;

import java.util.List;

public class PastMedicationFragment extends Fragment
{
    private RecyclerView medicationRecyclerView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState)
    {
        return inflater.inflate(R.layout.fragment_past_medication,
                container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState)
    {
        super.onViewCreated(view, savedInstanceState);

        medicationRecyclerView =
                view.findViewById(R.id.pastMedicationRecyclerView);

        medicationRecyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext()));

        loadMedications();
    }

    private void loadMedications()
    {
        new Thread(() ->
        {
            MedicationDatabase db =
                    MedicationDatabase.getDatabase(requireContext());

            List<Medication> medications =
                    db.medicationDao().getAllMedications();

            // Only display past medications
            medications.removeIf(medication -> medication.isActive);

            if (getActivity() != null)
            {
                requireActivity().runOnUiThread(() ->
                {
                    if (isAdded())
                    {
                        MedicationAdapter adapter =
                                new MedicationAdapter(
                                        requireContext(), medications);

                        medicationRecyclerView.setAdapter(adapter);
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
}
