package com.uol.fuelmaster.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.uol.fuelmaster.R;
import com.uol.fuelmaster.models.FuelRecord;
import com.uol.fuelmaster.utils.PrefsManager;
import com.uol.fuelmaster.utils.StationUtils;
import java.util.List;

// Lab 7 & 10: RecyclerView Adapter for FuelRecords with support for compact view
public class FuelRecordAdapter extends RecyclerView.Adapter<FuelRecordAdapter.ViewHolder> {
    private final Context context;
    private final List<FuelRecord> records;
    private final OnItemClickListener listener;
    private final PrefsManager prefsManager;

    public interface OnItemClickListener {
        void onItemClick(FuelRecord record);
    }

    public FuelRecordAdapter(Context context, List<FuelRecord> records, OnItemClickListener listener) {
        this.context = context;
        this.records = records;
        this.listener = listener;
        this.prefsManager = new PrefsManager(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_fuel_record, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FuelRecord record = records.get(position);
        try {
            holder.tvFuelType.setText(record.getFuelType());
            if ("Petrol RON-92".equals(record.getFuelType())) {
                holder.tvFuelType.setBackgroundResource(R.drawable.bg_pill_blue);
                holder.tvFuelType.setTextColor(Color.parseColor("#1D4ED8"));
            } else {
                holder.tvFuelType.setBackgroundResource(R.drawable.bg_pill_orange);
                holder.tvFuelType.setTextColor(Color.parseColor("#C2410C"));
            }

            holder.tvLitersAndRate.setText(StationUtils.formatLiters(record.getLiters()) + " @ Rs. " + (int)record.getRatePerLiter() + "/L");
            holder.tvAmount.setText(StationUtils.formatPkr(record.getAmountPkr()));
            holder.tvEmployee.setText("By: " + record.getEmployeeName());
            holder.tvDate.setText(record.getDate());

            holder.tvStatus.setText(record.getStatus());
            String status = record.getStatus();
            if ("Approved".equals(status) || "Completed".equals(status)) {
                holder.tvStatus.setBackgroundResource(R.drawable.bg_pill_green);
                holder.tvStatus.setTextColor(Color.parseColor("#047857"));
            } else if ("Pending".equals(status) || "Late".equals(status)) {
                holder.tvStatus.setBackgroundResource(R.drawable.bg_pill_amber);
                holder.tvStatus.setTextColor(Color.parseColor("#B45309"));
            } else {
                holder.tvStatus.setBackgroundResource(R.drawable.bg_pill_red);
                holder.tvStatus.setTextColor(Color.parseColor("#DC2626"));
            }

            // Respect compact view setting (Lab 8)
            if (prefsManager.isCompactView()) {
                holder.layoutCompactDetails.setVisibility(View.GONE);
            } else {
                holder.layoutCompactDetails.setVisibility(View.VISIBLE);
            }

            holder.itemView.setOnClickListener(v -> {
                if (listener != null) listener.onItemClick(record);
            });
        } catch (Exception e) {
            // Guard parsing errors
        }
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvFuelType, tvStatus, tvLitersAndRate, tvAmount, tvEmployee, tvDate;
        View layoutCompactDetails;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFuelType = itemView.findViewById(R.id.tvItemFuelType);
            tvStatus = itemView.findViewById(R.id.tvItemStatus);
            tvLitersAndRate = itemView.findViewById(R.id.tvItemLitersAndRate);
            tvAmount = itemView.findViewById(R.id.tvItemAmount);
            tvEmployee = itemView.findViewById(R.id.tvItemEmployee);
            tvDate = itemView.findViewById(R.id.tvItemDate);
            layoutCompactDetails = itemView.findViewById(R.id.layoutCompactDetails);
        }
    }
}
