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
import com.bumptech.glide.Glide;

public class EditVehicleDialogFragment extends DialogFragment {

    private static final String ARG_VEHICLE = "vehicle_to_edit";
    private static final int PICK_IMAGE_REQUEST = 2;

    private Vehicle vehicleToEdit;
    private Uri selectedImageUri = null;
    private FirestoreManager firestoreManager;
    private EditText etVehicleName, etPrice;
    private TextView tvVehicleType, tvFuelType, tvTransmission, btnUploadImage, tvPickupLocation, tvDropLocation;
    private ImageView ivCurrentImage;
    private EditVehicleDialogListener listener;

    public interface EditVehicleDialogListener {
        void onVehicleUpdated(Vehicle updatedVehicle);
        void onVehicleUpdateFailed(Exception e);
    }

    public void setListener(EditVehicleDialogListener listener) { this.listener = listener; }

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

        etVehicleName = view.findViewById(R.id.et_vehicle_name);
        tvVehicleType = view.findViewById(R.id.tv_vehicle_type);
        tvFuelType = view.findViewById(R.id.tv_fuel_type);
        tvTransmission = view.findViewById(R.id.tv_transmission);
        etPrice = view.findViewById(R.id.et_price_per_day);
        btnUploadImage = view.findViewById(R.id.btn_upload_image);
        ivCurrentImage = view.findViewById(R.id.iv_current_image);
        tvPickupLocation = view.findViewById(R.id.tv_pickup_location_edit);
        tvDropLocation = view.findViewById(R.id.tv_drop_location_edit);
        Button btnSave = view.findViewById(R.id.btn_save);
        Button btnCancel = view.findViewById(R.id.btn_cancel);

        if (vehicleToEdit != null) {
            etVehicleName.setText(vehicleToEdit.getName());
            tvVehicleType.setText(vehicleToEdit.getType());
            tvFuelType.setText(vehicleToEdit.getFuel());
            tvTransmission.setText(vehicleToEdit.getTransmission());
            etPrice.setText(vehicleToEdit.getPricePerDay());
            tvPickupLocation.setText(vehicleToEdit.getPickupLocation());
            tvDropLocation.setText(vehicleToEdit.getDropLocation());

            Glide.with(this)
                    .load(vehicleToEdit.getImageUrl())
                    .placeholder(R.drawable.ic_image_placeholder)
                    .into(ivCurrentImage);
        }

        tvVehicleType.setOnClickListener(v -> showSelectionDialog("Select Vehicle Type", new String[]{"Bike", "Scooter", "Car"}, tvVehicleType));
        tvFuelType.setOnClickListener(v -> showSelectionDialog("Select Fuel Type", new String[]{"Petrol", "Diesel", "Electric"}, tvFuelType));
        tvTransmission.setOnClickListener(v -> showSelectionDialog("Select Transmission", new String[]{"Manual", "Auto"}, tvTransmission));
        final String[] locations = {"Manipal", "Udupi", "Kundapur", "Sastan", "Brahmavar", "Karkala", "Bailur", "Kota"};
        tvPickupLocation.setOnClickListener(v -> showSelectionDialog("Select Pickup Location", locations, tvPickupLocation));
        tvDropLocation.setOnClickListener(v -> showSelectionDialog("Select Drop Location", locations, tvDropLocation));

        btnUploadImage.setOnClickListener(v -> openImageChooser());
        btnSave.setOnClickListener(v -> saveChanges());
        btnCancel.setOnClickListener(v -> dismiss());

        return builder.create();
    }

    private void saveChanges() {
        String name = etVehicleName.getText().toString().trim();
        String price = etPrice.getText().toString().trim();
        String vehicleType = tvVehicleType.getText().toString();
        String fuelType = tvFuelType.getText().toString();
        String transmission = tvTransmission.getText().toString();
        String pickupLocation = tvPickupLocation.getText().toString();
        String dropLocation = tvDropLocation.getText().toString();

        if (name.isEmpty() || price.isEmpty() || vehicleType.equals("Select type")
                || fuelType.equals("Select fuel") || transmission.equals("Select transmission")
                || pickupLocation.isEmpty() || pickupLocation.equals("Pickup Location *")
                || dropLocation.isEmpty() || dropLocation.equals("Drop Location *")) {
            Toast.makeText(getContext(), "Please fill in all required fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(getContext(), "Saving changes...", Toast.LENGTH_SHORT).show();

        vehicleToEdit.setName(name);
        vehicleToEdit.setPricePerDay(price);
        vehicleToEdit.setType(vehicleType);
        vehicleToEdit.setFuel(fuelType);
        vehicleToEdit.setTransmission(transmission);
        vehicleToEdit.setPickupLocation(pickupLocation);
        vehicleToEdit.setDropLocation(dropLocation);

        if (selectedImageUri != null) {
            String uploadPreset = "android_uploads"; // Use the name of your unsigned preset
            CloudinaryManager.uploadImage(selectedImageUri, uploadPreset, new CloudinaryManager.CloudinaryUploadCallback() {
                @Override
                public void onSuccess(String newImageUrl) {
                    vehicleToEdit.setImageUrl(newImageUrl);
                    updateVehicleInFirestore(vehicleToEdit);
                }
                @Override
                public void onFailure(Exception e) {
                    Toast.makeText(getContext(), "Image upload failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        } else {
            // No new image was selected, so just update the existing data
            updateVehicleInFirestore(vehicleToEdit);
        }
    }

    private void updateVehicleInFirestore(Vehicle vehicle) {
        firestoreManager.updateVehicleData(vehicle, new FirestoreManager.FirestoreCallback() {
            @Override
            public void onSuccess(String documentId) {
                if (listener != null) listener.onVehicleUpdated(vehicle);
                dismiss();
            }
            @Override
            public void onFailure(Exception e) {
                if (listener != null) listener.onVehicleUpdateFailed(e);
            }
        });
    }

    private void openImageChooser() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    private void showSelectionDialog(String title, String[] items, TextView targetView) {
        new AlertDialog.Builder(getContext())
                .setTitle(title)
                .setItems(items, (dialog, which) -> {
                    targetView.setText(items[which]);
                    targetView.setTextColor(getResources().getColor(R.color.black));
                })
                .show();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();
            btnUploadImage.setText("New Image Selected!");
            btnUploadImage.setTextColor(getResources().getColor(R.color.primary_green));
            ivCurrentImage.setImageURI(selectedImageUri);
        }
    }
}