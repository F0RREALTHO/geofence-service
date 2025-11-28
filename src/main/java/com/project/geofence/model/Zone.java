package com.project.geofence.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Zone {
    private String name;
    private double latitude;
    private double longitude;
    private double radius;
}
