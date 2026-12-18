package com.uol.fuelmaster.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.uol.fuelmaster.LoginActivity;
import com.uol.fuelmaster.R;
import com.uol.fuelmaster.utils.PrefsManager;
import com.uol.fuelmaster.utils.StationUtils;
import java.util.HashMap;
import java.util.Map;

// Lab 4, 8, 11: Profile Fragment handling user profile viewing/refreshing, owner station access codes management, app preferences, and secure logout
public class ProfileFragment extends Fragment {
    private ImageView ivProfileAvatar;
    private TextView tvProfileName, tvProfileEmail, tvProfilePhone, tvProfileRole, tvCodesDisplay;
    private View cardStationCodes;
    private MaterialButton btnUpdateCodes, btnSavePreferences, btnLogout;
    private MaterialSwitch switchRememberEmail, switchCompactView, switchShiftTips;

    private FirebaseFirestore db;
    private PrefsManager prefsManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        db = FirebaseFirestore.getInstance();
        prefsManager = new PrefsManager(requireContext());

        ivProfileAvatar = view.findViewById(R.id.ivProfileAvatar);
        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        tvProfilePhone = view.findViewById(R.id.tvProfilePhone);
        tvProfileRole = view.findViewById(R.id.tvProfileRole);
        tvCodesDisplay = view.findViewById(R.id.tvCodesDisplay);
        cardStationCodes = view.findViewById(R.id.cardStationCodes);
        btnUpdateCodes = view.findViewById(R.id.btnUpdateCodes);
        btnSavePreferences = view.findViewById(R.id.btnSavePreferences);
        btnLogout = view.findViewById(R.id.btnLogout);
        switchRememberEmail = view.findViewById(R.id.switchRememberEmail);
        switchCompactView = view.findViewById(R.id.switchCompactView);
        switchShiftTips = view.findViewById(R.id.switchShiftTips);

        loadProfileData();
        setupPreferencesUI();
        setupListeners();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadProfileData();
    }

    private void loadProfileData() {
        if (!isAdded() || getContext() == null) return;

        String uid = prefsManager.getUid();
        String role = prefsManager.getRole();

        tvProfileName.setText(StationUtils.capitalizeFirst(prefsManager.getName()));
        tvProfileEmail.setText(prefsManager.getEmail());
        tvProfilePhone.setText(TextUtils.isEmpty(prefsManager.getPhone()) ? "—" : prefsManager.getPhone());
        tvProfileRole.setText(role);

        Glide.with(this)
                .load(uid)
                .circleCrop()
                .placeholder(R.drawable.ic_avatar_placeholder)
                .error(R.drawable.ic_avatar_placeholder)
                .into(ivProfileAvatar);

        if ("Owner".equals(role)) {
            cardStationCodes.setVisibility(View.VISIBLE);
            fetchAccessCodes();
        } else {
            cardStationCodes.setVisibility(View.GONE);
        }
    }

    private void fetchAccessCodes() {
        db.collection("station_config").document("access_codes").get()
                .addOnCompleteListener(task -> {
                    if (!isAdded() || getContext() == null) return;
                    String mgr = "MGR-2026";
                    String own = "OWN-2026";
                    if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                        DocumentSnapshot doc = task.getResult();
                        String m = doc.getString("managerCode");
                        String o = doc.getString("ownerCode");
                        if (m != null) mgr = m;
                        if (o != null) own = o;
                    }
                    tvCodesDisplay.setText("Manager: " + mgr + "\nOwner: " + own);
                });
    }

    private void setupPreferencesUI() {
        switchRememberEmail.setChecked(prefsManager.isRememberEmail());
        switchCompactView.setChecked(prefsManager.isCompactView());
        switchShiftTips.setChecked(prefsManager.isShiftTips());
    }

    private void setupListeners() {
        btnUpdateCodes.setOnClickListener(v -> showUpdateCodesDialog());

        btnSavePreferences.setOnClickListener(v -> {
            boolean rem = switchRememberEmail.isChecked();
            boolean comp = switchCompactView.isChecked();
            boolean tips = switchShiftTips.isChecked();

            prefsManager.setRememberEmail(rem, prefsManager.getEmail());
            prefsManager.setCompactView(comp);
            prefsManager.setShiftTips(tips);

            Toast.makeText(getContext(), "Preferences saved successfully", Toast.LENGTH_SHORT).show();
        });

        btnLogout.setOnClickListener(v -> showLogoutConfirmationDialog());
    }

    private void showUpdateCodesDialog() {
        if (!isAdded() || getContext() == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Update Station Access Codes");

        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 32, 48, 16);

        final EditText etMgr = new EditText(requireContext());
        etMgr.setHint("New Manager Code");
        layout.addView(etMgr);

        final EditText etOwn = new EditText(requireContext());
        etOwn.setHint("New Owner Code");
        layout.addView(etOwn);

        builder.setView(layout);
        builder.setPositiveButton("Save Codes", (dialog, which) -> {
            String mCode = etMgr.getText().toString().trim();
            String oCode = etOwn.getText().toString().trim();

            if (TextUtils.isEmpty(mCode) || TextUtils.isEmpty(oCode)) {
                Toast.makeText(getContext(), "Codes cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, Object> map = new HashMap<>();
            map.put("managerCode", mCode);
            map.put("ownerCode", oCode);

            db.collection("station_config").document("access_codes").set(map)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(getContext(), "Access codes updated", Toast.LENGTH_SHORT).show();
                        fetchAccessCodes();
                    })
                    .addOnFailureListener(e -> Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showLogoutConfirmationDialog() {
        if (!isAdded() || getContext() == null) return;
        new AlertDialog.Builder(requireContext())
                .setTitle("Logout?")
                .setMessage("Are you sure you want to log out of FuelMaster?")
                .setPositiveButton("Logout", (dialog, which) -> performLogout())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void performLogout() {
        try {
            FirebaseAuth.getInstance().signOut();
            prefsManager.clearSession();
            if (isAdded() && getContext() != null) {
                Intent intent = new Intent(getContext(), LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                requireActivity().finish();
            }
        } catch (Exception e) {
            Toast.makeText(getContext(), "Error during logout: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
