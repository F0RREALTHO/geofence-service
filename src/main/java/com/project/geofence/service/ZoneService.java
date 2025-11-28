package com.project.geofence.service;

import com.project.geofence.model.Zone;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ZoneService {
    private final Map<String,Zone> zones = new HashMap<>();

    @PostConstruct
    public void loadZones() {
        zones.put("city", new Zone("city", 12.9716, 77.5946, 5000));       // Example coords
        zones.put("airport", new Zone("airport", 13.1986, 77.7066, 4000));
        zones.put("bus-stand", new Zone("bus-stand", 12.9763, 77.5722, 800));
        zones.put("train-station", new Zone("train-station", 12.9916, 77.5700, 1200));
    }

    public Collection<Zone> getZones() {
        return zones.values();
    }
}
