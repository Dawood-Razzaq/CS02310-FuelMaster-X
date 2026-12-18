package com.uol.fuelmaster.utils;

import android.content.Context;
import android.content.SharedPreferences;

// Lab 8: SharedPreferences Manager for session and preferences persistence
public class PrefsManager {
    private static final String PREF_NAME = "FuelMasterPrefs";
    private static final String KEY_UID = "uid";
    private static final String KEY_NAME = "name";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PHONE = "phone";
    private static final String KEY_ROLE = "role";
    private static final String KEY_REMEMBER_EMAIL = "remember_email";
    private static final String KEY_SAVED_EMAIL = "saved_email";
    private static final String KEY_COMPACT_VIEW = "compact_view";
    private static final String KEY_SHIFT_TIPS = "shift_tips";

    private final SharedPreferences prefs;

    public PrefsManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(String uid, String name, String email, String phone, String role) {
        prefs.edit()
                .putString(KEY_UID, uid)
                .putString(KEY_NAME, name)
                .putString(KEY_EMAIL, email)
                .putString(KEY_PHONE, phone)
                .putString(KEY_ROLE, role)
                .apply();
    }

    public String getUid() { return prefs.getString(KEY_UID, ""); }
    public String getName() { return prefs.getString(KEY_NAME, ""); }
    public String getEmail() { return prefs.getString(KEY_EMAIL, ""); }
    public String getPhone() { return prefs.getString(KEY_PHONE, ""); }
    public String getRole() { return prefs.getString(KEY_ROLE, "Employee"); }

    public void setRememberEmail(boolean remember, String email) {
        prefs.edit()
                .putBoolean(KEY_REMEMBER_EMAIL, remember)
                .putString(KEY_SAVED_EMAIL, remember ? email : "")
                .apply();
    }

    public boolean isRememberEmail() { return prefs.getBoolean(KEY_REMEMBER_EMAIL, false); }
    public String getSavedEmail() { return prefs.getString(KEY_SAVED_EMAIL, ""); }

    public void setCompactView(boolean compact) {
        prefs.edit().putBoolean(KEY_COMPACT_VIEW, compact).apply();
    }
    public boolean isCompactView() { return prefs.getBoolean(KEY_COMPACT_VIEW, false); }

    public void setShiftTips(boolean tips) {
        prefs.edit().putBoolean(KEY_SHIFT_TIPS, tips).apply();
    }
    public boolean isShiftTips() { return prefs.getBoolean(KEY_SHIFT_TIPS, true); }

    public void clearSession() {
        boolean remember = isRememberEmail();
        String savedEmail = getSavedEmail();
        prefs.edit().clear().apply();
        if (remember) {
            setRememberEmail(true, savedEmail);
        }
    }
}
