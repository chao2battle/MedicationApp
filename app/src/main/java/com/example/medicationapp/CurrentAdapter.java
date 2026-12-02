package com.example.medicationapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medicationapp.database.Medication;

import java.util.List;

public class CurrentAdapter extends RecyclerView.Adapter<CurrentAdapter.ViewHolder> {

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.current_recycle, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Medication thisMed = currentMeds.get(position);

        TextView name = holder.name;
        TextView dose = holder.dose;
        TextView amount = holder.amount;
        String medName = thisMed.medicationName;
        String medDose = "Dose: " + thisMed.medicationDose + " " + thisMed.medicationUnit;
        String medAmount = "Amount: " + thisMed.medicationAmount + " " + thisMed.medicationUnit;
        name.setText(medName);
        dose.setText(medDose);
        amount.setText(medAmount);
    }

    public void updateList(List<Medication> newList) {
        currentMeds = newList;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return currentMeds.size();
    }

    List<Medication> currentMeds;
    public CurrentAdapter(List<Medication> currentMeds) {
        this.currentMeds = currentMeds;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView name;
        TextView dose;
        TextView amount;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.medName);
            dose = itemView.findViewById(R.id.medDose);
            amount = itemView.findViewById(R.id.medAmount);
        }
    }
}
