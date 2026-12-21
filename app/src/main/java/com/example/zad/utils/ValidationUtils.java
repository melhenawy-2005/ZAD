package com.example.zad.utils;

import android.util.Patterns;

public class ValidationUtils {

    private static final String UCAS_DOMAIN = "@smail.ucas.edu.ps";

    public static boolean isValidUcasEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        String cleanEmail = email.trim().toLowerCase();
        return Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() && cleanEmail.endsWith(UCAS_DOMAIN);
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    public static boolean isValidPhone(String phone) {
        if (phone == null) {
            return false;
        }
        String digitsOnly = phone.replaceAll("[^0-9]", "");
        return digitsOnly.length() >= 9;
    }
}