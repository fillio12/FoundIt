package com.example.foundit.model;

public class Item {
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_RETURNED = "RETURNED";

    private int id;
    private String name, description, category, date, location, photo, ownerEmail, contact, status;
    private double latitude, longitude;

    public Item(int id, String name, String description, String category, String date,
                String location, double latitude, double longitude,
                String photo, String ownerEmail, String contact, String status) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.date = date;
        this.location = location;
        this.latitude = latitude;
        this.longitude = longitude;
        this.photo = photo;
        this.ownerEmail = ownerEmail;
        this.contact = contact;
        this.status = status;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public String getDate() { return date; }
    public String getLocation() { return location; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }

    public String getPhoto() {
        return photo == null ? "" : photo;
    }

    public String getOwnerEmail() {
        return ownerEmail == null ? "" : ownerEmail;
    }

    public String getContact() {
        return contact == null ? "" : contact;
    }

    public String getStatus() {
        return status == null || status.isEmpty() ? STATUS_ACTIVE : status;
    }

    public boolean isReturned() {
        return STATUS_RETURNED.equals(getStatus());
    }

    public String getStatusLabel() {
        return isReturned() ? "Pronajdeno" : "Izgubeno";
    }
}
