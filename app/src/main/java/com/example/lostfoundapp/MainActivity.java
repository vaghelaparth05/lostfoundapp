package com.example.lostfoundapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Button addButton, showButton, mapButton;
    EditText radiusInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        addButton = findViewById(R.id.addButton);
        showButton = findViewById(R.id.showButton);
        mapButton = findViewById(R.id.mapButton);
        radiusInput = findViewById(R.id.radiusInput);

        addButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddItemActivity.class);
            startActivity(intent);
        });

        showButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ListActivity.class);
            startActivity(intent);
        });

        mapButton.setOnClickListener(v -> {
            String radiusText = radiusInput.getText().toString().trim();

            if (radiusText.isEmpty()) {
                radiusText = "10";
            }

            Intent intent = new Intent(MainActivity.this, MapsActivity.class);
            intent.putExtra("radius", Double.parseDouble(radiusText));
            startActivity(intent);
        });
    }
}