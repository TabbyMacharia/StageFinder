package com.example.stagefinder;

import com.google.android.gms.maps.model.LatLng;
import java.util.List;

public class Stage {

    private final String name;
    private final String transitType;
    private final List<String> services;
    private final LatLng location;

    public Stage(String name, String transitType,
                 List<String> services, LatLng location) {

        this.name = name;
        this.transitType = transitType;
        this.services = services;
        this.location = location;
    }

    public String getName() {
        return name;
    }

    public String getTransitType() {
        return transitType;
    }

    public List<String> getServices() {
        return services;
    }

    public LatLng getLocation() {
        return location;
    }
}
