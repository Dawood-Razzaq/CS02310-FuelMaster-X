package com.uol.fuelmaster;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.uol.fuelmaster.models.User;
import com.uol.fuelmaster.utils.PrefsManager;

// Lab 11: Sign Up Activity with Firebase Auth and Firestore role-based registration and station authorization code check
public class SignUpActivity extends AppCompatActivity {
    private TextInputEditText etSignUpName, etSignUpEmail, etSignUpPhone, etSignUpPassword, etAuthCode;
    private TextInputLayout tilAuthCode;
    private Spinner spinnerRole;
    private MaterialButton btnSignUp;
    private ImageView ivBack;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private PrefsManager prefsManager;
    private String selectedRole = "Employee";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        prefsManager = new PrefsManager(this);

        etSignUpName = findViewById(R.id.etSignUpName);
        etSignUpEmail = findViewById(R.id.etSignUpEmail);
        etSignUpPhone = findViewById(R.id.etSignUpPhone);
        etSignUpPassword = findViewById(R.id.etSignUpPassword);
        etAuthCode = findViewById(R.id.etAuthCode);
        tilAuthCode = findViewById(R.id.tilAuthCode);
        spinnerRole = findViewById(R.id.spinnerRole);
        btnSignUp = findViewById(R.id.btnSignUp);
        ivBack = findViewById(R.id.ivBack);

        ivBack.setOnClickListener(v -> finish());

        // Setup Role Spinner
        String[] roles = {"Employee", "Manager", "Owner"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, roles);
        spinnerRole.setAdapter(adapter);

        spinnerRole.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedRole = roles[position];
                if ("Employee".equals(selectedRole)) {
                    tilAuthCode.setVisibility(View.GONE);
                } else {
                    tilAuthCode.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedRole = "Employee";
                tilAuthCode.setVisibility(View.GONE);
            }
        });

        btnSignUp.setOnClickListener(v -> validateAndRegister());
    }

    private void validateAndRegister() {
        String name = etSignUpName.getText() != null ? etSignUpName.getText().toString().trim() : "";
        String email = etSignUpEmail.getText() != null ? etSignUpEmail.getText().toString().trim() : "";
        String phone = etSignUpPhone.getText() != null ? etSignUpPhone.getText().toString().trim() : "";
        String password = etSignUpPassword.getText() != null ? etSignUpPassword.getText().toString().trim() : "";
        String authCode = etAuthCode.getText() != null ? etAuthCode.getText().toString().trim() : "";

        if (TextUtils.isEmpty(name)) {
            etSignUpName.setError("Name is required");
            etSignUpName.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(email)) {
            etSignUpEmail.setError("Email is required");
            etSignUpEmail.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(phone)) {
            etSignUpPhone.setError("Phone is required");
            etSignUpPhone.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(password) || password.length() < 6) {
            etSignUpPassword.setError("Password must be at least 6 characters");
            etSignUpPassword.requestFocus();
            return;
        }

        if (!"Employee".equals(selectedRole)) {
            if (TextUtils.isEmpty(authCode)) {
                etAuthCode.setError("Station Authorization Code required for " + selectedRole);
                etAuthCode.requestFocus();
                return;
            }
            verifyAuthCodeAndRegister(name, email, phone, password, authCode);
        } else {
            registerUserInFirebase(name, email, phone, password);
        }
    }

    private void verifyAuthCodeAndRegister(String name, String email, String phone, String password, String enteredCode) {
        btnSignUp.setEnabled(false);
        Toast.makeText(this, "Verifying authorization code...", Toast.LENGTH_SHORT).show();

        db.collection("station_config").document("access_codes").get()
                .addOnCompleteListener(task -> {
                    if (isFinishing() || isDestroyed()) return;
                    String expectedManager = "MGR-2026";
                    String expectedOwner = "OWN-2026";

                    if (task.isSuccessful()) {
                        DocumentSnapshot doc = task.getResult();
                        if (doc != null && doc.exists()) {
                            String mCode = doc.getString("managerCode");
                            String oCode = doc.getString("ownerCode");
                            if (mCode != null) expectedManager = mCode;
                            if (oCode != null) expectedOwner = oCode;
                        }
                    }

                    boolean isValid = false;
                    if ("Manager".equals(selectedRole) && enteredCode.equals(expectedManager)) {
                        isValid = true;
                    } else if ("Owner".equals(selectedRole) && enteredCode.equals(expectedOwner)) {
                        isValid = true;
                    }

                    if (isValid) {
                        // Note: In production apps, role promotion is enforced via Cloud Functions / Firestore Security Rules.
                        registerUserInFirebase(name, email, phone, password);
                    } else {
                        btnSignUp.setEnabled(true);
                        etAuthCode.setError("Invalid station authorization code");
                        Toast.makeText(SignUpActivity.this, "Invalid authorization code for " + selectedRole, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void registerUserInFirebase(String name, String email, String phone, String password) {
        btnSignUp.setEnabled(false);
        Toast.makeText(this, "Creating account...", Toast.LENGTH_SHORT).show();

        try {
            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        if (isFinishing() || isDestroyed()) return;
                        if (task.isSuccessful()) {
                            FirebaseUser firebaseUser = mAuth.getCurrentUser();
                            if (firebaseUser != null) {
                                String uid = firebaseUser.getUid();
                                User userObj = new User(uid, name, email, phone, selectedRole, "");
                                db.collection("users").document(uid).set(userObj)
                                        .addOnCompleteListener(storeTask -> {
                                            if (isFinishing() || isDestroyed()) return;
                                            btnSignUp.setEnabled(true);
                                            if (storeTask.isSuccessful()) {
                                                prefsManager.saveSession(uid, name, email, phone, selectedRole);
                                                Toast.makeText(SignUpActivity.this, "Account created successfully!", Toast.LENGTH_SHORT).show();
                                                Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
                                                intent.putExtra("email", email);
                                                intent.putExtra("role", selectedRole);
                                                startActivity(intent);
                                                finish();
                                            } else {
                                                Toast.makeText(SignUpActivity.this, "Failed to save profile: " + storeTask.getException(), Toast.LENGTH_LONG).show();
                                            }
                                        });
                            }
                        } else {
                            btnSignUp.setEnabled(true);
                            String err = task.getException() != null ? task.getException().getMessage() : "Registration failed";
                            Toast.makeText(SignUpActivity.this, "Error: " + err, Toast.LENGTH_LONG).show();
                        }
                    });
        } catch (Exception e) {
            btnSignUp.setEnabled(true);
            Toast.makeText(this, "Exception: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
