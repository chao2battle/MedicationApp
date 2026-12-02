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

/** Screen 2: list of past medications (UI only, no real data yet). */
public class PastMedicationFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_past_medication, container, false);

        RecyclerView pastMeds = view.findViewById(R.id.PastRecyclerView);
        pastMeds.setLayoutManager(new LinearLayoutManager(getContext()));
        PastAdapter pAdapter = new PastAdapter(MainActivity.past);
        pastMeds.setAdapter(pAdapter);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Current/Past tab switching now lives in MainActivity (currentButton/pastButton).
        // The old fixed rows (btnMore1..3, tabCurrent) were removed from the layout in the
        // RecyclerView update, so their click wiring was removed here too.
    }

    /** Delete row menu, kept for the RecyclerView adapter's three-dot button. */
    @SuppressWarnings("unused")
    private void showDeleteMenu(View anchor) {
        PopupMenu menu = new PopupMenu(requireContext(), anchor);
        menu.getMenu().add("Delete");
        menu.setOnMenuItemClickListener(item -> {
            Toast.makeText(requireContext(), "Delete - coming soon", Toast.LENGTH_SHORT).show();
            return true;
        });
        menu.show();
    }
}
