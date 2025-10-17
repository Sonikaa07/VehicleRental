package com.example.vehiclerentalmanagement;

import android.util.Log;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class FirestoreManager {

    private static final String TAG = "FirestoreManager";
    private final FirebaseFirestore db;
    private static final String VEHICLES_COLLECTION = "vehicles";

    public interface FirestoreCallback {
        void onSuccess(String documentId);
        void onFailure(Exception e);
    }

    public interface FirestoreFetchCallback {
        void onSuccess(List<Vehicle> vehicles);
        void onFailure(Exception e);
    }

    public FirestoreManager() {
        db = FirebaseFirestore.getInstance();
    }

    public void getVehicles(FirestoreFetchCallback callback) {
        db.collection(VEHICLES_COLLECTION)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Vehicle> vehicleList = new ArrayList<>();
                    for (var document : queryDocumentSnapshots.getDocuments()) {
                        Vehicle vehicle = document.toObject(Vehicle.class);
                        if (vehicle != null) {
                            vehicle.setId(document.getId());
                            vehicleList.add(vehicle);
                        }
                    }
                    callback.onSuccess(vehicleList);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching vehicles: ", e);
                    callback.onFailure(e);
                });
    }

    public void addVehicleData(Vehicle vehicle, FirestoreCallback callback) {
        db.collection(VEHICLES_COLLECTION)
                .add(vehicle)
                .addOnSuccessListener(documentReference -> {
                    String id = documentReference.getId();
                    vehicle.setId(id);
                    callback.onSuccess(id);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error adding vehicle: ", e);
                    callback.onFailure(e);
                });
    }

    public void updateVehicleData(Vehicle vehicle, FirestoreCallback callback) {
        if (vehicle.getId() == null || vehicle.getId().isEmpty()) {
            callback.onFailure(new IllegalArgumentException("Vehicle ID is missing."));
            return;
        }

        Map<String, Object> vehicleData = new HashMap<>();
        vehicleData.put("name", vehicle.getName());
        vehicleData.put("type", vehicle.getType());
        vehicleData.put("fuel", vehicle.getFuel());
        vehicleData.put("transmission", vehicle.getTransmission());
        vehicleData.put("pricePerDay", vehicle.getPricePerDay());
        vehicleData.put("pickupLocation", vehicle.getPickupLocation());
        vehicleData.put("dropLocation", vehicle.getDropLocation());
        vehicleData.put("imageUrl", vehicle.getImageUrl());

        db.collection(VEHICLES_COLLECTION)
                .document(vehicle.getId())
                .update(vehicleData)
                .addOnSuccessListener(aVoid -> callback.onSuccess(vehicle.getId()))
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error updating vehicle: ", e);
                    callback.onFailure(e);
                });
    }

    public void deleteVehicleFromFirestore(String vehicleId, FirestoreCallback callback) {
        db.collection(VEHICLES_COLLECTION)
                .document(vehicleId)
                .delete()
                .addOnSuccessListener(aVoid -> callback.onSuccess(vehicleId))
                .addOnFailureListener(callback::onFailure);
    }
}