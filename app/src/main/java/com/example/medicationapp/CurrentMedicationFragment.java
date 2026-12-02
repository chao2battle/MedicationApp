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

import com.example.medicationapp.database.Medication;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

/** Screen 1: list of current medications (UI only, no real data yet). */
public class CurrentMedicationFragment extends Fragment {

    FloatingActionButton addItem;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_current_medication, container, false);

        RecyclerView currentMeds = view.findViewById(R.id.CurrentRecycleView);
        currentMeds.setLayoutManager(new LinearLayoutManager(getContext()));
        CurrentAdapter cAdapter = new CurrentAdapter(MainActivity.current);
        currentMeds.setAdapter(cAdapter);

        addItem = view.findViewById(R.id.AddMedication);
        addItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Medication temp = new Medication();
                temp.medicationName = "name";
                temp.medicationDose = 10;
                temp.medicationAmount = 100;
                temp.medicationUnit = "mg";
                MainActivity.medDB.medicationDao().insertMedication(temp);
                MainActivity.current = MainActivity.medDB.medicationDao().getAllMedications();
                cAdapter.updateList(MainActivity.current);
            }
        });

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Current/Past tab switching now lives in MainActivity (currentButton/pastButton).
        // The old fixed rows (btnMore1..3, rowAddMedication, tabPast) were removed from the
        // layout in the RecyclerView update, so their click wiring was removed here too.
    }

    /** Edit/Delete row menu, kept for the RecyclerView adapter's three-dot button. */
    @SuppressWarnings("unused")
    private void showEditDeleteMenu(View anchor) {
        PopupMenu menu = new PopupMenu(requireContext(), anchor);
        menu.getMenu().add("Edit");
        menu.getMenu().add("Delete");
        menu.setOnMenuItemClickListener(item -> {
            Toast.makeText(requireContext(), item.getTitle() + " - coming soon",
                    Toast.LENGTH_SHORT).show();
            return true;
        });
        menu.show();
    }

}
