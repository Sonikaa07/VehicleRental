package com.example.vehiclerentalmanagement;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

public class EditVehicleDialogFragment extends DialogFragment {

    private static final String ARG_VEHICLE = "vehicle_to_edit";
    private static final int PICK_IMAGE_REQUEST = 2;

    private Vehicle vehicleToEdit;
    private Uri selectedImageUri = null;
    private FirestoreManager firestoreManager;

    private EditText etVehicleName, etPrice;
    private TextView tvVehicleType, tvFuelType, tvTransmission, btnUploadImage;
    private ImageView ivCurrentImage;

    /** Interface to communicate back to MainActivity */
    public interface EditVehicleDialogListener {
        void onVehicleUpdated(Vehicle updatedVehicle);
        void onVehicleUpdateFailed(Exception e);
    }

    private EditVehicleDialogListener listener;

    public void setListener(EditVehicleDialogListener listener) {
        this.listener = listener;
    }

    /** Create a new instance of the dialog with the vehicle data */
    public static EditVehicleDialogFragment newInstance(Vehicle vehicle) {
        EditVehicleDialogFragment fragment = new EditVehicleDialogFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_VEHICLE, vehicle);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            vehicleToEdit = (Vehicle) getArguments().getSerializable(ARG_VEHICLE);
        }
        firestoreManager = new FirestoreManager();
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_edit_vehicle, null);
        builder.setView(view);

        // Initialize views
        etVehicleName = view.findViewById(R.id.et_vehicle_name);
        tvVehicleType = view.findViewById(R.id.tv_vehicle_type);
        tvFuelType = view.findViewById(R.id.tv_fuel_type);
        tvTransmission = view.findViewById(R.id.tv_transmission);
        etPrice = view.findViewById(R.id.et_price_per_day);
        btnUploadImage = view.findViewById(R.id.btn_upload_image);
        ivCurrentImage = view.findViewById(R.id.iv_current_image);
        Button btnSave = view.findViewById(R.id.btn_save);
        Button btnCancel = view.findViewById(R.id.btn_cancel);

        // Pre-fill current data
        if (vehicleToEdit != null) {
            etVehicleName.setText(vehicleToEdit.getName());
            tvVehicleType.setText(vehicleToEdit.getType());
            tvFuelType.setText(vehicleToEdit.getFuel());
            tvTransmission.setText(vehicleToEdit.getTransmission());
            etPrice.setText(vehicleToEdit.getPricePerDay());
            ivCurrentImage.setImageResource(R.drawable.ic_image_placeholder);
        }

        // Dropdowns
        tvVehicleType.setOnClickListener(v ->
                showSelectionDialog("Select Vehicle Type", new String[]{"Bike", "Scooter", "Car"}, tvVehicleType));

        tvFuelType.setOnClickListener(v ->
                showSelectionDialog("Select Fuel Type", new String[]{"Petrol", "Diesel", "Electric"}, tvFuelType));

        tvTransmission.setOnClickListener(v ->
                showSelectionDialog("Select Transmission", new String[]{"Manual", "Auto"}, tvTransmission));

        btnUploadImage.setOnClickListener(v -> openImageChooser());
        btnSave.setOnClickListener(v -> saveChanges());
        btnCancel.setOnClickListener(v -> dismiss());

        return builder.create();
    }

    /** Opens image picker */
    private void openImageChooser() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    /** Simple selection dialog for type/fuel/transmission */
    private void showSelectionDialog(String title, String[] items, TextView targetView) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle(title);
        builder.setItems(items, (dialog, which) -> {
            targetView.setText(items[which]);
            targetView.setTextColor(getResources().getColor(R.color.black));
        });
        builder.show();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();
            btnUploadImage.setText("Image Selected!");
            btnUploadImage.setTextColor(getResources().getColor(R.color.primary_green));
            ivCurrentImage.setImageURI(selectedImageUri);
        }
    }

    /** Called when Save button is pressed */
    private void saveChanges() {
        String name = etVehicleName.getText().toString().trim();
        String price = etPrice.getText().toString().trim();
        String vehicleType = tvVehicleType.getText().toString();
        String fuelType = tvFuelType.getText().toString();
        String transmission = tvTransmission.getText().toString();

        if (name.isEmpty() || price.isEmpty() || vehicleType.equals("Select type")
                || fuelType.equals("Select fuel") || transmission.equals("Select transmission")) {
            Toast.makeText(getContext(), "Please fill in all required fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Update local object
        vehicleToEdit.setName(name);
        vehicleToEdit.setPricePerDay(price);
        vehicleToEdit.setType(vehicleType);
        vehicleToEdit.setFuel(fuelType);
        vehicleToEdit.setTransmission(transmission);

        // 🔹 Update in Firestore
        firestoreManager.updateVehicleInFirestore(vehicleToEdit, new FirestoreManager.FirestoreCallback() {
            @Override
            public void onSuccess(String documentId) {
                Toast.makeText(getContext(), "Vehicle updated successfully.", Toast.LENGTH_SHORT).show();
                if (listener != null) listener.onVehicleUpdated(vehicleToEdit);
                dismiss();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(getContext(), "Failed to update vehicle: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                if (listener != null) listener.onVehicleUpdateFailed(e);
            }
        });
    }
}
