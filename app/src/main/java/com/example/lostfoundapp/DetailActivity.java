package com.example.lostfoundapp;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    TextView titleText, typeText, categoryText, phoneText, descriptionText, dateText, locationText, timestampText, latLngText;
    ImageView detailImage;
    Button removeButton;
    DBHelper dbHelper;
    int itemId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        dbHelper = new DBHelper(this);
        itemId = getIntent().getIntExtra("id", -1);

        titleText = findViewById(R.id.titleText);
        typeText = findViewById(R.id.typeText);
        categoryText = findViewById(R.id.categoryText);
        phoneText = findViewById(R.id.phoneText);
        descriptionText = findViewById(R.id.descriptionText);
        dateText = findViewById(R.id.dateText);
        locationText = findViewById(R.id.locationText);
        timestampText = findViewById(R.id.timestampText);
        latLngText = findViewById(R.id.latLngText);
        detailImage = findViewById(R.id.detailImage);
        removeButton = findViewById(R.id.removeButton);

        LostItem item = dbHelper.getItemById(itemId);

        if (item != null) {
            titleText.setText(item.name);
            typeText.setText("Post type: " + item.type);
            categoryText.setText("Category: " + item.category);
            phoneText.setText("Phone: " + item.phone);
            descriptionText.setText("Description: " + item.description);
            dateText.setText("Lost/Found date: " + item.date);
            locationText.setText("Location: " + item.location);
            timestampText.setText("Posted on: " + item.timestamp);
            latLngText.setText("Map position: " + item.latitude + ", " + item.longitude);
            detailImage.setImageURI(Uri.parse(item.imageUri));
        }

        removeButton.setOnClickListener(v -> {
            boolean deleted = dbHelper.deleteItem(itemId);

            if (deleted) {
                Toast.makeText(this, "Item removed", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error removing item", Toast.LENGTH_SHORT).show();
            }
        });
    }
}