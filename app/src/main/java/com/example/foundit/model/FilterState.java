package com.example.foundit.model;

public class FilterState {
    public static String query = "";
    public static String category = "";
    public static String location = "";
    public static String dateFrom = "";
    public static String dateTo = "";

    public static boolean isActive() {
        return !query.isEmpty() || !category.isEmpty() || !location.isEmpty()
                || !dateFrom.isEmpty() || !dateTo.isEmpty();
    }

    public static void clearFilters() {
        category = "";
        location = "";
        dateFrom = "";
        dateTo = "";
    }
}