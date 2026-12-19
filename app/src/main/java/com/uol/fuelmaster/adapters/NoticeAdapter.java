package com.uol.fuelmaster.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.uol.fuelmaster.R;
import com.uol.fuelmaster.models.NoticeItem;
import com.uol.fuelmaster.utils.PrefsManager;
import java.util.List;

// Lab 9 & 10: RecyclerView Adapter for Notices
public class NoticeAdapter extends RecyclerView.Adapter<NoticeAdapter.ViewHolder> {
    private final Context context;
    private final List<NoticeItem> notices;
    private final PrefsManager prefsManager;
    private final OnNoticeDeleteListener deleteListener;

    public interface OnNoticeDeleteListener {
        void onDeleteNotice(NoticeItem notice);
    }

    public NoticeAdapter(Context context, List<NoticeItem> notices, OnNoticeDeleteListener deleteListener) {
        this.context = context;
        this.notices = notices;
        this.prefsManager = new PrefsManager(context);
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_notice, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NoticeItem item = notices.get(position);
        try {
            holder.tvTitle.setText(item.getTitle());
            holder.tvMessage.setText(item.getMessage());
            holder.tvAuthor.setText("By: " + item.getAuthorName() + " (" + item.getAuthorRole() + ")");
            holder.tvTime.setText(item.getTimeText());

            // Only Owner can delete notices
            if ("Owner".equals(prefsManager.getRole())) {
                holder.ivDelete.setVisibility(View.VISIBLE);
                holder.ivDelete.setOnClickListener(v -> {
                    if (deleteListener != null) deleteListener.onDeleteNotice(item);
                });
            } else {
                holder.ivDelete.setVisibility(View.GONE);
            }
        } catch (Exception e) {}
    }

    @Override
    public int getItemCount() {
        return notices.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvMessage, tvAuthor, tvTime;
        ImageView ivDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvNoticeTitle);
            tvMessage = itemView.findViewById(R.id.tvNoticeMessage);
            tvAuthor = itemView.findViewById(R.id.tvNoticeAuthor);
            tvTime = itemView.findViewById(R.id.tvNoticeTime);
            ivDelete = itemView.findViewById(R.id.ivDeleteNotice);
        }
    }
}
