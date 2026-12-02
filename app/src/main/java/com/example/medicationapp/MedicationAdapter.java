
package com.example.medicationapp;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medicationapp.database.Medication;
import com.example.medicationapp.database.MedicationDatabase;

import java.util.List;

public class MedicationAdapter extends RecyclerView.Adapter<MedicationAdapter.MedicationViewHolder>
{
    private Context context;
    private List<Medication> medicationList;

    public MedicationAdapter(Context context, List<Medication> medicationList)
    {
        this.context = context;
        this.medicationList = medicationList;
    }

    @NonNull
    @Override
    public MedicationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
    {
        View view = LayoutInflater.from(context).inflate(
                R.layout.item_medication, parent, false);

        return new MedicationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MedicationViewHolder holder, int position)
    {
        Medication medication = medicationList.get(position);

        holder.medicationName.setText(medication.medicationName);
        holder.medicationDose.setText("Dose: " + medication.medicationDose +" "+medication.medicationUnit);
        holder.medicationAmount.setText("Amount: " + medication.medicationAmount);

        // Open medication information page
        holder.medicationName.setOnClickListener(v ->
        {
            context.startActivity(
                    MedicationView.newIntent(context, medication.id));
        });

        holder.moreButton.setOnClickListener(v ->
        {
            PopupMenu menu = new PopupMenu(context, holder.moreButton);

            menu.getMenu().add("Edit");
            menu.getMenu().add("Delete");

            menu.setOnMenuItemClickListener(item ->
            {
                if (item.getTitle().equals("Edit"))
                {
                    Toast.makeText(context,
                            "Edit - coming soon",
                            Toast.LENGTH_SHORT).show();
                }
                else if (item.getTitle().equals("Delete"))
                {
                    showDeleteConfirmation(medication, holder.getAdapterPosition());
                }

                return true;
            });

            menu.show();
        });
    }

    private void showDeleteConfirmation(Medication medication, int position)
    {
        new AlertDialog.Builder(context)
                .setTitle("Delete Medication")
                .setMessage("Are you sure you want to delete " + medication.medicationName + "?")
                .setPositiveButton("Delete", (dialog, which) ->
                {
                    new Thread(() ->
                    {
                        MedicationDatabase db =
                                MedicationDatabase.getDatabase(context);

                        if (!medication.isActive)
                        {
                            // Permanently delete a past medication
                            db.medicationDao().deleteMedication(medication);
                        }
                        else
                        {
                            // Move an active medication to past medications
                            medication.isActive = false;
                            db.medicationDao().updateMedication(medication);
                        }

                        ((android.app.Activity) context).runOnUiThread(() ->
                        {
                            medicationList.remove(medication);
                            notifyItemRemoved(position);

                            Toast.makeText(context,
                                    "Medication deleted",
                                    Toast.LENGTH_SHORT).show();
                        });
                    }).start();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public int getItemCount()
    {
        return medicationList.size();
    }

    public static class MedicationViewHolder extends RecyclerView.ViewHolder
    {
        TextView medicationName;
        TextView medicationDose;
        TextView medicationAmount;
        ImageButton moreButton;

        public MedicationViewHolder(@NonNull View itemView)
        {
            super(itemView);

            medicationName = itemView.findViewById(R.id.tvMedName);
            medicationDose = itemView.findViewById(R.id.tvDose);
            medicationAmount = itemView.findViewById(R.id.tvAmount);
            moreButton = itemView.findViewById(R.id.btnMore);
        }
    }
}
