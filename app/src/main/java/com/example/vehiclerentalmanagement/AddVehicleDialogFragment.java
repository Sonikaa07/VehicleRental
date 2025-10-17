package com.example.vehiclerentalmanagement;

import android.app.Activity;
import android.app.AlertDialog;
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
import androidx.fragment.app.DialogFragment;
import com.example.vehiclerentalmanagement.FirestoreManager.FirestoreCallback;

public class AddVehicleDialogFragment extends DialogFragment {

    public interface AddVehicleDialogListener {
        void onVehicleAddedToDatabase(Vehicle newVehicle);
        void onVehicleAddFailure(Exception e);
    }

    private AddVehicleDialogListener listener;
    private FirestoreManager firestoreManager;
    private TextView tvVehicleType, tvFuelType, tvTransmission, btnUploadImage, tvPickupLocation, tvDropLocation;
    private static final int PICK_IMAGE_REQUEST = 1;
    private Uri selectedImageUri = null;

    public void setListener(AddVehicleDialogListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_add_vehicle, null);
        builder.setView(view);

        firestoreManager = new FirestoreManager();

        EditText etVehicleName = view.findViewById(R.id.et_vehicle_name);
        EditText etPrice = view.findViewById(R.id.et_price_per_day);
        btnUploadImage = view.findViewById(R.id.btn_upload_image);
        tvVehicleType = view.findViewById(R.id.tv_vehicle_type);
        tvFuelType = view.findViewById(R.id.tv_fuel_type);
        tvTransmission = view.findViewById(R.id.tv_transmission);
        tvPickupLocation = view.findViewById(R.id.tv_pickup_location);
        tvDropLocation = view.findViewById(R.id.tv_drop_location);
        ImageView btnClose = view.findViewById(R.id.btn_close_dialog);
        Button btnCancel = view.findViewById(R.id.btn_cancel);
        Button btnAdd = view.findViewById(R.id.btn_add);

        btnUploadImage.setOnClickListener(v -> openGallery());
        btnClose.setOnClickListener(v -> dismiss());
        btnCancel.setOnClickListener(v -> dismiss());

        tvVehicleType.setOnClickListener(v -> showSelectionDialog("Select Vehicle Type", new String[]{"Bike", "Scooter"}, tvVehicleType));
        tvFuelType.setOnClickListener(v -> showSelectionDialog("Select Fuel Type", new String[]{"Petrol", "Electric"}, tvFuelType));
        tvTransmission.setOnClickListener(v -> showSelectionDialog("Select Transmission", new String[]{"Manual", "Auto"}, tvTransmission));

        final String[] locations = {"Manipal", "Udupi", "Kundapur", "Sastan", "Brahmavar", "Karkala", "Bailur", "Kota"};
        tvPickupLocation.setOnClickListener(v -> showSelectionDialog("Select Pickup Location", locations, tvPickupLocation));
        tvDropLocation.setOnClickListener(v -> showSelectionDialog("Select Drop Location", locations, tvDropLocation));

        btnAdd.setOnClickListener(v -> {
            String name = etVehicleName.getText().toString().trim();
            String price = etPrice.getText().toString().trim();
            String vehicleType = tvVehicleType.getText().toString();
            String fuelType = tvFuelType.getText().toString();
            String transmission = tvTransmission.getText().toString();
            String pickupLocation = tvPickupLocation.getText().toString();
            String dropLocation = tvDropLocation.getText().toString();

            if (name.isEmpty() || price.isEmpty() || vehicleType.equals("Select type")
                    || fuelType.equals("Select fuel") || transmission.equals("Select transmission")
                    || pickupLocation.equals("Pickup Location") || dropLocation.equals("Drop Location")) {
                Toast.makeText(getContext(), "Please fill in all required fields.", Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(getContext(), "Adding vehicle...", Toast.LENGTH_SHORT).show();

            if (selectedImageUri != null) {
                String uploadPreset = "vehicle_uploads"; // Use the name of your unsigned preset
                CloudinaryManager.uploadImage(selectedImageUri, uploadPreset, new CloudinaryManager.CloudinaryUploadCallback() {
                    @Override
                    public void onSuccess(String imageUrl) {
                        Vehicle newVehicle = new Vehicle(name, vehicleType, fuelType, transmission, price, imageUrl, pickupLocation, dropLocation);
                        saveVehicleToFirestore(newVehicle);
                    }
                    @Override
                    public void onFailure(Exception e) {
                        Toast.makeText(getContext(), "Image upload failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
            } else {
                // If no image is selected, save with an empty URL string
                Vehicle newVehicle = new Vehicle(name, vehicleType, fuelType, transmission, price, "", pickupLocation, dropLocation);
                saveVehicleToFirestore(newVehicle);
            }
        });

        Dialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        return dialog;
    }

    private void saveVehicleToFirestore(Vehicle vehicle) {
        if (listener != null) {
            firestoreManager.addVehicleData(vehicle, new FirestoreCallback() {
                @Override
                public void onSuccess(String documentId) {
                    listener.onVehicleAddedToDatabase(vehicle);
                    dismiss();
                }
                @Override
                public void onFailure(Exception e) {
                    listener.onVehicleAddFailure(e);
                    dismiss();
                }
            });
        }
    }

    private void openGallery() {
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
            if (btnUploadImage != null) {
                btnUploadImage.setText("Image Selected!");
                btnUploadImage.setTextColor(getResources().getColor(R.color.primary_green));
            }
        }
    }
}