package com.uol.fuelmaster;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.uol.fuelmaster.fragments.AttendanceFragment;
import com.uol.fuelmaster.fragments.HomeFragment;
import com.uol.fuelmaster.fragments.NoticesFragment;
import com.uol.fuelmaster.fragments.ProfileFragment;
import com.uol.fuelmaster.fragments.RecordsFragment;

// Lab 6: Main Activity with persistent BottomNavigationView and 5-tab Fragment container
public class MainActivity extends AppCompatActivity {
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottomNav);

        int[][] states = new int[][] {
            new int[] { android.R.attr.state_checked },
            new int[] { -android.R.attr.state_checked }
        };
        int[] colors = new int[] {
            Color.parseColor("#1D4ED8"),
            Color.parseColor("#64748B")
        };
        ColorStateList csl = new ColorStateList(states, colors);
        bottomNav.setItemIconTintList(csl);
        bottomNav.setItemTextColor(csl);

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                selectedFragment = new HomeFragment();
            } else if (id == R.id.nav_records) {
                selectedFragment = new RecordsFragment();
            } else if (id == R.id.nav_attendance) {
                selectedFragment = new AttendanceFragment();
            } else if (id == R.id.nav_notices) {
                selectedFragment = new NoticesFragment();
            } else if (id == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, selectedFragment)
                        .commit();
                return true;
            }
            return false;
        });

        // Default to Home on first launch
        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }

    public void navigateToTab(int menuItemId) {
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(menuItemId);
        }
    }
}
