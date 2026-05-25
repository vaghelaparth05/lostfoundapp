package com.example.lostfoundapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.ArrayList;

public class MapsActivity extends AppCompatActivity implements OnMapReadyCallback {

    GoogleMap googleMap;
    DBHelper dbHelper;
    FusedLocationProviderClient locationClient;

    double userLat = 0;
    double userLng = 0;
    double radiusKm = 10;

    int LOCATION_REQUEST_CODE = 300;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        dbHelper = new DBHelper(this);
        locationClient = LocationServices.getFusedLocationProviderClient(this);

        radiusKm = getIntent().getDoubleExtra("radius", 10);

        SupportMapFragment mapFragment = new SupportMapFragment();

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.mapContainer, mapFragment)
                .commit();

        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;
        getUserLocation();
    }

    private void getUserLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_REQUEST_CODE
            );
            return;
        }

        googleMap.setMyLocationEnabled(true);

        locationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                userLat = location.getLatitude();
                userLng = location.getLongitude();

                LatLng userPosition = new LatLng(userLat, userLng);
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(userPosition, 12));

                showItemsOnMap();
            } else {
                Toast.makeText(this, "Unable to get current location", Toast.LENGTH_SHORT).show();
                showAllItemsWithoutRadius();
            }
        });
    }

    private void showItemsOnMap() {
        ArrayList<LostItem> items = dbHelper.getAllItems();

        for (LostItem item : items) {
            float[] result = new float[1];

            Location.distanceBetween(
                    userLat,
                    userLng,
                    item.latitude,
                    item.longitude,
                    result
            );

            double distanceKm = result[0] / 1000;

            if (distanceKm <= radiusKm) {
                LatLng position = new LatLng(item.latitude, item.longitude);

                googleMap.addMarker(new MarkerOptions()
                        .position(position)
                        .title(item.type + ": " + item.name)
                        .snippet(item.category + " - " + item.location));
            }
        }

        Toast.makeText(this, "Showing items within " + radiusKm + " km", Toast.LENGTH_SHORT).show();
    }

    private void showAllItemsWithoutRadius() {
        ArrayList<LostItem> items = dbHelper.getAllItems();

        for (LostItem item : items) {
            LatLng position = new LatLng(item.latitude, item.longitude);

            googleMap.addMarker(new MarkerOptions()
                    .position(position)
                    .title(item.type + ": " + item.name)
                    .snippet(item.category + " - " + item.location));
        }

        if (items.size() > 0) {
            LatLng firstItem = new LatLng(items.get(0).latitude, items.get(0).longitude);
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(firstItem, 10));
        }
    }
}