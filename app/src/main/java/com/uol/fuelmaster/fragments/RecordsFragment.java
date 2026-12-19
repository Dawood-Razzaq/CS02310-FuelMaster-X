package com.uol.fuelmaster.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.uol.fuelmaster.AddEditRecordActivity;
import com.uol.fuelmaster.RecordDetailActivity;
import com.uol.fuelmaster.R;
import com.uol.fuelmaster.adapters.FuelRecordAdapter;
import com.uol.fuelmaster.models.FuelRecord;
import com.uol.fuelmaster.utils.StationUtils;
import java.util.ArrayList;
import java.util.List;

// Lab 7, 10, 12: Records Fragment with live Firestore syncing, search filtering, and fuel category chips
public class RecordsFragment extends Fragment {
    private TextInputEditText etSearchRecords;
    private ChipGroup chipGroupFilter;
    private Chip chipAll, chipPetrol, chipDiesel;
    private TextView tvRecordsSummary, tvEmptyRecords;
    private RecyclerView recyclerViewRecords;
    private FloatingActionButton fabAddRecord;

    private FirebaseFirestore db;
    private ListenerRegistration recordsListener;
    private FuelRecordAdapter adapter;
    private final List<FuelRecord> allRecords = new ArrayList<>();
    private final List<FuelRecord> filteredRecords = new ArrayList<>();

    private String currentFilter = "All";
    private String currentQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_records, container, false);

        db = FirebaseFirestore.getInstance();

        etSearchRecords = view.findViewById(R.id.etSearchRecords);
        chipGroupFilter = view.findViewById(R.id.chipGroupFilter);
        chipAll = view.findViewById(R.id.chipAll);
        chipPetrol = view.findViewById(R.id.chipPetrol);
        chipDiesel = view.findViewById(R.id.chipDiesel);
        tvRecordsSummary = view.findViewById(R.id.tvRecordsSummary);
        tvEmptyRecords = view.findViewById(R.id.tvEmptyRecords);
        recyclerViewRecords = view.findViewById(R.id.recyclerViewRecords);
        fabAddRecord = view.findViewById(R.id.fabAddRecord);

        recyclerViewRecords.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new FuelRecordAdapter(requireContext(), filteredRecords, record -> {
            if (isAdded() && getContext() != null) {
                Intent intent = new Intent(getContext(), RecordDetailActivity.class);
                intent.putExtra("recordId", record.getRecordId());
                intent.putExtra("fuelType", record.getFuelType());
                intent.putExtra("liters", record.getLiters());
                intent.putExtra("ratePerLiter", record.getRatePerLiter());
                intent.putExtra("amountPkr", record.getAmountPkr());
                intent.putExtra("employeeName", record.getEmployeeName());
                intent.putExtra("date", record.getDate());
                intent.putExtra("status", record.getStatus());
                intent.putExtra("notes", record.getNotes());
                intent.putExtra("createdBy", record.getCreatedBy());
                startActivity(intent);
            }
        });
        recyclerViewRecords.setAdapter(adapter);

        setupListeners();
        listenToRecords();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    private void setupListeners() {
        etSearchRecords.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s != null ? s.toString().trim() : "";
                filterAndDisplayRecords();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        chipGroupFilter.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chipAll) {
                currentFilter = "All";
            } else if (checkedId == R.id.chipPetrol) {
                currentFilter = "Petrol";
            } else if (checkedId == R.id.chipDiesel) {
                currentFilter = "Diesel";
            }
            filterAndDisplayRecords();
        });

        fabAddRecord.setOnClickListener(v -> {
            if (isAdded() && getContext() != null) {
                startActivity(new Intent(getContext(), AddEditRecordActivity.class));
            }
        });
    }

    private void listenToRecords() {
        recordsListener = db.collection("fuel_records")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (!isAdded() || getContext() == null) return;
                    if (error != null || value == null) return;

                    allRecords.clear();
                    for (QueryDocumentSnapshot doc : value) {
                        FuelRecord rec = doc.toObject(FuelRecord.class);
                        allRecords.add(rec);
                    }
                    filterAndDisplayRecords();
                });
    }

    private void filterAndDisplayRecords() {
        filteredRecords.clear();
        double shownLiters = 0;
        long shownAmount = 0;

        for (FuelRecord rec : allRecords) {
            boolean matchesCategory = true;
            if ("Petrol".equals(currentFilter)) {
                matchesCategory = rec.getFuelType() != null && rec.getFuelType().contains("Petrol");
            } else if ("Diesel".equals(currentFilter)) {
                matchesCategory = rec.getFuelType() != null && rec.getFuelType().contains("Diesel");
            }

            boolean matchesSearch = true;
            if (!currentQuery.isEmpty()) {
                String q = currentQuery.toLowerCase();
                String emp = rec.getEmployeeName() != null ? rec.getEmployeeName().toLowerCase() : "";
                String type = rec.getFuelType() != null ? rec.getFuelType().toLowerCase() : "";
                String date = rec.getDate() != null ? rec.getDate().toLowerCase() : "";
                String notes = rec.getNotes() != null ? rec.getNotes().toLowerCase() : "";
                matchesSearch = emp.contains(q) || type.contains(q) || date.contains(q) || notes.contains(q);
            }

            if (matchesCategory && matchesSearch) {
                filteredRecords.add(rec);
                shownLiters += rec.getLiters();
                shownAmount += rec.getAmountPkr();
            }
        }

        if (adapter != null) adapter.notifyDataSetChanged();

        if (filteredRecords.isEmpty()) {
            tvEmptyRecords.setVisibility(View.VISIBLE);
        } else {
            tvEmptyRecords.setVisibility(View.GONE);
        }

        tvRecordsSummary.setText("Shown: " + StationUtils.formatLiters(shownLiters) + " • " + StationUtils.formatPkr(shownAmount));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (recordsListener != null) recordsListener.remove();
    }
}
