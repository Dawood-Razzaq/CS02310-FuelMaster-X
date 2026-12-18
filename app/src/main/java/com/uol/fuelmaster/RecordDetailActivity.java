package com.uol.fuelmaster;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.uol.fuelmaster.utils.PrefsManager;
import com.uol.fuelmaster.utils.StationUtils;

// Lab 5, 8, 12: Record Detail Activity handling viewing, editing permission checks, and AlertDialog confirmation for deletion
public class RecordDetailActivity extends AppCompatActivity {
    private ImageView ivDetailBack;
    private TextView tvDetailFuelType, tvDetailStatus, tvDetailAmount, tvDetailLiters, tvDetailRate, tvDetailEmployee, tvDetailDate, tvDetailNotes, tvDetailReadOnlyNotice;
    private View layoutDetailActions;
    private MaterialButton btnDetailEdit, btnDetailDelete;

    private FirebaseFirestore db;
    private PrefsManager prefsManager;

    private String recordId, fuelType, employeeName, date, status, notes, createdBy;
    private double liters, ratePerLiter;
    private long amountPkr;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_record_detail);

        db = FirebaseFirestore.getInstance();
        prefsManager = new PrefsManager(this);

        ivDetailBack = findViewById(R.id.ivDetailBack);
        tvDetailFuelType = findViewById(R.id.tvDetailFuelType);
        tvDetailStatus = findViewById(R.id.tvDetailStatus);
        tvDetailAmount = findViewById(R.id.tvDetailAmount);
        tvDetailLiters = findViewById(R.id.tvDetailLiters);
        tvDetailRate = findViewById(R.id.tvDetailRate);
        tvDetailEmployee = findViewById(R.id.tvDetailEmployee);
        tvDetailDate = findViewById(R.id.tvDetailDate);
        tvDetailNotes = findViewById(R.id.tvDetailNotes);
        tvDetailReadOnlyNotice = findViewById(R.id.tvDetailReadOnlyNotice);
        layoutDetailActions = findViewById(R.id.layoutDetailActions);
        btnDetailEdit = findViewById(R.id.btnDetailEdit);
        btnDetailDelete = findViewById(R.id.btnDetailDelete);

        ivDetailBack.setOnClickListener(v -> finish());

        extractIntentExtras();
        populateUI();
        checkPermissions();
    }

    private void extractIntentExtras() {
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            recordId = extras.getString("recordId");
            fuelType = extras.getString("fuelType", "Petrol RON-92");
            liters = extras.getDouble("liters", 0.0);
            ratePerLiter = extras.getDouble("ratePerLiter", 301.0);
            amountPkr = extras.getLong("amountPkr", 0);
            employeeName = extras.getString("employeeName", "Employee");
            date = extras.getString("date", "");
            status = extras.getString("status", "Pending");
            notes = extras.getString("notes", "");
            createdBy = extras.getString("createdBy", "");
        }
    }

    private void populateUI() {
        tvDetailFuelType.setText(fuelType);
        if ("Petrol RON-92".equals(fuelType)) {
            tvDetailFuelType.setBackgroundResource(R.drawable.bg_pill_blue);
            tvDetailFuelType.setTextColor(Color.parseColor("#1D4ED8"));
        } else {
            tvDetailFuelType.setBackgroundResource(R.drawable.bg_pill_orange);
            tvDetailFuelType.setTextColor(Color.parseColor("#C2410C"));
        }

        tvDetailStatus.setText(status);
        if ("Approved".equals(status) || "Completed".equals(status)) {
            tvDetailStatus.setBackgroundResource(R.drawable.bg_pill_green);
            tvDetailStatus.setTextColor(Color.parseColor("#047857"));
        } else if ("Pending".equals(status) || "Late".equals(status)) {
            tvDetailStatus.setBackgroundResource(R.drawable.bg_pill_amber);
            tvDetailStatus.setTextColor(Color.parseColor("#B45309"));
        } else {
            tvDetailStatus.setBackgroundResource(R.drawable.bg_pill_red);
            tvDetailStatus.setTextColor(Color.parseColor("#DC2626"));
        }

        tvDetailAmount.setText(StationUtils.formatPkr(amountPkr));
        tvDetailLiters.setText(StationUtils.formatLiters(liters));
        tvDetailRate.setText("Rs. " + (int)ratePerLiter + " / L");
        tvDetailEmployee.setText(employeeName);
        tvDetailDate.setText(date);
        tvDetailNotes.setText(TextUtils.isEmpty(notes) ? "No notes attached." : notes);
    }

    private void checkPermissions() {
        String role = prefsManager.getRole();
        String currentUid = prefsManager.getUid();

        boolean canModify = "Owner".equals(role) || "Manager".equals(role) || (currentUid != null && currentUid.equals(createdBy));

        if (canModify) {
            layoutDetailActions.setVisibility(View.VISIBLE);
            tvDetailReadOnlyNotice.setVisibility(View.GONE);

            btnDetailEdit.setOnClickListener(v -> {
                Intent intent = new Intent(RecordDetailActivity.this, AddEditRecordActivity.class);
                intent.putExtra("recordId", recordId);
                intent.putExtra("fuelType", fuelType);
                intent.putExtra("liters", liters);
                intent.putExtra("ratePerLiter", ratePerLiter);
                intent.putExtra("amountPkr", amountPkr);
                intent.putExtra("employeeName", employeeName);
                intent.putExtra("date", date);
                intent.putExtra("status", status);
                intent.putExtra("notes", notes);
                intent.putExtra("createdBy", createdBy);
                startActivity(intent);
                finish();
            });

            btnDetailDelete.setOnClickListener(v -> showDeleteConfirmationDialog());
        } else {
            layoutDetailActions.setVisibility(View.GONE);
            tvDetailReadOnlyNotice.setVisibility(View.VISIBLE);
        }
    }

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Record?")
                .setMessage("This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> deleteRecord())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteRecord() {
        if (recordId == null) return;
        db.collection("fuel_records").document(recordId).delete()
                .addOnCompleteListener(task -> {
                    if (isFinishing() || isDestroyed()) return;
                    if (task.isSuccessful()) {
                        Toast.makeText(RecordDetailActivity.this, "Record deleted successfully", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        String err = task.getException() != null ? task.getException().getMessage() : "Unknown error";
                        Toast.makeText(RecordDetailActivity.this, "Error deleting record: " + err, Toast.LENGTH_LONG).show();
                    }
                });
    }
}
