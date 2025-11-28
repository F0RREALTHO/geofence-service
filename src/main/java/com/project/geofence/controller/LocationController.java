package com.project.geofence.controller;

import com.project.geofence.model.LocationEvent;
import com.project.geofence.model.VehicleState;
import com.project.geofence.model.Zone;
import com.project.geofence.service.GeofenceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@RequestMapping("/api/geofence")
public class LocationController {

    private final GeofenceService geofenceService;

    public LocationController(GeofenceService geofenceService){
        this.geofenceService = geofenceService;
    }

    @PostMapping("/location")
    public ResponseEntity<String> addLocation(@RequestBody LocationEvent event){
        String result = geofenceService.processLocation(event);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/zones")
    public ResponseEntity<Collection<Zone>> getAllZones(){
        return ResponseEntity.ok(geofenceService.getAllZones());
    }

    @GetMapping("/vehicle/{id}")
    public ResponseEntity<VehicleState> getVehicleStatus(@PathVariable String id) {
        VehicleState state = geofenceService.getVehicleState(id);

        if (state == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(state);
    }
}