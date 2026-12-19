package com.uol.fuelmaster;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.uol.fuelmaster.utils.PrefsManager;

// Lab 11: Splash Activity with Firebase Auth session checking
public class SplashActivity extends AppCompatActivity {
    private static final long SPLASH_DELAY = 1800L;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable navRunnable;
    private PrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        prefsManager = new PrefsManager(this);

        navRunnable = () -> {
            if (isFinishing() || isDestroyed()) return;

            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
            String uid = prefsManager.getUid();

            if (currentUser != null && uid != null && !uid.isEmpty()) {
                Intent intent = new Intent(SplashActivity.this, MainActivity.class);
                intent.putExtra("email", currentUser.getEmail());
                intent.putExtra("role", prefsManager.getRole());
                startActivity(intent);
            } else {
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            }
            finish();
        };

        handler.postDelayed(navRunnable, SPLASH_DELAY);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (handler != null && navRunnable != null) {
            handler.removeCallbacks(navRunnable);
        }
    }
}
