package com.example.vehiclerentalmanagement;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vehiclerentalmanagement.R;

import java.util.ArrayList;
import java.util.List;

public class VehicleAdapter extends RecyclerView.Adapter<VehicleAdapter.VehicleViewHolder> {

    private final List<Vehicle> fullVehicleList;      // All vehicles
    private List<Vehicle> filteredVehicleList;        // Filtered & displayed
    private OnItemActionListener listener;

    private String fuelFilter = "All Fuel Types";
    private String transmissionFilter = "All Transmissions";
    private String searchQuery = "";

    public interface OnItemActionListener {
        void onEditClick(Vehicle vehicle);
        void onDeleteClick(Vehicle vehicle);
    }

    public VehicleAdapter(List<Vehicle> vehicleList, OnItemActionListener listener) {
        this.fullVehicleList = new ArrayList<>(vehicleList);
        this.filteredVehicleList = new ArrayList<>(vehicleList);
        this.listener = listener;
    }

    @NonNull
    @Override
    public VehicleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_vehicle, parent, false);
        return new VehicleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VehicleViewHolder holder, int position) {
        Vehicle vehicle = filteredVehicleList.get(position);
        holder.name.setText(vehicle.getName());
        holder.type.setText(vehicle.getType());
        holder.price.setText("₹ " + vehicle.getPricePerDay() + "/day");
        holder.image.setImageResource(vehicle.getImageResourceId());

        holder.editButton.setOnClickListener(v -> {
            if (listener != null) listener.onEditClick(vehicle);
        });

        holder.deleteButton.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(vehicle);
        });
    }

    @Override
    public int getItemCount() {
        return filteredVehicleList.size();
    }

    // --- Add / Remove Vehicles ---
    public void addVehicle(Vehicle vehicle) {
        fullVehicleList.add(vehicle);
        applyFilters(fuelFilter, transmissionFilter, searchQuery);
    }

    public void removeVehicle(Vehicle vehicle) {
        fullVehicleList.remove(vehicle);
        applyFilters(fuelFilter, transmissionFilter, searchQuery);
    }

    // --- FILTERING ---
    public void applyFilters(String fuelFilter, String transmissionFilter, String searchQuery) {
        this.fuelFilter = fuelFilter;
        this.transmissionFilter = transmissionFilter;
        this.searchQuery = searchQuery == null ? "" : searchQuery.toLowerCase().trim();

        filteredVehicleList = new ArrayList<>();
        for (Vehicle v : fullVehicleList) {
            boolean matchesFuel = fuelFilter.equals("All Fuel Types") || v.getFuel().equalsIgnoreCase(fuelFilter);
            boolean matchesTransmission = transmissionFilter.equals("All Transmissions") || v.getTransmission().equalsIgnoreCase(transmissionFilter);
            boolean matchesSearch = v.getName().toLowerCase().contains(this.searchQuery);

            if (matchesFuel && matchesTransmission && matchesSearch) {
                filteredVehicleList.add(v);
            }
        }
        notifyDataSetChanged();
    }

    // --- ViewHolder ---
    public static class VehicleViewHolder extends RecyclerView.ViewHolder {
        TextView name, type, price;
        ImageView image, editButton, deleteButton;

        public VehicleViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.vehicle_name);
            type = itemView.findViewById(R.id.vehicle_type);
            price = itemView.findViewById(R.id.vehicle_price);
            image = itemView.findViewById(R.id.vehicle_image);
            editButton = itemView.findViewById(R.id.btn_edit);
            deleteButton = itemView.findViewById(R.id.btn_delete);
        }
    }
}
