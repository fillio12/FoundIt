package com.example.foundit.util;

import android.util.Patterns;

public final class Validators {
    private Validators() {
    }
    public static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(java.util.Locale.ROOT);
    }

    public static boolean isValidEmail(String email) {
        return email != null && !email.isEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public static String normalizePhone(String phone) {
        return phone == null ? "" : phone.replaceAll("[\\s\\-/()]", "");
    }
    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches("\\+?[0-9]{8,15}");
    }
}
