package com.uol.fuelmaster.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.uol.fuelmaster.R;
import com.uol.fuelmaster.adapters.AttendanceAdapter;
import com.uol.fuelmaster.models.AttendanceRecord;
import com.uol.fuelmaster.models.User;
import com.uol.fuelmaster.utils.PrefsManager;
import com.uol.fuelmaster.utils.StationUtils;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

// Lab 9 & 10: Attendance Fragment handling employee check-in and Owner/Manager attendance monitoring & KPI management
public class AttendanceFragment extends Fragment {
    private View layoutEmployeeAttendance, layoutAdminAttendance;
    private TextView tvEmpAttendanceDate, tvKpiTotal, tvKpiOnTime, tvKpiLate, tvKpiAbsent, tvEmptyAdminAtt;
    private MaterialButton btnCheckInNow;
    private RecyclerView recyclerEmpHistory, recyclerAdminAttendance;
    private ChipGroup chipGroupAdminAtt;

    private FirebaseDatabase rtdb;
    private FirebaseFirestore db;
    private PrefsManager prefsManager;

    private AttendanceAdapter empAdapter;
    private AttendanceAdapter adminAdapter;
    private final List<AttendanceRecord> empHistoryList = new ArrayList<>();
    private final List<AttendanceRecord> adminList = new ArrayList<>();
    private final List<AttendanceRecord> adminFilteredList = new ArrayList<>();

