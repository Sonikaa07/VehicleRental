package com.example.vehiclerentalmanagement;

import android.util.Log;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;
import java.util.HashMap;
import java.util.Map;

public class FirestoreManager {

    private static final String TAG = "FirestoreManager";
    private final FirebaseFirestore db;
    private static final String VEHICLES_COLLECTION = "vehicles";

    // Interface for handling asynchronous results
    public interface FirestoreCallback {
        void onSuccess(String documentId);
        void onFailure(Exception e);
    }

    public FirestoreManager() {
        db = FirebaseFirestore.getInstance();
    }

    /** 🔹 Adds a new vehicle to Firestore and stores its generated document ID in the Vehicle object */
    public void addVehicleToFirestore(Vehicle vehicle, FirestoreCallback callback) {
        Map<String, Object> vehicleData = new HashMap<>();
        vehicleData.put("name", vehicle.getName());
        vehicleData.put("type", vehicle.getType());
        vehicleData.put("fuel", vehicle.getFuel());
        vehicleData.put("transmission", vehicle.getTransmission());
        vehicleData.put("pricePerDay", vehicle.getPricePerDay());
        vehicleData.put("imageResourceId", vehicle.getImageResourceId());
        vehicleData.put("isAvailable", true);
        vehicleData.put("createdAt", FieldValue.serverTimestamp());

        db.collection(VEHICLES_COLLECTION)
                .add(vehicleData)
                .addOnSuccessListener(documentReference -> {
                    String id = documentReference.getId();
                    vehicle.setId(id); // ✅ Save generated Firestore ID to vehicle object
                    Log.d(TAG, "Vehicle added with ID: " + id);
                    callback.onSuccess(id);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error adding vehicle: ", e);
                    callback.onFailure(e);
                });
    }

    /** 🔹 Updates an existing vehicle in Firestore */
    public void updateVehicleInFirestore(Vehicle vehicle, FirestoreCallback callback) {
        if (vehicle.getId() == null || vehicle.getId().isEmpty()) {
            callback.onFailure(new IllegalArgumentException("Vehicle ID is missing — cannot update."));
            return;
        }

        Map<String, Object> vehicleData = new HashMap<>();
        vehicleData.put("name", vehicle.getName());
        vehicleData.put("type", vehicle.getType());
        vehicleData.put("fuel", vehicle.getFuel());
        vehicleData.put("transmission", vehicle.getTransmission());
        vehicleData.put("pricePerDay", vehicle.getPricePerDay());
        vehicleData.put("imageResourceId", vehicle.getImageResourceId());

        db.collection(VEHICLES_COLLECTION)
                .document(vehicle.getId())
                .update(vehicleData)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Vehicle updated successfully: " + vehicle.getId());
                    callback.onSuccess(vehicle.getId());
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error updating vehicle: ", e);
                    callback.onFailure(e);
                });
    }

    /** 🔹 Deletes a vehicle from Firestore */
    public void deleteVehicleFromFirestore(String vehicleId, FirestoreCallback callback) {
        db.collection(VEHICLES_COLLECTION)
                .document(vehicleId)
                .delete()
                .addOnSuccessListener(aVoid -> callback.onSuccess(vehicleId))
                .addOnFailureListener(callback::onFailure);
    }
}
