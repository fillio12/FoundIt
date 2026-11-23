package com.example.foundit.model;

public class Item {
    private int id;
    private String name, description, category, date, location, type, photo;
    private double latitude, longitude;

    public Item(int id, String name, String description, String category, String date,
                String location, double latitude, double longitude, String type, String photo) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.date = date;
        this.location = location;
        this.latitude = latitude;
        this.longitude = longitude;
        this.type = type;
        this.photo = photo;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public String getDate() { return date; }
    public String getLocation() { return location; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getType() { return type; }   // "LOST" ili "FOUND"
    public String getPhoto() { return photo; }
}
