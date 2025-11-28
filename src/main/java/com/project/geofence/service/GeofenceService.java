package com.project.geofence.service;

import com.project.geofence.model.LocationEvent;
import com.project.geofence.model.VehicleState;
import com.project.geofence.model.Zone;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class GeofenceService {

    private static final Logger log = LoggerFactory.getLogger(GeofenceService.class);
    private final ZoneService zoneService;

    private final ConcurrentHashMap<String, VehicleState> vehicleStates = new ConcurrentHashMap<>();

    public GeofenceService(ZoneService zoneService) {
        this.zoneService = zoneService;
    }

    public String processLocation(LocationEvent event) {
        String vehicleId = event.getVehicleId();

        Zone detectedZone = getVehicleZone(event.getLatitude(), event.getLongitude());
        String newZoneName = (detectedZone != null) ? detectedZone.getName() : null;

        vehicleStates.compute(vehicleId, (id, currentState) -> {

            if (currentState == null) {
                currentState = new VehicleState();
                currentState.setVehicleId(id);
            }

            String prevZoneName = currentState.getCurrentZone();

            if (!Objects.equals(prevZoneName, newZoneName)) {
                if (prevZoneName == null && newZoneName != null) {
                    log.info("Vehicle {} ENTERED zone {}", id, newZoneName);
                } else if (prevZoneName != null && newZoneName == null) {
                    log.info("Vehicle {} EXITED zone {}", id, prevZoneName);
                } else {
                    log.info("Vehicle {} MOVED from {} to {}", id, prevZoneName, newZoneName);
                }
            }

            currentState.setLatitude(event.getLatitude());
            currentState.setLongitude(event.getLongitude());
            currentState.setLastSeen(event.getTimestamp());
            currentState.setCurrentZone(newZoneName);

            return currentState;
        });

        VehicleState updatedState = vehicleStates.get(vehicleId);
        if (updatedState.getCurrentZone() != null) {
            return "Vehicle is in " + updatedState.getCurrentZone();
        } else {
            return "Vehicle is outside defined zones";
        }
    }

    public Collection<Zone> getAllZones() {
        return zoneService.getZones();
    }

    private Zone getVehicleZone(double lat, double lon) {
        for (Zone zone : zoneService.getZones()) {
            double dist = distanceMeters(lat, lon, zone.getLatitude(), zone.getLongitude());
            if (dist <= zone.getRadius()) {
                return zone;
            }
        }
        return null;
    }

    private double distanceMeters(double lat1, double lon1, double lat2, double lon2) {
        int R = 6371000;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) *
                        Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    public VehicleState getVehicleState(String vehicleId) {
        return vehicleStates.get(vehicleId);
    }
}