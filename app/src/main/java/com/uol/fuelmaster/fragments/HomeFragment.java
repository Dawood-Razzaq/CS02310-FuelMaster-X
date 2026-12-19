package com.uol.fuelmaster.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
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
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.uol.fuelmaster.AddEditRecordActivity;
import com.uol.fuelmaster.MainActivity;
import com.uol.fuelmaster.R;
import com.uol.fuelmaster.models.FuelRecord;
import com.uol.fuelmaster.models.NoticeItem;
import com.uol.fuelmaster.utils.PrefsManager;
import com.uol.fuelmaster.utils.StationUtils;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Lab 4, 7, 10: Home Fragment handling live fuel rates, whole-day sales KPI, quick actions, and recent notices
public class HomeFragment extends Fragment {
    private TextView tvHomeDate, tvHomeWelcome, tvHomeRolePill, tvPetrolRate, tvDieselRate, tvEditRates;
    private TextView tvSaleHeaderDate, tvTodayTotalSale, tvTodayTotalLiters, tvPetrolBreakdown, tvDieselBreakdown;
    private TextView tvNoticePreview1, tvNoticePreview2;
    private ImageView ivHomeBell, ivHomeAvatar;
    private View btnQuickLogFuel;
    private MaterialButton btnQuickAttendance;

    private FirebaseFirestore db;
    private FirebaseDatabase rtdb;
    private PrefsManager prefsManager;

    private ListenerRegistration ratesListener;
    private ListenerRegistration salesListener;
    private ValueEventListener noticesListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        db = FirebaseFirestore.getInstance();
        rtdb = FirebaseDatabase.getInstance(StationUtils.RTDB_URL);
        prefsManager = new PrefsManager(requireContext());

        tvHomeDate = view.findViewById(R.id.tvHomeDate);
        tvHomeWelcome = view.findViewById(R.id.tvHomeWelcome);
        tvHomeRolePill = view.findViewById(R.id.tvHomeRolePill);
        tvPetrolRate = view.findViewById(R.id.tvPetrolRate);
        tvDieselRate = view.findViewById(R.id.tvDieselRate);
        tvEditRates = view.findViewById(R.id.tvEditRates);
        tvSaleHeaderDate = view.findViewById(R.id.tvSaleHeaderDate);
        tvTodayTotalSale = view.findViewById(R.id.tvTodayTotalSale);
        tvTodayTotalLiters = view.findViewById(R.id.tvTodayTotalLiters);
        tvPetrolBreakdown = view.findViewById(R.id.tvPetrolBreakdown);
        tvDieselBreakdown = view.findViewById(R.id.tvDieselBreakdown);
        tvNoticePreview1 = view.findViewById(R.id.tvNoticePreview1);
        tvNoticePreview2 = view.findViewById(R.id.tvNoticePreview2);
        ivHomeBell = view.findViewById(R.id.ivHomeBell);
        ivHomeAvatar = view.findViewById(R.id.ivHomeAvatar);
        btnQuickLogFuel = view.findViewById(R.id.btnQuickLogFuel);
        btnQuickAttendance = view.findViewById(R.id.btnQuickAttendance);

