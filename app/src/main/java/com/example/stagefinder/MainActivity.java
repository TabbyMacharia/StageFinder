package com.example.stagefinder;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;

import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import android.app.AlertDialog;

public class MainActivity extends FragmentActivity implements OnMapReadyCallback {

    private static final LatLng CAMPUS = new LatLng(-0.39785, 36.9616);

    private GoogleMap map;

    private TextView infoText;
    private TextView distanceText;

    private EditText searchEditText;
    private Button searchButton;
    private Button mapTypeButton;

    private FusedLocationProviderClient fusedLocationClient;

    private final List<Stage> stages = new ArrayList<>();

    private final Map<Stage, Marker> stageMarkers = new HashMap<>();

    private Polyline nearestStageLine;
    private Marker searchMarker;

    private boolean locationUpdatesStarted = false;

    // Available Google Maps types.
    private final int[] mapTypes = {
            GoogleMap.MAP_TYPE_NORMAL,
            GoogleMap.MAP_TYPE_SATELLITE,
            GoogleMap.MAP_TYPE_HYBRID,
            GoogleMap.MAP_TYPE_TERRAIN
    };

    private final String[] mapTypeNames = {
            "Normal", "Satellite", "Hybrid", "Terrain"
    };

    private int currentMapType = 0;

    // Request fine and coarse location permissions together.
    private final ActivityResultLauncher<String[]> locationPermission =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> {

                        if (Boolean.TRUE.equals(
                                result.get(Manifest.permission.ACCESS_FINE_LOCATION))) {

                            startLocation(true);

                        } else if (Boolean.TRUE.equals(
                                result.get(Manifest.permission.ACCESS_COARSE_LOCATION))) {

                            startLocation(false);

                        } else {

                            infoText.setText(
                                    "Location permission denied. Nearest-stage feature is off."
                            );

                            distanceText.setText("Nearest stage unavailable.");
                        }
                    }
            );

    // Receive continuous location updates.
    private final LocationCallback locationCallback = new LocationCallback() {

        @Override
        public void onLocationResult(@NonNull LocationResult result) {

            Location location = result.getLastLocation();

            if (location == null) {
                return;
            }

            double latitude = location.getLatitude();
            double longitude = location.getLongitude();

            infoText.setText(String.format(
                    Locale.getDefault(),
                    "Your location: %.6f, %.6f",
                    latitude,
                    longitude
            ));

            findNearestStage(latitude, longitude);
        }
    };

    private void showStageDetails(Marker clickedMarker) {

        for (Stage stage : stages) {

            if (stageMarkers.get(stage).equals(clickedMarker)) {

                StringBuilder details = new StringBuilder();

                details.append("Transit Type: ")
                        .append(stage.getTransitType())
                        .append("\n\nOperators / Services:\n");

                for (String service : stage.getServices()) {
                    details.append("• ")
                            .append(service)
                            .append("\n");
                }

                new AlertDialog.Builder(this)
                        .setTitle(stage.getName())
                        .setMessage(details.toString())
                        .setPositiveButton("Close", null)
                        .show();

                return;
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        fusedLocationClient =
                LocationServices.getFusedLocationProviderClient(this);

        infoText = findViewById(R.id.infoText);
        distanceText = findViewById(R.id.distanceText);

        searchEditText = findViewById(R.id.searchEditText);
        searchButton = findViewById(R.id.searchButton);
        mapTypeButton = findViewById(R.id.mapTypeButton);

        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {

        map = googleMap;

        map.getUiSettings().setZoomControlsEnabled(true);
        map.setPadding(0, 0, 0, 220);

        // Add DeKUT campus marker.
        map.addMarker(new MarkerOptions()
                .position(CAMPUS)
                .title("DeKUT Campus Centre"));

        map.moveCamera(
                CameraUpdateFactory.newLatLngZoom(CAMPUS, 15f)
        );

        loadStages();
        displayStageMarkers();
        map.setOnMarkerClickListener(marker -> {
            showStageDetails(marker);
            return true;
        });

        // Connect the search and map-type buttons.
        searchButton.setOnClickListener(view -> searchPlace());

        mapTypeButton.setOnClickListener(view -> changeMapType());

        checkLocationPermission();
    }

    // Load the five transport stages and their services.
    private void loadStages() {

        stages.clear();

        stages.add(new Stage(
                "Kimathi University Stage Bus Stop",
                "Public Matatu (Highway)",
                Arrays.asList(
                        "Nyena",
                        "4NTE",
                        "2NK",
                        "Nyekicha",
                        "Nyeri-Kimathi",
                        "Nyeri-Mweiga",
                        "Nyeri-Nyahururu"
                ),
                new LatLng(-0.4208793102433533, 36.95142998632245)
        ));

        stages.add(new Stage(
                "DeKUT-Town Bus Point",
                "Institutional Shuttle",
                Arrays.asList(
                        "DeKUT University Buses",
                        "Adison Street terminus to Main Campus"
                ),
                new LatLng(-0.39636969942875155, 36.9583117739404)
        ));

        stages.add(new Stage(
                "University Round About Bus Stop",
                "Public Matatu (Highway)",
                Arrays.asList(
                        "Nyena",
                        "4NTE",
                        "2NK",
                        "Nyekicha",
                        "Nyeri-Mweiga-Nyahururu B5 corridor"
                ),
                new LatLng(-0.39317122792825077, 36.95955807948977)
        ));

        stages.add(new Stage(
                "Kimathi University Bus Park",
                "Institutional Shuttle",
                Arrays.asList(
                        "DeKUT University Buses",
                        "Campus-to-Nyeri Town student/staff loop"
                ),
                new LatLng(-0.39251138507965955, 36.95872930516857)
        ));

        stages.add(new Stage(
                "Northern Gate Bus Stop",
                "Public Matatu (Highway)",
                Arrays.asList(
                        "Nyena",
                        "4NTE",
                        "2NK",
                        "Nyekicha",
                        "Nyeri-Mweiga-Nyahururu B5 corridor"
                ),
                new LatLng(-0.39557975662738226, 36.95891976283991)
        ));
    }

    // Display all five stages with their transport information.
    private void displayStageMarkers() {

        for (Stage stage : stages) {

            StringBuilder serviceInfo = new StringBuilder();

            serviceInfo.append(stage.getTransitType()).append("\n");

            for (String service : stage.getServices()) {
                serviceInfo.append("• ")
                        .append(service)
                        .append("\n");
            }

            Marker marker = map.addMarker(new MarkerOptions()
                    .position(stage.getLocation())
                    .title(stage.getName())
                    .snippet(serviceInfo.toString())
                    .icon(BitmapDescriptorFactory.defaultMarker(
                            BitmapDescriptorFactory.HUE_RED
                    )));

            if (marker != null) {
                stageMarkers.put(stage, marker);
            }
        }
    }

    // Check whether location permissions have been granted.
    private void checkLocationPermission() {

        boolean fineLocation = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;

        boolean coarseLocation = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;

        if (fineLocation) {
            startLocation(true);

        } else if (coarseLocation) {
            startLocation(false);

        } else {
            locationPermission.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    // Obtain the current location and enable the blue location dot.
    @SuppressLint("MissingPermission")
    private void startLocation(boolean precise) {

        if (map == null) {
            return;
        }

        map.setMyLocationEnabled(true);

        int priority = precise
                ? Priority.PRIORITY_HIGH_ACCURACY
                : Priority.PRIORITY_BALANCED_POWER_ACCURACY;

        fusedLocationClient.getCurrentLocation(
                priority,
                new com.google.android.gms.tasks.CancellationTokenSource().getToken()
        ).addOnSuccessListener(this, location -> {

            if (location != null) {

                map.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(
                                new LatLng(
                                        location.getLatitude(),
                                        location.getLongitude()
                                ),
                                16f
                        )
                );
            }

            startUpdates();

        }).addOnFailureListener(this, error -> {

            infoText.setText("Unable to obtain location.");

            startUpdates();
        });
    }

    // Start continuous location updates.
    @SuppressLint("MissingPermission")
    private void startUpdates() {

        if (!hasLocationPermission() || locationUpdatesStarted) {
            return;
        }

        LocationRequest request =
                new LocationRequest.Builder(
                        Priority.PRIORITY_HIGH_ACCURACY,
                        10000
                )
                        .setMinUpdateIntervalMillis(5000)
                        .build();

        fusedLocationClient.requestLocationUpdates(
                request,
                locationCallback,
                Looper.getMainLooper()
        );

        locationUpdatesStarted = true;
    }

    // Find and highlight the nearest transport stage.
    private void findNearestStage(double latitude, double longitude) {

        Stage nearestStage = null;
        float shortestDistance = Float.MAX_VALUE;

        for (Stage stage : stages) {

            float[] distance = new float[1];

            Location.distanceBetween(
                    latitude,
                    longitude,
                    stage.getLocation().latitude,
                    stage.getLocation().longitude,
                    distance
            );

            if (distance[0] < shortestDistance) {
                shortestDistance = distance[0];
                nearestStage = stage;
            }
        }

        if (nearestStage == null) {
            return;
        }

        // Reset all stage markers to red.
        for (Marker marker : stageMarkers.values()) {

            marker.setIcon(BitmapDescriptorFactory.defaultMarker(
                    BitmapDescriptorFactory.HUE_RED
            ));
        }

        // Highlight the nearest stage in green.
        Marker nearestMarker = stageMarkers.get(nearestStage);

        if (nearestMarker != null) {

            nearestMarker.setIcon(BitmapDescriptorFactory.defaultMarker(
                    BitmapDescriptorFactory.HUE_GREEN
            ));
        }

        // Replace the previous connecting line.
        if (nearestStageLine != null) {
            nearestStageLine.remove();
        }

        LatLng studentLocation = new LatLng(latitude, longitude);

        nearestStageLine = map.addPolyline(new PolylineOptions()
                .add(studentLocation, nearestStage.getLocation())
                .color(Color.GREEN)
                .width(5f));

        distanceText.setText(String.format(
                Locale.getDefault(),
                "Nearest stage: %s, %.0f m",
                nearestStage.getName(),
                shortestDistance
        ));
    }

    // Search for a place using forward geocoding.
    private void searchPlace() {

        String placeName = searchEditText.getText().toString().trim();

        if (placeName.isEmpty()) {
            searchEditText.setError("Enter a place name");
            return;
        }

        Geocoder geocoder = new Geocoder(this, Locale.getDefault());

        // Perform geocoding on a background thread.
        new Thread(() -> {

            try {

                List<Address> addresses =
                        geocoder.getFromLocationName(placeName, 1);

                runOnUiThread(() -> {

                    if (addresses == null || addresses.isEmpty()) {

                        Toast.makeText(
                                MainActivity.this,
                                "Place not found",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    Address address = addresses.get(0);

                    LatLng searchedLocation = new LatLng(
                            address.getLatitude(),
                            address.getLongitude()
                    );

                    // Remove the previous search marker.
                    if (searchMarker != null) {
                        searchMarker.remove();
                    }

                    searchMarker = map.addMarker(new MarkerOptions()
                            .position(searchedLocation)
                            .title(placeName));

                    map.animateCamera(
                            CameraUpdateFactory.newLatLngZoom(
                                    searchedLocation,
                                    16f
                            )
                    );
                });

            } catch (IOException e) {

                runOnUiThread(() -> Toast.makeText(
                        MainActivity.this,
                        "Search failed. Check your internet connection.",
                        Toast.LENGTH_LONG
                ).show());
            }

        }).start();
    }

    // Cycle through Normal, Satellite, Hybrid and Terrain.
    private void changeMapType() {

        currentMapType = (currentMapType + 1) % mapTypes.length;

        map.setMapType(mapTypes[currentMapType]);

        mapTypeButton.setText(
                "Map: " + mapTypeNames[currentMapType]
        );
    }

    // Check whether at least one location permission is available.
    private boolean hasLocationPermission() {

        return ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
                ||
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (hasLocationPermission()) {
            startUpdates();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        fusedLocationClient.removeLocationUpdates(locationCallback);
        locationUpdatesStarted = false;
    }
}
