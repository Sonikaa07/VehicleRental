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

// NEW Import for Firestore Callback
import com.example.vehiclerentalmanagement.FirestoreManager.FirestoreCallback;


public class AddVehicleDialogFragment extends DialogFragment {

    public interface AddVehicleDialogListener {
        // UPDATED INTERFACE to handle asynchronous database result
        void onVehicleAddedToDatabase(Vehicle newVehicle);
        void onVehicleAddFailure(Exception e);
    }

    private AddVehicleDialogListener listener;
    private FirestoreManager firestoreManager; // <-- NEW Member Variable

    // Hold references to the TextViews to update their text
    private TextView tvVehicleType;
    private TextView tvFuelType;
    private TextView tvTransmission;
    private static final int PICK_IMAGE_REQUEST = 1;
    private Uri selectedImageUri = null;
    private TextView btnUploadImage;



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

        // Initialize Firestore Manager here
        firestoreManager = new FirestoreManager(); // <-- NEW Initialization

        // UI Components
        EditText etVehicleName = view.findViewById(R.id.et_vehicle_name);
        EditText etPrice = view.findViewById(R.id.et_price_per_day);
        TextView btnUploadImage = view.findViewById(R.id.btn_upload_image);

        btnUploadImage.setOnClickListener(v -> openGallery());

        // Find and store references to the dropdown TextViews
        tvVehicleType = view.findViewById(R.id.tv_vehicle_type);
        tvFuelType = view.findViewById(R.id.tv_fuel_type);
        tvTransmission = view.findViewById(R.id.tv_transmission);

        ImageView btnClose = view.findViewById(R.id.btn_close_dialog);
        Button btnCancel = view.findViewById(R.id.btn_cancel);
        Button btnAdd = view.findViewById(R.id.btn_add);

        // Functionality for Closing
        btnClose.setOnClickListener(v -> dismiss());
        btnCancel.setOnClickListener(v -> dismiss());

        // Set Click Listeners for Dropdowns (Unchanged)
        tvVehicleType.setOnClickListener(v -> showSelectionDialog(
                "Select Vehicle Type",
                new String[]{"Bike", "Scooter"},
                tvVehicleType));

        tvFuelType.setOnClickListener(v -> showSelectionDialog(
                "Select Fuel Type",
                new String[]{"Petrol","Electric"},
                tvFuelType));

        tvTransmission.setOnClickListener(v -> showSelectionDialog(
                "Select Transmission",
                new String[]{"Manual", "Auto"},
                tvTransmission));
        // END Dropdowns

        btnAdd.setOnClickListener(v -> {
            String name = etVehicleName.getText().toString().trim();
            String price = etPrice.getText().toString().trim();
            String vehicleType = tvVehicleType.getText().toString();
            String fuelType = tvFuelType.getText().toString();
            String transmission = tvTransmission.getText().toString();

            if (name.isEmpty() || price.isEmpty() || vehicleType.equals("Select type") || fuelType.equals("Select fuel") || transmission.equals("Select transmission")) {
                Toast.makeText(getContext(), "Please fill in all required fields.", Toast.LENGTH_SHORT).show();
                return;
            }

            Vehicle newVehicle = new Vehicle(
                    name,
                    vehicleType,
                    fuelType,
                    transmission,
                    price,
                    R.drawable.ic_image_placeholder
            );

            // ----------------------------------------------------
            // **REPLACING LOCAL LIST ADD WITH FIREBASE ADD**
            // ----------------------------------------------------
            if (listener != null) {
                // Call the Firestore Manager with a callback to handle the asynchronous result
                firestoreManager.addVehicleToFirestore(newVehicle, new FirestoreCallback() {
                    @Override
                    public void onSuccess(String documentId) {
                        newVehicle.setId(documentId); // Assign the generated Firestore ID
                        // Notify MainActivity of success
                        listener.onVehicleAddedToDatabase(newVehicle);
                        dismiss(); // Close dialog on success
                    }

                    @Override
                    public void onFailure(Exception e) {
                        // Notify MainActivity of failure
                        listener.onVehicleAddFailure(e);
                        dismiss(); // Close dialog on failure
                    }
                });
            }
        });

        Dialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        return dialog;
    }

    private void openGallery()
    {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    /**
     * Helper method to show an AlertDialog with a list of selectable items.
     */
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

            if (btnUploadImage != null) {
                btnUploadImage.setText("Image Selected!");
                btnUploadImage.setTextColor(getResources().getColor(R.color.primary_green));
            }
            Toast.makeText(getContext(), "Image selected successfully.", Toast.LENGTH_SHORT).show();
        }
    }
}