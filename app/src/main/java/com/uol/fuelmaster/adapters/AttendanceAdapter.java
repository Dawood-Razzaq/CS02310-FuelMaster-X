package com.uol.fuelmaster.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.uol.fuelmaster.R;
import com.uol.fuelmaster.models.AttendanceRecord;
import com.uol.fuelmaster.utils.StationUtils;
import java.util.List;

// Lab 9 & 10: RecyclerView Adapter for Attendance records
public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.ViewHolder> {
    private final Context context;
    private final List<AttendanceRecord> records;
    private final boolean isAdminMode;
    private final OnMarkAbsentListener markAbsentListener;

    public interface OnMarkAbsentListener {
        void onMarkAbsent(AttendanceRecord record);
    }

    public AttendanceAdapter(Context context, List<AttendanceRecord> records, boolean isAdminMode, OnMarkAbsentListener markAbsentListener) {
        this.context = context;
        this.records = records;
        this.isAdminMode = isAdminMode;
        this.markAbsentListener = markAbsentListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_attendance, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AttendanceRecord record = records.get(position);
        try {
            holder.tvName.setText(record.getEmployeeName() + " (" + record.getRole() + ")");
            holder.tvTime.setText("Check-in: " + record.getCheckInTime());
            holder.tvDate.setText(record.getDay() + ", " + record.getDate());
            
            holder.tvStatus.setText(record.getStatus());
            String status = record.getStatus();
            if ("On Time".equals(status)) {
                holder.tvStatus.setBackgroundResource(R.drawable.bg_pill_green);
                holder.tvStatus.setTextColor(Color.parseColor("#047857"));
            } else if ("Late".equals(status)) {
                holder.tvStatus.setBackgroundResource(R.drawable.bg_pill_amber);
                holder.tvStatus.setTextColor(Color.parseColor("#B45309"));
            } else {
                holder.tvStatus.setBackgroundResource(R.drawable.bg_pill_red);
                holder.tvStatus.setTextColor(Color.parseColor("#DC2626"));
            }

            if (isAdminMode) {
                holder.btnMarkAbsent.setVisibility(View.VISIBLE);
                holder.btnMarkAbsent.setOnClickListener(v -> {
                    if (markAbsentListener != null) markAbsentListener.onMarkAbsent(record);
                });
            } else {
                holder.btnMarkAbsent.setVisibility(View.GONE);
            }
        } catch (Exception e) {}
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvStatus, tvTime, tvDate;
        MaterialButton btnMarkAbsent;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvAttName);
            tvStatus = itemView.findViewById(R.id.tvAttStatus);
            tvTime = itemView.findViewById(R.id.tvAttTime);
            tvDate = itemView.findViewById(R.id.tvAttDate);
            btnMarkAbsent = itemView.findViewById(R.id.btnMarkAbsent);
        }
    }
}