        setupHeaderInfo();
        setupClickListeners();
        listenToFuelRates();
        listenToTodaySales();
        listenToRecentNotices();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        setupHeaderInfo();
    }

    private void setupHeaderInfo() {
        if (!isAdded() || getContext() == null) return;
        tvHomeDate.setText(StationUtils.todayFullHeaderDate());
        tvHomeWelcome.setText("Welcome, " + StationUtils.capitalizeFirst(prefsManager.getName()));
        String role = prefsManager.getRole();
        tvHomeRolePill.setText(role != null ? StationUtils.capitalizeFirst(role.trim()) : "Employee");

        if (role != null && role.trim().equalsIgnoreCase("Employee")) {
            btnQuickAttendance.setText("Mark Attendance");
        } else {
            btnQuickAttendance.setText("View Attendance");
        }

        // Show Edit Rates for Owner/Manager
        if (role != null && (role.trim().equalsIgnoreCase("Owner") || role.trim().equalsIgnoreCase("Manager"))) {
            tvEditRates.setVisibility(View.VISIBLE);
        } else {
            tvEditRates.setVisibility(View.GONE);
        }

        // Load Avatar via Glide
        String photoUrl = prefsManager.getUid(); // placeholder or url
        Glide.with(this)
                .load(photoUrl)
                .circleCrop()
                .placeholder(R.drawable.ic_avatar_placeholder)
                .error(R.drawable.ic_avatar_placeholder)
                .into(ivHomeAvatar);
    }

    private void setupClickListeners() {
        ivHomeBell.setOnClickListener(v -> {
            if (isAdded() && getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToTab(R.id.nav_notices);
            }
        });

        ivHomeAvatar.setOnClickListener(v -> {
            if (isAdded() && getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToTab(R.id.nav_profile);
            }
        });

        btnQuickLogFuel.setOnClickListener(v -> {
            if (isAdded() && getContext() != null) {
                startActivity(new Intent(getContext(), AddEditRecordActivity.class));
            }
        });

        btnQuickAttendance.setOnClickListener(v -> {
            if (isAdded() && getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToTab(R.id.nav_attendance);
            }
        });

        tvEditRates.setOnClickListener(v -> showEditRatesDialog());
    }

    private void listenToFuelRates() {
        ratesListener = db.collection("station_config").document("fuel_rates")
                .addSnapshotListener((documentSnapshot, e) -> {
                    if (!isAdded() || getContext() == null) return;
                    if (e != null) return;

                    double petrol = 301.0;
                    double diesel = 314.0;

                    if (documentSnapshot != null && documentSnapshot.exists()) {
                        Double p = documentSnapshot.getDouble("petrolRate");
                        Double d = documentSnapshot.getDouble("dieselRate");
                        if (p != null) petrol = p;
                        if (d != null) diesel = d;
                    } else {
                        // Auto-create if missing
                        Map<String, Object> map = new HashMap<>();
                        map.put("petrolRate", 301.0);
                        map.put("dieselRate", 314.0);
                        db.collection("station_config").document("fuel_rates").set(map);
                    }

                    tvPetrolRate.setText("Rs. " + (int)petrol + " / L");
                    tvDieselRate.setText("Rs. " + (int)diesel + " / L");
                });
    }

    private void showEditRatesDialog() {
        if (!isAdded() || getContext() == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Update Fuel Rates");

        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 32, 48, 16);

        final EditText etPetrol = new EditText(requireContext());
        etPetrol.setHint("Petrol Rate (Rs.)");
        etPetrol.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etPetrol.setText(tvPetrolRate.getText().toString().replaceAll("[^\\d.]", ""));
        layout.addView(etPetrol);

        final EditText etDiesel = new EditText(requireContext());
        etDiesel.setHint("Diesel Rate (Rs.)");
        etDiesel.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etDiesel.setText(tvDieselRate.getText().toString().replaceAll("[^\\d.]", ""));
        layout.addView(etDiesel);

        builder.setView(layout);
        builder.setPositiveButton("Update", (dialog, which) -> {
            try {
                double p = Double.parseDouble(etPetrol.getText().toString().trim());
                double d = Double.parseDouble(etDiesel.getText().toString().trim());
                if (p <= 0 || d <= 0) {
                    Toast.makeText(getContext(), "Rates must be greater than 0", Toast.LENGTH_SHORT).show();
                    return;
                }
                Map<String, Object> map = new HashMap<>();
                map.put("petrolRate", p);
                map.put("dieselRate", d);
                db.collection("station_config").document("fuel_rates").set(map)
                        .addOnSuccessListener(aVoid -> Toast.makeText(getContext(), "Fuel rates updated successfully", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(err -> Toast.makeText(getContext(), "Error: " + err.getMessage(), Toast.LENGTH_SHORT).show());
            } catch (Exception ex) {
                Toast.makeText(getContext(), "Invalid input", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void listenToTodaySales() {
        String todayKey = StationUtils.todayDateKey();
        tvSaleHeaderDate.setText("Whole-Day Sale · " + StationUtils.todayShortDate());

        salesListener = db.collection("fuel_records")
                .whereEqualTo("dateKey", todayKey)
                .addSnapshotListener((value, error) -> {
                    if (!isAdded() || getContext() == null) return;
                    if (error != null || value == null) return;

                    long totalSale = 0;
                    double totalLiters = 0;
                    double petrolLiters = 0;
                    long petrolSale = 0;
                    double dieselLiters = 0;
                    long dieselSale = 0;

                    for (QueryDocumentSnapshot doc : value) {
                        FuelRecord rec = doc.toObject(FuelRecord.class);
                        totalSale += rec.getAmountPkr();
                        totalLiters += rec.getLiters();
                        if ("Petrol RON-92".equals(rec.getFuelType())) {
                            petrolLiters += rec.getLiters();
                            petrolSale += rec.getAmountPkr();
                        } else if ("High-Speed Diesel".equals(rec.getFuelType())) {
                            dieselLiters += rec.getLiters();
                            dieselSale += rec.getAmountPkr();
                        }
                    }

                    tvTodayTotalSale.setText(StationUtils.formatPkr(totalSale));
                    tvTodayTotalLiters.setText(StationUtils.formatLiters(totalLiters));
                    tvPetrolBreakdown.setText("Petrol: " + StationUtils.formatLiters(petrolLiters) + " = " + StationUtils.formatPkr(petrolSale));
                    tvDieselBreakdown.setText("Diesel: " + StationUtils.formatLiters(dieselLiters) + " = " + StationUtils.formatPkr(dieselSale));
                });
    }

    private void listenToRecentNotices() {
        noticesListener = rtdb.getReference("station_notices")
                .orderByChild("timestamp")
                .limitToLast(2)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (!isAdded() || getContext() == null) return;
                        List<NoticeItem> list = new ArrayList<>();
                        for (DataSnapshot ds : snapshot.getChildren()) {
                            NoticeItem item = ds.getValue(NoticeItem.class);
                            if (item != null) list.add(item);
                        }

                        if (list.isEmpty()) {
                            tvNoticePreview1.setText("No announcements yet.");
                            tvNoticePreview2.setVisibility(View.GONE);
                        } else {
                            Collections.reverse(list);
                            tvNoticePreview1.setText("• " + list.get(0).getTitle() + ": " + list.get(0).getMessage());
                            if (list.size() > 1) {
                                tvNoticePreview2.setText("• " + list.get(1).getTitle() + ": " + list.get(1).getMessage());
                                tvNoticePreview2.setVisibility(View.VISIBLE);
                            } else {
                                tvNoticePreview2.setVisibility(View.GONE);
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (ratesListener != null) ratesListener.remove();
        if (salesListener != null) salesListener.remove();
        if (noticesListener != null) rtdb.getReference("station_notices").removeEventListener(noticesListener);
    }
}
