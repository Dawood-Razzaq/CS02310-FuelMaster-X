package com.uol.fuelmaster;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import com.uol.fuelmaster.models.FuelRecord;
import com.uol.fuelmaster.utils.PrefsManager;
import com.uol.fuelmaster.utils.StationUtils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

// Lab 2, 7, 8, 12: Add/Edit Record Activity handling record creation and updates with live rate fetching and amount calculation
public class AddEditRecordActivity extends AppCompatActivity {
    private ImageView ivAddEditBack;
    private TextView tvAddEditTitle;
    private Spinner spinnerFuelType, spinnerStatus;
    private TextInputEditText etRatePerLiter, etLiters, etAmountPkr, etEmployeeName, etDate, etNotes;
    private MaterialButton btnSaveRecord;

    private FirebaseFirestore db;
    private PrefsManager prefsManager;

    private boolean isEditMode = false;
    private String editRecordId = null;
    private double currentActiveRate = 301.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_record);

        db = FirebaseFirestore.getInstance();
        prefsManager = new PrefsManager(this);

        ivAddEditBack = findViewById(R.id.ivAddEditBack);
        tvAddEditTitle = findViewById(R.id.tvAddEditTitle);
        spinnerFuelType = findViewById(R.id.spinnerFuelType);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        etRatePerLiter = findViewById(R.id.etRatePerLiter);
        etLiters = findViewById(R.id.etLiters);
        etAmountPkr = findViewById(R.id.etAmountPkr);
        etEmployeeName = findViewById(R.id.etEmployeeName);
        etDate = findViewById(R.id.etDate);
        etNotes = findViewById(R.id.etNotes);
        btnSaveRecord = findViewById(R.id.btnSaveRecord);

        ivAddEditBack.setOnClickListener(v -> finish());

        setupSpinners();
        checkIntentExtras();
        setupTextWatchers();

        etDate.setOnClickListener(v -> showDatePicker());
        btnSaveRecord.setOnClickListener(v -> validateAndSave());
    }

    private void setupSpinners() {
        String[] fuelTypes = {"Petrol RON-92", "High-Speed Diesel"};
        ArrayAdapter<String> fuelAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, fuelTypes);
        spinnerFuelType.setAdapter(fuelAdapter);

        String[] statuses = {"Pending", "Approved", "Completed"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statuses);
        spinnerStatus.setAdapter(statusAdapter);
    }

    private void checkIntentExtras() {
        Bundle extras = getIntent().getExtras();
        if (extras != null && extras.containsKey("recordId")) {
            isEditMode = true;
            editRecordId = extras.getString("recordId");
            tvAddEditTitle.setText("Edit Fuel Record");
            btnSaveRecord.setText("Update Fuel Record");

            String fuelType = extras.getString("fuelType");
            if ("High-Speed Diesel".equals(fuelType)) {
                spinnerFuelType.setSelection(1);
            } else {
                spinnerFuelType.setSelection(0);
            }

            double rate = extras.getDouble("ratePerLiter", 301.0);
            currentActiveRate = rate;
            etRatePerLiter.setText(String.valueOf(rate));

            double liters = extras.getDouble("liters", 0.0);
            etLiters.setText(String.valueOf(liters));

            long amount = extras.getLong("amountPkr", 0);
            etAmountPkr.setText(String.valueOf(amount));

            String empName = extras.getString("employeeName");
            etEmployeeName.setText(empName);

            String date = extras.getString("date");
            etDate.setText(date);

            String status = extras.getString("status");
            if ("Approved".equals(status)) spinnerStatus.setSelection(1);
            else if ("Completed".equals(status)) spinnerStatus.setSelection(2);
            else spinnerStatus.setSelection(0);

            String notes = extras.getString("notes");
            etNotes.setText(notes);
        } else {
            tvAddEditTitle.setText("Add Fuel Record");
            btnSaveRecord.setText("Save Fuel Record");
            etEmployeeName.setText(StationUtils.capitalizeFirst(prefsManager.getName()));
            etDate.setText(StationUtils.todayDisplayDate());

            fetchLiveRatesForSpinnerSelection();
        }
    }

    private void fetchLiveRatesForSpinnerSelection() {
        db.collection("station_config").document("fuel_rates").get()
                .addOnCompleteListener(task -> {
                    if (isFinishing() || isDestroyed()) return;
                    double petrolRate = 301.0;
                    double dieselRate = 314.0;
                    if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                        Double p = task.getResult().getDouble("petrolRate");
                        Double d = task.getResult().getDouble("dieselRate");
                        if (p != null) petrolRate = p;
                        if (d != null) dieselRate = d;
                    }

                    boolean isDiesel = spinnerFuelType.getSelectedItemPosition() == 1;
                    currentActiveRate = isDiesel ? dieselRate : petrolRate;
                    etRatePerLiter.setText(String.valueOf(currentActiveRate));
                    calculateAmount();
                });

        spinnerFuelType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!isEditMode) {
                    db.collection("station_config").document("fuel_rates").get()
                            .addOnCompleteListener(task -> {
                                if (isFinishing() || isDestroyed()) return;
                                double rate = position == 1 ? 314.0 : 301.0;
                                if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                                    Double r = task.getResult().getDouble(position == 1 ? "dieselRate" : "petrolRate");
                                    if (r != null) rate = r;
                                }
                                currentActiveRate = rate;
                                etRatePerLiter.setText(String.valueOf(currentActiveRate));
                                calculateAmount();
                            });
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupTextWatchers() {
        etLiters.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateAmount();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void calculateAmount() {
        try {
            String litersStr = etLiters.getText() != null ? etLiters.getText().toString().trim() : "";
            if (TextUtils.isEmpty(litersStr)) {
                etAmountPkr.setText("0");
                return;
            }
            double liters = Double.parseDouble(litersStr);
            long amount = Math.round(liters * currentActiveRate);
            etAmountPkr.setText(String.valueOf(amount));
        } catch (Exception e) {
            etAmountPkr.setText("0");
        }
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            cal.set(year, month, dayOfMonth);
            String displayDate = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(cal.getTime());
            etDate.setText(displayDate);
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void validateAndSave() {
        try {
            String fuelType = spinnerFuelType.getSelectedItem().toString();
            String litersStr = etLiters.getText() != null ? etLiters.getText().toString().trim() : "";
            String empName = etEmployeeName.getText() != null ? etEmployeeName.getText().toString().trim() : "";
            String date = etDate.getText() != null ? etDate.getText().toString().trim() : "";
            String status = spinnerStatus.getSelectedItem().toString();
            String notes = etNotes.getText() != null ? etNotes.getText().toString().trim() : "";

            if (TextUtils.isEmpty(litersStr)) {
                etLiters.setError("Liters required");
                etLiters.requestFocus();
                return;
            }

            double liters = Double.parseDouble(litersStr);
            if (liters <= 0) {
                etLiters.setError("Liters must be greater than 0");
                etLiters.requestFocus();
                return;
            }

            if (TextUtils.isEmpty(empName)) {
                etEmployeeName.setError("Employee name required");
                etEmployeeName.requestFocus();
                return;
            }

            long amountPkr = Math.round(liters * currentActiveRate);
            String dateKey = StationUtils.todayDateKey();
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
                Date parsedDate = sdf.parse(date);
                if (parsedDate != null) {
                    dateKey = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(parsedDate);
                }
            } catch (Exception ignored) {}

            btnSaveRecord.setEnabled(false);

            if (isEditMode) {
                Map<String, Object> updateMap = new HashMap<>();
                updateMap.put("fuelType", fuelType);
                updateMap.put("liters", liters);
                updateMap.put("ratePerLiter", currentActiveRate);
                updateMap.put("amountPkr", amountPkr);
                updateMap.put("employeeName", empName);
                updateMap.put("date", date);
                updateMap.put("dateKey", dateKey);
                updateMap.put("status", status);
                updateMap.put("notes", notes);

                db.collection("fuel_records").document(editRecordId).update(updateMap)
                        .addOnCompleteListener(task -> {
                            if (isFinishing() || isDestroyed()) return;
                            btnSaveRecord.setEnabled(true);
                            if (task.isSuccessful()) {
                                Toast.makeText(AddEditRecordActivity.this, "Record updated successfully", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Toast.makeText(AddEditRecordActivity.this, "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                            }
                        });
            } else {
                String recordId = UUID.randomUUID().toString();
                long timestamp = System.currentTimeMillis();
                String createdBy = prefsManager.getUid();

                FuelRecord record = new FuelRecord(recordId, fuelType, liters, currentActiveRate, amountPkr,
                        empName, date, dateKey, status, notes, createdBy, timestamp);

                db.collection("fuel_records").document(recordId).set(record)
                        .addOnCompleteListener(task -> {
                            if (isFinishing() || isDestroyed()) return;
                            btnSaveRecord.setEnabled(true);
                            if (task.isSuccessful()) {
                                Toast.makeText(AddEditRecordActivity.this, "Fuel record saved successfully", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Toast.makeText(AddEditRecordActivity.this, "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                            }
                        });
            }

        } catch (Exception e) {
            btnSaveRecord.setEnabled(true);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
