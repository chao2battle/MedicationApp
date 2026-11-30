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

/** Screen 1: list of current medications (UI only, no real data yet). */
public class CurrentMedicationFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_current_medication, container, false);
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
