package com.example.vehiclerentalmanagement;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity
        implements AddVehicleDialogFragment.AddVehicleDialogListener,
        EditVehicleDialogFragment.EditVehicleDialogListener,
        DeleteConfirmationDialogFragment.DeleteConfirmationListener,
        VehicleAdapter.OnItemActionListener {

    private RecyclerView recyclerView;
    private VehicleAdapter adapter;
    private TextView vehicleCountTextView;
    private EditText etSearch;
    private FirestoreManager firestoreManager;

    private String selectedFuelFilter = "All Fuel Types";
    private String selectedTransmissionFilter = "All Transmissions";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // --- ☁️ ADD THIS BLOCK TO INITIALIZE CLOUDINARY ☁️ ---
        // Replace placeholders with your actual credentials from your Cloudinary dashboard.
        String cloudName = "djsd0boai";
        String apiKey = "489119765775874";
        String apiSecret = "D2c6r6sI7pBN7nffiOFoy6pQjpM";
        CloudinaryManager.init(getApplicationContext(), cloudName, apiKey, apiSecret);
        // ----------------------------------------------------

        // --- View Initialization ---
        recyclerView = findViewById(R.id.recycler_view_vehicles);
        vehicleCountTextView = findViewById(R.id.vehicle_count);
        Button btnAddVehicle = findViewById(R.id.btn_add_vehicle);
        TextView filterFuelTypes = findViewById(R.id.filter_fuel_types);
        TextView filterTransmissions = findViewById(R.id.filter_transmissions);
        etSearch = findViewById(R.id.et_search);

        // --- Setup ---
        firestoreManager = new FirestoreManager();
        adapter = new VehicleAdapter(new ArrayList<>(), this);
        recyclerView.setAdapter(adapter);

        // --- Fetch Initial Data from Cloud ---
        fetchVehiclesFromFirestore();

        // --- Event Listeners ---
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.applyFilters(selectedFuelFilter, selectedTransmissionFilter, s.toString());
                updateVehicleCount();
            }
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void afterTextChanged(Editable s) { }
        });

        btnAddVehicle.setOnClickListener(this::onAddVehicleClick);
        filterFuelTypes.setOnClickListener(v -> showFilterDialog("Filter by Fuel Type", new String[]{"All Fuel Types", "Petrol",  "Electric"}, filterFuelTypes, true));
        filterTransmissions.setOnClickListener(v -> showFilterDialog("Filter by Transmission", new String[]{"All Transmissions", "Manual", "Auto"}, filterTransmissions, false));
    }

    // ... (the rest of your MainActivity code remains unchanged)
    private void fetchVehiclesFromFirestore() {
        firestoreManager.getVehicles(new FirestoreManager.FirestoreFetchCallback() {
            @Override
            public void onSuccess(List<Vehicle> vehicles) {
                adapter.setVehicles(vehicles);
                updateVehicleCount();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(MainActivity.this, "Error fetching data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onVehicleAddedToDatabase(Vehicle newVehicle) {
        adapter.addVehicle(newVehicle);
        updateVehicleCount();
        Toast.makeText(this, newVehicle.getName() + " added!", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onVehicleAddFailure(Exception e) {
        Toast.makeText(this, "Failed to add vehicle: " + e.getMessage(), Toast.LENGTH_LONG).show();
    }

    @Override
    public void onVehicleUpdated(Vehicle updatedVehicle) {
        adapter.updateVehicle(updatedVehicle);
        Toast.makeText(this, "Vehicle updated successfully", Toast.LENGTH_LONG).show();
    }

    @Override
    public void onVehicleUpdateFailed(Exception e) {
        Toast.makeText(this, "Failed to update vehicle: " + e.getMessage(), Toast.LENGTH_LONG).show();
    }

    @Override
    public void onDeletionConfirmed(Vehicle vehicle) {
        if (vehicle.getId() == null || vehicle.getId().isEmpty()) {
            Toast.makeText(this, "Cannot delete, vehicle ID is missing.", Toast.LENGTH_LONG).show();
            return;
        }

        firestoreManager.deleteVehicleFromFirestore(vehicle.getId(), new FirestoreManager.FirestoreCallback() {
            @Override
            public void onSuccess(String documentId) {
                adapter.removeVehicle(vehicle);
                updateVehicleCount();
                Toast.makeText(MainActivity.this, "Vehicle deleted", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(MainActivity.this, "Failed to delete: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onEditClick(Vehicle vehicle) {
        EditVehicleDialogFragment dialog = EditVehicleDialogFragment.newInstance(vehicle);
        dialog.setListener(this);
        dialog.show(getSupportFragmentManager(), "EditVehicleDialog");
    }

    @Override
    public void onDeleteClick(Vehicle vehicle) {
        DeleteConfirmationDialogFragment dialog = DeleteConfirmationDialogFragment.newInstance(vehicle);
        dialog.setListener(this);
        dialog.show(getSupportFragmentManager(), "DeleteConfirmationDialog");
    }

    private void showFilterDialog(String title, String[] items, TextView targetView, boolean isFuel) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setItems(items, (dialog, which) -> {
                    String selectedText = items[which];
                    targetView.setText(selectedText);

                    if (isFuel) selectedFuelFilter = selectedText;
                    else selectedTransmissionFilter = selectedText;

                    adapter.applyFilters(selectedFuelFilter, selectedTransmissionFilter, etSearch.getText().toString());
                    updateVehicleCount();
                })
                .show();
    }

    public void onAddVehicleClick(View view) {
        AddVehicleDialogFragment dialog = new AddVehicleDialogFragment();
        dialog.setListener(this);
        dialog.show(getSupportFragmentManager(), "AddVehicleDialog");
    }

    private void updateVehicleCount() {
        if (adapter != null) {
            int count = adapter.getItemCount();
            vehicleCountTextView.setText(count + (count == 1 ? " vehicle" : " vehicles"));
        }
    }
}