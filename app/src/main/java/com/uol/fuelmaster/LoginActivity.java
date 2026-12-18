package com.uol.fuelmaster;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.uol.fuelmaster.utils.PrefsManager;

// Lab 11: Login Activity with Firebase Auth and Firestore user profile retrieval
public class LoginActivity extends AppCompatActivity {
    private TextInputEditText etLoginEmail, etLoginPassword;
    private CheckBox cbRememberEmail;
    private MaterialButton btnLogin;
    private TextView tvGoToSignUp;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private PrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        prefsManager = new PrefsManager(this);

        etLoginEmail = findViewById(R.id.etLoginEmail);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        cbRememberEmail = findViewById(R.id.cbRememberEmail);
        btnLogin = findViewById(R.id.btnLogin);
        tvGoToSignUp = findViewById(R.id.tvGoToSignUp);

        // Pre-fill email if remember email is enabled
        if (prefsManager.isRememberEmail()) {
            cbRememberEmail.setChecked(true);
            etLoginEmail.setText(prefsManager.getSavedEmail());
        }

        btnLogin.setOnClickListener(v -> performLogin());

        tvGoToSignUp.setOnClickListener(v -> {
            if (isFinishing() || isDestroyed()) return;
            startActivity(new Intent(LoginActivity.this, SignUpActivity.class));
        });
    }

    private void performLogin() {
        String email = etLoginEmail.getText() != null ? etLoginEmail.getText().toString().trim() : "";
        String password = etLoginPassword.getText() != null ? etLoginPassword.getText().toString().trim() : "";

        if (TextUtils.isEmpty(email)) {
            etLoginEmail.setError("Email is required");
            etLoginEmail.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(password)) {
            etLoginPassword.setError("Password is required");
            etLoginPassword.requestFocus();
            return;
        }

        // Remember email preference
        if (cbRememberEmail.isChecked()) {
            prefsManager.setRememberEmail(true, email);
        } else {
            prefsManager.setRememberEmail(false, "");
        }

        btnLogin.setEnabled(false);
        Toast.makeText(this, "Logging in...", Toast.LENGTH_SHORT).show();

        try {
            mAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        if (isFinishing() || isDestroyed()) return;
                        btnLogin.setEnabled(true);
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (user != null) {
                                fetchUserProfile(user.getUid(), email);
                            }
                        } else {
                            String err = task.getException() != null ? task.getException().getMessage() : "Authentication failed";
                            Toast.makeText(LoginActivity.this, "Error: " + err, Toast.LENGTH_LONG).show();
                        }
                    });
        } catch (Exception e) {
            btnLogin.setEnabled(true);
            Toast.makeText(this, "Exception: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void fetchUserProfile(String uid, String emailFallback) {
        db.collection("users").document(uid).get()
                .addOnCompleteListener(task -> {
                    if (isFinishing() || isDestroyed()) return;
                    String name = "Employee";
                    String role = "Employee";
                    String phone = "";

                    if (task.isSuccessful()) {
                        DocumentSnapshot doc = task.getResult();
                        if (doc != null && doc.exists()) {
                            name = doc.getString("name");
                            if (name == null) name = "Employee";
                            role = doc.getString("role");
                            if (role == null) role = "Employee";
                            phone = doc.getString("phone");
                            if (phone == null) phone = "";
                        }
                    }

                    prefsManager.saveSession(uid, name, emailFallback, phone, role);

                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    intent.putExtra("email", emailFallback);
                    intent.putExtra("role", role);
                    startActivity(intent);
                    finish();
                });
    }
}
