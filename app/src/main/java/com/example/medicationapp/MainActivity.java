package com.example.medicationapp;

import android.content.pm.ApplicationInfo;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.room.Room;

import com.example.medicationapp.database.Medication;
import com.example.medicationapp.database.MedicationDao;
import com.example.medicationapp.database.MedicationDatabase;

import java.time.LocalDate;
import java.util.List;

/**
 * The single Activity that hosts every screen.
 * Screens are Fragments, so adding a new screen does NOT require
 * editing AndroidManifest.xml. Just create a Fragment and call showScreen().
 */
public class MainActivity extends AppCompatActivity {

    /**
     * Label used to pass the selected medication's database id between screens.
     *
     * IMPORTANT: the screen that SENDS the id and the screen that RECEIVES it must both use
     * this exact label, or the receiving screen gets no id. Always use this constant instead
     * of typing the text "medicationId" by hand, so a typo becomes a compile error.
     *
     * Sending (e.g. a list row click or a button on Medication Info):
     *     Intent intent = new Intent(context, RefillMedication.class);
     *     intent.putExtra(MainActivity.EXTRA_MEDICATION_ID, medication.id);
     *     startActivity(intent);
     *
     * Receiving (in the screen that was opened):
     *     int medicationId = getIntent().getIntExtra(MainActivity.EXTRA_MEDICATION_ID, -1);
     *     // -1 means no id was passed. Otherwise load it with
     *     // MedicationDatabase.getDatabase(this).medicationDao().getMedicationById(medicationId)
     *     // (on a background thread).
     */
    public static final String EXTRA_MEDICATION_ID = "medicationId";

    private static final String KEY_SHOWING_CURRENT = "showingCurrent";

    private Button currentButton;
    private Button pastButton;
    private boolean showingCurrent = true;

    static MedicationDatabase medDB;

    static List<Medication> current;
    static List<Medication> past;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        currentButton = findViewById(R.id.currentButton);
        pastButton = findViewById(R.id.pastButton);

        // Bottom tabs switch between the Current and Past medication lists
        currentButton.setOnClickListener(v -> showTab(true));
        pastButton.setOnClickListener(v -> showTab(false));

        medDB = Room.databaseBuilder(getApplicationContext(), MedicationDatabase.class, "MedDatabase")
                .allowMainThreadQueries()
                .fallbackToDestructiveMigration(true)
                .build();

        List<Medication> meds = medDB.medicationDao().getAllMedications();
        /*LocalDate today = LocalDate.now();
        for(Medication med : meds) {
            LocalDate
        }*/

        current = meds;
        past = meds;

        setUpTestShortcut();

        // First screen shown when the app opens
        if (savedInstanceState == null) {
            showTab(true);
        } else {
            // After rotation the FragmentManager restores the fragment itself;
            // just restore the highlighted tab to match it.
            updateTabHighlight(savedInstanceState.getBoolean(KEY_SHOWING_CURRENT, true));
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(KEY_SHOWING_CURRENT, showingCurrent);
    }

    /**
     * Show the Current (true) or Past (false) medication list.
     * Tapping the tab that is already showing does nothing.
     */
    private void showTab(boolean current) {
        Fragment visible = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
        boolean alreadyShowing = current
                ? visible instanceof CurrentMedicationFragment
                : visible instanceof PastMedicationFragment;

        if (!alreadyShowing) {
            showScreen(current ? new CurrentMedicationFragment() : new PastMedicationFragment(), false);
        }
        updateTabHighlight(current);
    }

    /** Selected tab is white, the other is grey, so the user can see which list is open. */
    private void updateTabHighlight(boolean current) {
        showingCurrent = current;
        int selected = ContextCompat.getColor(this, R.color.med_white);
        int unselected = ContextCompat.getColor(this, R.color.med_grey);
        currentButton.setBackgroundTintList(ColorStateList.valueOf(current ? selected : unselected));
        pastButton.setBackgroundTintList(ColorStateList.valueOf(current ? unselected : selected));
    }

    /**
     * TEMPORARY TEST SHORTCUT - REMOVE once the home list rows open Medication Info.
     * Debug builds only: long-press the "Medication" title to open Medication Info for the
     * first medication in the database, creating a "Test Medication" (5 left) if it is empty.
     */
    private void setUpTestShortcut() {
        boolean debuggable = (getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        if (!debuggable) {
            return;
        }
        findViewById(R.id.Title).setOnLongClickListener(v -> {
            new Thread(() -> {
                MedicationDao dao = MedicationDatabase.getDatabase(this).medicationDao();
                List<Medication> all = dao.getAllMedications();
                if (all.isEmpty()) {
                    Medication test = new Medication();
                    test.medicationName = "Test Medication";
                    test.medicationDose = 10;
                    test.medicationAmount = 5;
                    test.medicationUnit = "mg";
                    test.refillNotificationDays = 7;
                    test.startDate = LocalDate.now().toString();
                    test.isActive = true;
                    dao.insertMedication(test);
                    all = dao.getAllMedications();
                }
                int id = all.get(0).id;
                runOnUiThread(() -> startActivity(MedicationView.newIntent(this, id)));
            }).start();
            return true;
        });
    }

    /**
     * Swap the visible screen.
     *
     * @param fragment       the screen to show
     * @param addToBackStack true  = the phone's Back button returns to the previous screen
     *                       (use for screens like Add Medication);
     *                       false = replace without history (use for tab switches)
     */
    public void showScreen(Fragment fragment, boolean addToBackStack) {
        FragmentTransaction transaction = getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment);
        if (addToBackStack) {
            transaction.addToBackStack(null);
        }
        transaction.commit();
    }
}
