package com.example.medicationapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medicationapp.database.Medication;

import org.w3c.dom.Text;

import java.util.List;

public class PastAdapter extends RecyclerView.Adapter<PastAdapter.Viewholder> {
    @NonNull
    @Override
    public Viewholder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.past_recycle, parent, false);
        return new Viewholder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Viewholder holder, int position) {
        Medication thisMed = pastMeds.get(position);

        TextView name = holder.name;
        TextView start = holder.started;
        TextView end = holder.ended;
        String medName = thisMed.medicationName;
        String medStart = "Date Started: " + thisMed.startDate;
        String medEnd = "Date Ended: " + thisMed.endDate;
        name.setText(medName);
        start.setText(medStart);
        end.setText(medEnd);
    }

    @Override
    public int getItemCount() {
        return pastMeds.size();
    }

    List<Medication> pastMeds;

    public PastAdapter(List<Medication> pastMeds) {
        this.pastMeds = pastMeds;
    }

    public static class Viewholder extends RecyclerView.ViewHolder {
        TextView name;
        TextView started;
        TextView ended;
        public Viewholder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.medName);
            started = itemView.findViewById(R.id.medStart);
            ended = itemView.findViewById(R.id.medEnded);
        }
    }
}
