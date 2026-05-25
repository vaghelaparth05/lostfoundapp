package com.example.lostfoundapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class ListActivity extends AppCompatActivity {

    Spinner filterSpinner;
    Button filterButton;
    ListView itemListView;
    DBHelper dbHelper;
    ArrayList<LostItem> items;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        dbHelper = new DBHelper(this);

        filterSpinner = findViewById(R.id.filterSpinner);
        filterButton = findViewById(R.id.filterButton);
        itemListView = findViewById(R.id.itemListView);

        String[] categories = {"All", "Electronics", "Pets", "Wallets", "Keys", "Documents", "Other"};
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        filterSpinner.setAdapter(categoryAdapter);

        loadItems("All");

        filterButton.setOnClickListener(v -> {
            String category = filterSpinner.getSelectedItem().toString();
            loadItems(category);
        });

        itemListView.setOnItemClickListener((parent, view, position, id) -> {
            LostItem item = items.get(position);
            Intent intent = new Intent(ListActivity.this, DetailActivity.class);
            intent.putExtra("id", item.id);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        String category = filterSpinner.getSelectedItem().toString();
        loadItems(category);
    }

    private void loadItems(String category) {
        if (category.equals("All")) {
            items = dbHelper.getAllItems();
        } else {
            items = dbHelper.getItemsByCategory(category);
        }

        ArrayList<String> names = new ArrayList<>();

        for (LostItem item : items) {
            names.add(item.type + ": " + item.name + "\n" + item.category + " - " + item.timestamp);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names);
        itemListView.setAdapter(adapter);
    }
}