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
    private List<Vehicle> vehicleList;
    private TextView vehicleCountTextView;
    private Button btnAddVehicle;
    private TextView filterFuelTypes;
    private TextView filterTransmissions;
    private EditText etSearch;

    private String selectedFuelFilter = "All Fuel Types";
    private String selectedTransmissionFilter = "All Transmissions";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recycler_view_vehicles);
        vehicleCountTextView = findViewById(R.id.vehicle_count);
        btnAddVehicle = findViewById(R.id.btn_add_vehicle);
        filterFuelTypes = findViewById(R.id.filter_fuel_types);
        filterTransmissions = findViewById(R.id.filter_transmissions);
        etSearch = findViewById(R.id.et_search);

        loadInitialData();

        adapter = new VehicleAdapter(vehicleList, this);
        recyclerView.setAdapter(adapter);

        updateVehicleCount();

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.applyFilters(selectedFuelFilter, selectedTransmissionFilter, s.toString());
            }

            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void afterTextChanged(Editable s) { }
        });

        btnAddVehicle.setOnClickListener(this::onAddVehicleClick);

        filterFuelTypes.setOnClickListener(v -> showFilterDialog(
                "Filter by Fuel Type",
                new String[]{"All Fuel Types", "Petrol", "Diesel", "Electric"},
                filterFuelTypes, true));

        filterTransmissions.setOnClickListener(v -> showFilterDialog(
                "Filter by Transmission",
                new String[]{"All Transmissions", "Manual", "Auto"},
                filterTransmissions, false));
    }

    // --- Dialog Listeners ---
    @Override
    public void onVehicleAddedToDatabase(Vehicle newVehicle) {
        adapter.addVehicle(newVehicle);
        updateVehicleCount();
        Toast.makeText(this, "Vehicle added to database! ID: " + newVehicle.getId(), Toast.LENGTH_LONG).show();
    }

    @Override
    public void onVehicleAddFailure(Exception e) {
        Toast.makeText(this, "Failed to add vehicle: " + e.getMessage(), Toast.LENGTH_LONG).show();
    }

    @Override
    public void onVehicleUpdated(Vehicle updatedVehicle) {
        adapter.applyFilters(selectedFuelFilter, selectedTransmissionFilter, etSearch.getText().toString());
        Toast.makeText(this, "Vehicle updated successfully", Toast.LENGTH_LONG).show();
    }

    @Override
    public void onVehicleUpdateFailed(Exception e) {
        Toast.makeText(this, "Failed to update vehicle: " + e.getMessage(), Toast.LENGTH_LONG).show();
    }

    @Override
    public void onDeletionConfirmed(Vehicle vehicle) {
        if (vehicle.getId() == null || vehicle.getId().isEmpty()) {
            Toast.makeText(this, "Vehicle ID missing, cannot delete from Firestore", Toast.LENGTH_LONG).show();
            return;
        }

        FirestoreManager firestoreManager = new FirestoreManager();
        firestoreManager.deleteVehicleFromFirestore(vehicle.getId(), new FirestoreManager.FirestoreCallback() {
            @Override
            public void onSuccess(String documentId) {
                adapter.removeVehicle(vehicle);
                updateVehicleCount();
                Toast.makeText(MainActivity.this, "Vehicle deleted successfully", Toast.LENGTH_LONG).show();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(MainActivity.this, "Failed to delete vehicle: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // --- Adapter Actions ---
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

    // --- Helpers ---
    private void showFilterDialog(String title, String[] items, TextView targetView, boolean isFuel) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title);
        builder.setItems(items, (dialog, which) -> {
            String selectedText = items[which];
            targetView.setText(selectedText);

            if (isFuel) selectedFuelFilter = selectedText;
            else selectedTransmissionFilter = selectedText;

            adapter.applyFilters(selectedFuelFilter, selectedTransmissionFilter, etSearch.getText().toString());
        });
        builder.show();
    }

    private void loadInitialData() {
        vehicleList = new ArrayList<>();
        vehicleList.add(new Vehicle("Royal Enfield Classic 350", "Bike", "Petrol", "Manual", "800", R.drawable.ic_image_placeholder));
        vehicleList.add(new Vehicle("Honda Activa 6G", "Scooter", "Petrol", "Auto", "400", R.drawable.ic_image_placeholder));
        vehicleList.add(new Vehicle("TVS Jupiter", "Scooter", "Petrol", "Auto", "350", R.drawable.ic_image_placeholder));
        vehicleList.add(new Vehicle("Ather 450x Pro", "Scooter", "Electric", "Auto", "600", R.drawable.ic_image_placeholder));
    }

    public void onAddVehicleClick(View view) {
        AddVehicleDialogFragment dialog = new AddVehicleDialogFragment();
        dialog.setListener(this);
        dialog.show(getSupportFragmentManager(), "AddVehicleDialog");
    }

    private void updateVehicleCount() {
        vehicleCountTextView.setText(vehicleList.size() + " vehicles");
    }
}
