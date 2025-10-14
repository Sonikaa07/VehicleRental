package com.example.vehiclerentalmanagement;

import java.io.Serializable;

public class Vehicle implements Serializable {

    private String id; // Firestore Document ID
    private String name;
    private String type;
    private String fuel;
    private String transmission;
    private String pricePerDay;
    private int imageResourceId; // Resource ID for default image

    // Default constructor (required for Firestore)
    public Vehicle() { }

    // Parameterized constructor
    public Vehicle(String name, String type, String fuel, String transmission, String pricePerDay, int imageResourceId) {
        this.name = name;
        this.type = type;
        this.fuel = fuel;
        this.transmission = transmission;
        this.pricePerDay = pricePerDay;
        this.imageResourceId = imageResourceId;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getFuel() {
        return fuel;
    }

    public void setFuel(String fuel) {
        this.fuel = fuel;
    }

    public String getTransmission() {
        return transmission;
    }

    public void setTransmission(String transmission) {
        this.transmission = transmission;
    }

    public String getPricePerDay() {
        return pricePerDay;
    }

    public void setPricePerDay(String pricePerDay) {
        this.pricePerDay = pricePerDay;
    }

    public int getImageResourceId() {
        return imageResourceId;
    }

    public void setImageResourceId(int imageResourceId) {
        this.imageResourceId = imageResourceId;
    }
}
