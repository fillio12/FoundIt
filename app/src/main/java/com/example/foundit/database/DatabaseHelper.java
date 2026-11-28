package com.example.foundit.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.foundit.model.Item;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "foundit.db";
    private static final int DB_VERSION = 2;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, email TEXT UNIQUE, password TEXT)");
        db.execSQL("CREATE TABLE items (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, description TEXT, category TEXT, date TEXT, location TEXT, " +
                "latitude REAL, longitude REAL, type TEXT, photo TEXT)");
        seed(db, "Crn ranec", "Crn ranec so malo crveno logo", "Torbi", "2026-11-20", "FEIT Campus", "FOUND");
        seed(db, "Ray-Ban ocila", "Crni sonchevi ocila", "Aksesoari", "2026-11-19", "Gradski park", "LOST");
        seed(db, "Shishe za voda", "Sino metalno shishe", "Drugo", "2026-11-18", "FEIT Campus", "FOUND");
    }

    private void seed(SQLiteDatabase db, String name, String desc, String cat,
                      String date, String loc, String type) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("description", desc);
        cv.put("category", cat);
        cv.put("date", date);
        cv.put("location", loc);
        cv.put("type", type);
        cv.put("latitude", 0);
        cv.put("longitude", 0);
        cv.put("photo", "");
        db.insert("items", null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS items");
        onCreate(db);
    }

    public boolean registerUser(String name, String email, String password) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("email", email);
        cv.put("password", password);
        return getWritableDatabase().insert("users", null, cv) != -1;
    }

    public boolean checkUser(String email, String password) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id FROM users WHERE email=? AND password=?", new String[]{email, password});
        boolean ok = c.moveToFirst();
        c.close();
        return ok;
    }


    public List<Item> getItems(String type) {
        List<Item> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = (type == null)
                ? db.rawQuery("SELECT * FROM items ORDER BY id DESC", null)
                : db.rawQuery("SELECT * FROM items WHERE type=? ORDER BY id DESC", new String[]{type});
        while (c.moveToNext()) list.add(fromCursor(c));
        c.close();
        return list;
    }

    public Item getItemById(int id) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM items WHERE id=?", new String[]{String.valueOf(id)});
        Item item = c.moveToFirst() ? fromCursor(c) : null;
        c.close();
        return item;
    }

    private Item fromCursor(Cursor c) {
        return new Item(
                c.getInt(c.getColumnIndexOrThrow("id")),
                c.getString(c.getColumnIndexOrThrow("name")),
                c.getString(c.getColumnIndexOrThrow("description")),
                c.getString(c.getColumnIndexOrThrow("category")),
                c.getString(c.getColumnIndexOrThrow("date")),
                c.getString(c.getColumnIndexOrThrow("location")),
                c.getDouble(c.getColumnIndexOrThrow("latitude")),
                c.getDouble(c.getColumnIndexOrThrow("longitude")),
                c.getString(c.getColumnIndexOrThrow("type")),
                c.getString(c.getColumnIndexOrThrow("photo")));
    }
    private ContentValues toValues(Item i) {
        ContentValues cv = new ContentValues();
        cv.put("name", i.getName());
        cv.put("description", i.getDescription());
        cv.put("category", i.getCategory());
        cv.put("date", i.getDate());
        cv.put("location", i.getLocation());
        cv.put("latitude", i.getLatitude());
        cv.put("longitude", i.getLongitude());
        cv.put("type", i.getType());
        cv.put("photo", i.getPhoto());
        return cv;
    }

    public long insertItem(Item item) {
        return getWritableDatabase().insert("items", null, toValues(item));
    }

    public boolean updateItem(Item item) {
        return getWritableDatabase().update("items", toValues(item),
                "id=?", new String[]{String.valueOf(item.getId())}) > 0;
    }

    public boolean deleteItem(int id) {
        return getWritableDatabase().delete("items",
                "id=?", new String[]{String.valueOf(id)}) > 0;
    }
}
