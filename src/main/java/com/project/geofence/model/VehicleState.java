package com.project.geofence.model;

import lombok.Data;

@Data
public class VehicleState {
    private String vehicleId;
    private double latitude;
    private double longitude;
    private long lastSeen;
    private String currentZone;
}
