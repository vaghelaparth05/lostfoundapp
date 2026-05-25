package com.example.lostfoundapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;

public class DBHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "lost_found.db";
    public static final int DB_VERSION = 2;

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String query = "CREATE TABLE items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "type TEXT, " +
                "category TEXT, " +
                "name TEXT, " +
                "phone TEXT, " +
                "description TEXT, " +
                "date TEXT, " +
                "location TEXT, " +
                "imageUri TEXT, " +
                "timestamp TEXT, " +
                "latitude REAL, " +
                "longitude REAL)";
        db.execSQL(query);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS items");
        onCreate(db);
    }

    public boolean insertItem(String type, String category, String name, String phone, String description, String date, String location, String imageUri, String timestamp, double latitude, double longitude) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("type", type);
        values.put("category", category);
        values.put("name", name);
        values.put("phone", phone);
        values.put("description", description);
        values.put("date", date);
        values.put("location", location);
        values.put("imageUri", imageUri);
        values.put("timestamp", timestamp);
        values.put("latitude", latitude);
        values.put("longitude", longitude);

        long result = db.insert("items", null, values);
        return result != -1;
    }

    public ArrayList<LostItem> getAllItems() {
        ArrayList<LostItem> items = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM items ORDER BY id DESC", null);

        if (cursor.moveToFirst()) {
            do {
                items.add(makeItem(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return items;
    }

    public ArrayList<LostItem> getItemsByCategory(String category) {
        ArrayList<LostItem> items = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM items WHERE category = ? ORDER BY id DESC", new String[]{category});

        if (cursor.moveToFirst()) {
            do {
                items.add(makeItem(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return items;
    }

    public LostItem getItemById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM items WHERE id = ?", new String[]{String.valueOf(id)});

        LostItem item = null;

        if (cursor.moveToFirst()) {
            item = makeItem(cursor);
        }

        cursor.close();
        return item;
    }

    public boolean deleteItem(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete("items", "id = ?", new String[]{String.valueOf(id)});
        return result > 0;
    }

    private LostItem makeItem(Cursor cursor) {
        LostItem item = new LostItem();

        item.id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
        item.type = cursor.getString(cursor.getColumnIndexOrThrow("type"));
        item.category = cursor.getString(cursor.getColumnIndexOrThrow("category"));
        item.name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
        item.phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"));
        item.description = cursor.getString(cursor.getColumnIndexOrThrow("description"));
        item.date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
        item.location = cursor.getString(cursor.getColumnIndexOrThrow("location"));
        item.imageUri = cursor.getString(cursor.getColumnIndexOrThrow("imageUri"));
        item.timestamp = cursor.getString(cursor.getColumnIndexOrThrow("timestamp"));
        item.latitude = cursor.getDouble(cursor.getColumnIndexOrThrow("latitude"));
        item.longitude = cursor.getDouble(cursor.getColumnIndexOrThrow("longitude"));

        return item;
    }
}