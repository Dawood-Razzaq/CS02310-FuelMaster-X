package com.uol.fuelmaster.utils;

import android.graphics.Color;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class StationUtils {
    public static final String RTDB_URL = "https://fuelmaster-8356e-default-rtdb.asia-southeast1.firebasedatabase.app";

    public static String capitalizeFirst(String text) {
        if (text == null || text.isEmpty()) return "";
        return text.substring(0, 1).toUpperCase(Locale.ROOT) + text.substring(1).toLowerCase(Locale.ROOT);
    }

    public static String formatPkr(long amount) {
        DecimalFormat formatter = new DecimalFormat("#,###");
        return "Rs. " + formatter.format(amount);
    }

    public static String formatLiters(double liters) {
        DecimalFormat formatter = new DecimalFormat("#,###");
        return formatter.format(liters) + " L";
    }

    public static String todayDateKey() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }

    public static String todayDisplayDate() {
        return new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());
    }

    public static String todayShortDate() {
        return new SimpleDateFormat("dd MMM", Locale.getDefault()).format(new Date());
    }

    public static String todayFullHeaderDate() {
        return new SimpleDateFormat("EEEE dd MMMM", Locale.getDefault()).format(new Date());
    }

    public static String todayDayName() {
        return new SimpleDateFormat("EEEE", Locale.getDefault()).format(new Date());
    }

    public static String currentTimeText() {
        return new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());
    }

    public static int getStatusBadgeColor(String status) {
        if (status == null) return Color.parseColor("#F59E0B");
        switch (status) {
            case "Approved":
            case "On Time":
            case "Completed":
                return Color.parseColor("#10B981");
            case "Pending":
            case "Late":
                return Color.parseColor("#F59E0B");
            case "Absent":
            case "Error":
            case "Rejected":
                return Color.parseColor("#EF4444");
            default:
                return Color.parseColor("#1D4ED8");
        }
    }
}