    private String adminFilter = "All";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_attendance, container, false);

        rtdb = FirebaseDatabase.getInstance(StationUtils.RTDB_URL);
        db = FirebaseFirestore.getInstance();
        prefsManager = new PrefsManager(requireContext());

        layoutEmployeeAttendance = view.findViewById(R.id.layoutEmployeeAttendance);
        layoutAdminAttendance = view.findViewById(R.id.layoutAdminAttendance);
        tvEmpAttendanceDate = view.findViewById(R.id.tvEmpAttendanceDate);
        btnCheckInNow = view.findViewById(R.id.btnCheckInNow);
        recyclerEmpHistory = view.findViewById(R.id.recyclerEmpHistory);

        tvKpiTotal = view.findViewById(R.id.tvKpiTotal);
        tvKpiOnTime = view.findViewById(R.id.tvKpiOnTime);
        tvKpiLate = view.findViewById(R.id.tvKpiLate);
        tvKpiAbsent = view.findViewById(R.id.tvKpiAbsent);
        chipGroupAdminAtt = view.findViewById(R.id.chipGroupAdminAtt);
        recyclerAdminAttendance = view.findViewById(R.id.recyclerAdminAttendance);
        tvEmptyAdminAtt = view.findViewById(R.id.tvEmptyAdminAtt);

        String role = prefsManager.getRole();
        if ("Owner".equals(role) || "Manager".equals(role)) {
            layoutEmployeeAttendance.setVisibility(View.GONE);
            layoutAdminAttendance.setVisibility(View.VISIBLE);
            setupAdminView();
        } else {
            layoutEmployeeAttendance.setVisibility(View.VISIBLE);
            layoutAdminAttendance.setVisibility(View.GONE);
            setupEmployeeView();
        }

        return view;
    }

    private void setupEmployeeView() {
        if (!isAdded() || getContext() == null) return;
        tvEmpAttendanceDate.setText(StationUtils.todayFullHeaderDate());

        recyclerEmpHistory.setLayoutManager(new LinearLayoutManager(requireContext()));
        empAdapter = new AttendanceAdapter(requireContext(), empHistoryList, false, null);
        recyclerEmpHistory.setAdapter(empAdapter);

        checkTodayCheckedInStatus();

        btnCheckInNow.setOnClickListener(v -> performCheckIn());

        loadEmployeeHistory();
    }

    private void checkTodayCheckedInStatus() {
        String todayKey = StationUtils.todayDateKey();
        String uid = prefsManager.getUid();

        rtdb.getReference("attendance").child(todayKey).child(uid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (!isAdded() || getContext() == null) return;
                        if (snapshot.exists()) {
                            btnCheckInNow.setEnabled(false);
                            btnCheckInNow.setText("✓ Checked In Today");
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void performCheckIn() {
        Calendar cal = Calendar.getInstance();
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int minute = cal.get(Calendar.MINUTE);

        String status = (hour < 8 || (hour == 8 && minute == 0)) ? "On Time" : "Late";
        String timeText = StationUtils.currentTimeText();
        String todayKey = StationUtils.todayDateKey();
        String uid = prefsManager.getUid();
        String name = prefsManager.getName();
        String role = prefsManager.getRole();
        String day = StationUtils.todayDayName();
        String date = StationUtils.todayDisplayDate();
        long timestamp = System.currentTimeMillis();

        AttendanceRecord record = new AttendanceRecord(uid, name, role, day, date, todayKey, timeText, status, timestamp);

        rtdb.getReference("attendance").child(todayKey).child(uid).setValue(record)
                .addOnSuccessListener(aVoid -> {
                    if (!isAdded() || getContext() == null) return;
                    Toast.makeText(getContext(), "Checked in successfully (" + status + ")", Toast.LENGTH_SHORT).show();
                    btnCheckInNow.setEnabled(false);
                    btnCheckInNow.setText("✓ Checked In Today");
                    loadEmployeeHistory();
                })
                .addOnFailureListener(e -> {
                    if (!isAdded() || getContext() == null) return;
                    Toast.makeText(getContext(), "Check-in failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void loadEmployeeHistory() {
        rtdb.getReference("attendance").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!isAdded() || getContext() == null) return;
                empHistoryList.clear();
                String uid = prefsManager.getUid();

                for (DataSnapshot dateSnap : snapshot.getChildren()) {
                    DataSnapshot userSnap = dateSnap.child(uid);
                    if (userSnap.exists()) {
                        AttendanceRecord rec = userSnap.getValue(AttendanceRecord.class);
                        if (rec != null) empHistoryList.add(rec);
                    }
                }

                empHistoryList.sort((a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()));
                if (empAdapter != null) empAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void setupAdminView() {
        if (!isAdded() || getContext() == null) return;

        recyclerAdminAttendance.setLayoutManager(new LinearLayoutManager(requireContext()));
        adminAdapter = new AttendanceAdapter(requireContext(), adminFilteredList, true, record -> {
            showMarkAbsentDialog(record);
        });
        recyclerAdminAttendance.setAdapter(adminAdapter);

        chipGroupAdminAtt.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chipAttAll) adminFilter = "All";
            else if (checkedId == R.id.chipAttOnTime) adminFilter = "On Time";
            else if (checkedId == R.id.chipAttLate) adminFilter = "Late";
            else if (checkedId == R.id.chipAttAbsent) adminFilter = "Absent";
            filterAdminList();
        });

        loadAdminAttendanceData();
    }

    private void loadAdminAttendanceData() {
        String todayKey = StationUtils.todayDateKey();

        db.collection("users").whereEqualTo("role", "Employee").get()
                .addOnCompleteListener(userTask -> {
                    if (!isAdded() || getContext() == null) return;
                    List<User> employees = new ArrayList<>();
                    if (userTask.isSuccessful() && userTask.getResult() != null) {
                        for (QueryDocumentSnapshot doc : userTask.getResult()) {
                            User u = doc.toObject(User.class);
                            employees.add(u);
                        }
                    }

                    rtdb.getReference("attendance").child(todayKey).addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (!isAdded() || getContext() == null) return;
                            adminList.clear();

                            int total = employees.size();
                            int onTimeCount = 0;
                            int lateCount = 0;
                            int absentCount = 0;

                            String day = StationUtils.todayDayName();
                            String date = StationUtils.todayDisplayDate();

                            for (User emp : employees) {
                                DataSnapshot empSnap = snapshot.child(emp.getUid());
                                if (empSnap.exists()) {
                                    AttendanceRecord rec = empSnap.getValue(AttendanceRecord.class);
                                    if (rec != null) {
                                        adminList.add(rec);
                                        if ("On Time".equals(rec.getStatus())) onTimeCount++;
                                        else if ("Late".equals(rec.getStatus())) lateCount++;
                                        else absentCount++;
                                    }
                                } else {
                                    absentCount++;
                                    AttendanceRecord absentRec = new AttendanceRecord(
                                            emp.getUid(), emp.getName(), "Employee", day, date, todayKey, "—", "Absent", System.currentTimeMillis()
                                    );
                                    adminList.add(absentRec);
                                }
                            }

                            tvKpiTotal.setText(String.valueOf(total));
                            tvKpiOnTime.setText(String.valueOf(onTimeCount));
                            tvKpiLate.setText(String.valueOf(lateCount));
                            tvKpiAbsent.setText(String.valueOf(absentCount));

                            filterAdminList();
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {}
                    });
                });
    }

    private void showMarkAbsentDialog(AttendanceRecord record) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Mark " + record.getEmployeeName() + " Absent?")
                .setMessage("This will update their attendance status to Absent.")
                .setPositiveButton("Mark Absent", (dialog, which) -> {
                    String todayKey = StationUtils.todayDateKey();
                    AttendanceRecord absentRec = new AttendanceRecord(
                            record.getUid(), record.getEmployeeName(), record.getRole(), record.getDay(), record.getDate(),
                            todayKey, "—", "Absent", System.currentTimeMillis()
                    );
                    rtdb.getReference("attendance").child(todayKey).child(record.getUid()).setValue(absentRec)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(getContext(), "Marked absent", Toast.LENGTH_SHORT).show();
                                loadAdminAttendanceData();
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void filterAdminList() {
        adminFilteredList.clear();
        for (AttendanceRecord rec : adminList) {
            if ("All".equals(adminFilter) || rec.getStatus().equals(adminFilter)) {
                adminFilteredList.add(rec);
            }
        }
        if (adminAdapter != null) adminAdapter.notifyDataSetChanged();
        if (tvEmptyAdminAtt != null) {
            if (adminFilteredList.isEmpty()) tvEmptyAdminAtt.setVisibility(View.VISIBLE);
            else tvEmptyAdminAtt.setVisibility(View.GONE);
        }
    }
}
