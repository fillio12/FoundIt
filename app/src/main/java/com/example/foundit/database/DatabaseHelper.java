package com.example.foundit.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.foundit.model.Item;
import com.example.foundit.util.PasswordUtil;
import com.example.foundit.util.Validators;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "foundit.db";
    private static final int DB_VERSION = 7;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, email TEXT NOT NULL UNIQUE, phone TEXT NOT NULL, " +
                "password_hash TEXT NOT NULL, salt TEXT NOT NULL)");
        db.execSQL("CREATE TABLE items (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, description TEXT, category TEXT, date TEXT, location TEXT, " +
                "latitude REAL, longitude REAL, photo TEXT, owner_email TEXT, " +
                "contact TEXT, status TEXT NOT NULL DEFAULT 'ACTIVE')");
    }

    private void seed(SQLiteDatabase db, String name, String desc, String cat,
                      String date, String loc, String status) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("description", desc);
        cv.put("category", cat);
        cv.put("date", date);
        cv.put("location", loc);
        cv.put("latitude", 0);
        cv.put("longitude", 0);
        cv.put("photo", "");
        cv.put("owner_email", "");
        cv.put("contact", "");
        cv.put("status", status);
        db.insert("items", null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS items");
        onCreate(db);
    }

    public boolean emailExists(String email) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id FROM users WHERE email=?", new String[]{Validators.normalizeEmail(email)});
        boolean exists = c.moveToFirst();
        c.close();
        return exists;
    }

    public boolean registerUser(String name, String email, String phone, String password) {
        String salt = PasswordUtil.newSalt();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("email", Validators.normalizeEmail(email));
        cv.put("phone", Validators.normalizePhone(phone));
        cv.put("password_hash", PasswordUtil.hash(password, salt));
        cv.put("salt", salt);
        return getWritableDatabase().insert("users", null, cv) != -1;
    }

    public boolean checkUser(String email, String password) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT password_hash, salt FROM users WHERE email=?",
                new String[]{Validators.normalizeEmail(email)});
        boolean ok = false;
        if (c.moveToFirst()) {
            ok = PasswordUtil.verify(password, c.getString(1), c.getString(0));
        }
        c.close();
        return ok;
    }

    public String getUserName(String email) {
        return getUserField("name", email);
    }

    public String getUserPhone(String email) {
        return getUserField("phone", email);
    }

    private String getUserField(String column, String email) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT " + column + " FROM users WHERE email=?",
                new String[]{Validators.normalizeEmail(email)});
        String value = c.moveToFirst() ? c.getString(0) : "";
        c.close();
        return value == null ? "" : value;
    }

    public List<Item> getItems(String status) {
        return searchItems(status, "", "", "", "", "");
    }

    private boolean has(String s) {
        return s != null && !s.trim().isEmpty();
    }

    public List<Item> searchItems(String status, String query, String category,
                                  String location, String dateFrom, String dateTo) {
        StringBuilder sql = new StringBuilder("SELECT * FROM items WHERE 1=1");
        List<String> args = new ArrayList<>();

        if (status != null) {
            sql.append(" AND status=?");
            args.add(status);
        }
        if (has(query)) {
            sql.append(" AND (name LIKE ? OR description LIKE ? OR location LIKE ?)");
            String q = "%" + query.trim() + "%";
            args.add(q);
            args.add(q);
            args.add(q);
        }
        if (has(category)) {
            sql.append(" AND category=?");
            args.add(category);
        }
        if (has(location)) {
            sql.append(" AND location LIKE ?");
            args.add("%" + location.trim() + "%");
        }
        if (has(dateFrom)) {
            sql.append(" AND date>=?");
            args.add(dateFrom.trim());
        }
        if (has(dateTo)) {
            sql.append(" AND date<=?");
            args.add(dateTo.trim());
        }

        sql.append(" ORDER BY (status='RETURNED'), id DESC");

        List<Item> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(sql.toString(), args.toArray(new String[0]));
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
                c.getString(c.getColumnIndexOrThrow("photo")),
                c.getString(c.getColumnIndexOrThrow("owner_email")),
                c.getString(c.getColumnIndexOrThrow("contact")),
                c.getString(c.getColumnIndexOrThrow("status"))
        );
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
        cv.put("photo", i.getPhoto());
        cv.put("owner_email", Validators.normalizeEmail(i.getOwnerEmail()));
        cv.put("contact", i.getContact());
        cv.put("status", i.getStatus());
        return cv;
    }

    public long insertItem(Item item) {
        if (item.getOwnerEmail().isEmpty()) return -1;
        return getWritableDatabase().insert("items", null, toValues(item));
    }

    public boolean updateItem(Item item, String currentEmail) {
        if (currentEmail == null || currentEmail.isEmpty()) return false;
        return getWritableDatabase().update("items", toValues(item),
                "id=? AND owner_email=?",
                new String[]{String.valueOf(item.getId()), Validators.normalizeEmail(currentEmail)}) > 0;
    }

    public boolean setStatus(int id, String currentEmail, String status) {
        if (currentEmail == null || currentEmail.isEmpty()) return false;
        ContentValues cv = new ContentValues();
        cv.put("status", status);
        return getWritableDatabase().update("items", cv,
                "id=? AND owner_email=?",
                new String[]{String.valueOf(id), Validators.normalizeEmail(currentEmail)}) > 0;
    }

    public boolean deleteItem(int id, String currentEmail) {
        if (currentEmail == null || currentEmail.isEmpty()) return false;
        return getWritableDatabase().delete("items",
                "id=? AND owner_email=?",
                new String[]{String.valueOf(id), Validators.normalizeEmail(currentEmail)}) > 0;
    }
}