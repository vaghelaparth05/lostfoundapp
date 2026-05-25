package com.example.lostfoundapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AddItemActivity extends AppCompatActivity {

    RadioButton lostRadio, foundRadio;
    Spinner categorySpinner;
    EditText nameInput, phoneInput, descriptionInput, dateInput, locationInput;
    Button imageButton, saveButton, currentLocationButton;
    ImageView itemImage;
    String imageUri = "";
    DBHelper dbHelper;
    double latitude = 0;
    double longitude = 0;
    int IMAGE_REQUEST_CODE = 100;
    int LOCATION_REQUEST_CODE = 200;
    FusedLocationProviderClient locationClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_item);

        dbHelper = new DBHelper(this);
        locationClient = LocationServices.getFusedLocationProviderClient(this);

        lostRadio = findViewById(R.id.lostRadio);
        foundRadio = findViewById(R.id.foundRadio);
        categorySpinner = findViewById(R.id.categorySpinner);
        nameInput = findViewById(R.id.nameInput);
        phoneInput = findViewById(R.id.phoneInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        dateInput = findViewById(R.id.dateInput);
        locationInput = findViewById(R.id.locationInput);
        imageButton = findViewById(R.id.imageButton);
        saveButton = findViewById(R.id.saveButton);
        currentLocationButton = findViewById(R.id.currentLocationButton);
        itemImage = findViewById(R.id.itemImage);

        String[] categories = {"Electronics", "Pets", "Wallets", "Keys", "Documents", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        categorySpinner.setAdapter(adapter);

        imageButton.setOnClickListener(v -> openImagePicker());

        currentLocationButton.setOnClickListener(v -> getCurrentLocation());

        saveButton.setOnClickListener(v -> saveItem());
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, IMAGE_REQUEST_CODE);
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_REQUEST_CODE);
            return;
        }

        locationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                latitude = location.getLatitude();
                longitude = location.getLongitude();
                locationInput.setText(latitude + ", " + longitude);
                Toast.makeText(this, "Current location added", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Unable to get location. Try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean getLatLngFromAddress(String locationText) {
        try {
            if (locationText.contains(",")) {
                String[] parts = locationText.split(",");
                latitude = Double.parseDouble(parts[0].trim());
                longitude = Double.parseDouble(parts[1].trim());
                return true;
            }

            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            List<Address> addresses = geocoder.getFromLocationName(locationText, 1);

            if (addresses != null && addresses.size() > 0) {
                latitude = addresses.get(0).getLatitude();
                longitude = addresses.get(0).getLongitude();
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == IMAGE_REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();

            if (uri != null) {
                try {
                    getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } catch (Exception e) {
                    e.printStackTrace();
                }

                imageUri = uri.toString();
                itemImage.setImageURI(uri);
            }
        }
    }

    private void saveItem() {
        String type = lostRadio.isChecked() ? "Lost" : "Found";
        String category = categorySpinner.getSelectedItem().toString();
        String name = nameInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();
        String date = dateInput.getText().toString().trim();
        String location = locationInput.getText().toString().trim();
        String timestamp = new SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault()).format(new Date());

        if (name.isEmpty() || phone.isEmpty() || description.isEmpty() || date.isEmpty() || location.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (imageUri.isEmpty()) {
            Toast.makeText(this, "Please upload an image", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!getLatLngFromAddress(location)) {
            Toast.makeText(this, "Please enter a valid location or use current location", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean inserted = dbHelper.insertItem(type, category, name, phone, description, date, location, imageUri, timestamp, latitude, longitude);

        if (inserted) {
            Toast.makeText(this, "Item saved", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error saving item", Toast.LENGTH_SHORT).show();
        }
    }
}