package com.tuinstituto.fasteat.data;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.location.Location;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.util.Locale;

public class LocationHelper {

    public static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    // Coordenadas de referencia del campus
    private static final double CAMPUS_LAT = 20.5948;
    private static final double CAMPUS_LNG = -100.4137;
    private static final float MAX_DISTANCE_METERS = 3000f; // 3 km

    private final Activity activity;
    private final FusedLocationProviderClient fusedLocationClient;

    public interface GeofenceCallback {
        void onResult(boolean withinRange, String message);
    }

    public LocationHelper(Activity activity) {
        this.activity = activity;
        this.fusedLocationClient = LocationServices.getFusedLocationProviderClient(activity);
    }

    public boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    public void requestLocationPermission() {
        ActivityCompat.requestPermissions(
                activity,
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                LOCATION_PERMISSION_REQUEST_CODE
        );
    }

    @SuppressLint("MissingPermission")
    public void checkCampusProximity(GeofenceCallback callback) {
        if (!hasLocationPermission()) {
            requestLocationPermission();
            callback.onResult(false, "Concede el permiso de ubicación para validar el rango");
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location == null) {
                        callback.onResult(false, "No se pudo obtener tu ubicación actual (activa el GPS)");
                        return;
                    }

                    float[] results = new float[1];
                    Location.distanceBetween(
                            location.getLatitude(),
                            location.getLongitude(),
                            CAMPUS_LAT,
                            CAMPUS_LNG,
                            results
                    );

                    float distanceMeters = results[0];
                    if (distanceMeters <= MAX_DISTANCE_METERS) {
                        callback.onResult(true, "Dentro del rango permitido (" + Math.round(distanceMeters) + " m)");
                    } else {
                        float distanceKm = distanceMeters / 1000f;
                        callback.onResult(false, String.format(Locale.getDefault(), "Fuera del rango (%.1f km). Debe ser menor a 3 km", distanceKm));
                    }
                })
                .addOnFailureListener(e -> callback.onResult(false, "Error al leer GPS: " + e.getMessage()));
    }
}