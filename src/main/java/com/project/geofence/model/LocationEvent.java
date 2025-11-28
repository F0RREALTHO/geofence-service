package com.project.geofence.model;

import lombok.Data;

@Data
public class LocationEvent {
    private String vehicleId;
    private double latitude;
    private double longitude;
    private long timestamp;
}
