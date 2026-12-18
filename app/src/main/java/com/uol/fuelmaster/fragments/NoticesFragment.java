package com.uol.fuelmaster.fragments;

import android.os.Bundle;
import android.text.TextUtils;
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
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.uol.fuelmaster.R;
import com.uol.fuelmaster.adapters.NoticeAdapter;
import com.uol.fuelmaster.models.NoticeItem;
import com.uol.fuelmaster.utils.PrefsManager;
import com.uol.fuelmaster.utils.StationUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

// Lab 9 & 10: Notices Fragment handling station announcements, posting for Owner/Manager, and viewing/deleting
public class NoticesFragment extends Fragment {
    private View cardNoticeComposer;
    private TextInputEditText etNoticeTitle, etNoticeMessage;
    private MaterialButton btnPostNotice;
    private RecyclerView recyclerNotices;
    private TextView tvEmptyNotices;

    private FirebaseDatabase rtdb;
    private PrefsManager prefsManager;
    private NoticeAdapter adapter;
    private final List<NoticeItem> noticeList = new ArrayList<>();
    private ValueEventListener noticesListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_notices, container, false);

        rtdb = FirebaseDatabase.getInstance(StationUtils.RTDB_URL);
        prefsManager = new PrefsManager(requireContext());

        cardNoticeComposer = view.findViewById(R.id.cardNoticeComposer);
        etNoticeTitle = view.findViewById(R.id.etNoticeTitle);
        etNoticeMessage = view.findViewById(R.id.etNoticeMessage);
        btnPostNotice = view.findViewById(R.id.btnPostNotice);
        recyclerNotices = view.findViewById(R.id.recyclerNotices);
        tvEmptyNotices = view.findViewById(R.id.tvEmptyNotices);

        recyclerNotices.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new NoticeAdapter(requireContext(), noticeList, notice -> showDeleteNoticeDialog(notice));
        recyclerNotices.setAdapter(adapter);

        String role = prefsManager.getRole();
        if ("Owner".equals(role) || "Manager".equals(role)) {
            cardNoticeComposer.setVisibility(View.VISIBLE);
        } else {
            cardNoticeComposer.setVisibility(View.GONE);
        }

        btnPostNotice.setOnClickListener(v -> postNotice());

        listenToNotices();

        return view;
    }

    private void postNotice() {
        String title = etNoticeTitle.getText() != null ? etNoticeTitle.getText().toString().trim() : "";
        String message = etNoticeMessage.getText() != null ? etNoticeMessage.getText().toString().trim() : "";

        if (TextUtils.isEmpty(title)) {
            etNoticeTitle.setError("Title required");
            etNoticeTitle.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(message)) {
            etNoticeMessage.setError("Message required");
            etNoticeMessage.requestFocus();
            return;
        }

        btnPostNotice.setEnabled(false);
        String noticeId = UUID.randomUUID().toString();
        String authorName = prefsManager.getName();
        String authorRole = prefsManager.getRole();
        String timeText = StationUtils.todayDisplayDate() + " • " + StationUtils.currentTimeText();
        long timestamp = System.currentTimeMillis();

        NoticeItem item = new NoticeItem(noticeId, title, message, authorName, authorRole, timeText, timestamp);

        rtdb.getReference("station_notices").child(noticeId).setValue(item)
                .addOnSuccessListener(aVoid -> {
                    if (!isAdded() || getContext() == null) return;
                    btnPostNotice.setEnabled(true);
                    etNoticeTitle.setText("");
                    etNoticeMessage.setText("");
                    Toast.makeText(getContext(), "Notice posted successfully", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    if (!isAdded() || getContext() == null) return;
                    btnPostNotice.setEnabled(true);
                    Toast.makeText(getContext(), "Error posting notice: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void listenToNotices() {
        noticesListener = rtdb.getReference("station_notices")
                .orderByChild("timestamp")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (!isAdded() || getContext() == null) return;
                        noticeList.clear();
                        for (DataSnapshot ds : snapshot.getChildren()) {
                            NoticeItem item = ds.getValue(NoticeItem.class);
                            if (item != null) noticeList.add(item);
                        }

                        Collections.reverse(noticeList);
                        if (adapter != null) adapter.notifyDataSetChanged();

                        if (noticeList.isEmpty()) {
                            tvEmptyNotices.setVisibility(View.VISIBLE);
                        } else {
                            tvEmptyNotices.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void showDeleteNoticeDialog(NoticeItem notice) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Notice?")
                .setMessage("This announcement will be removed permanently.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    rtdb.getReference("station_notices").child(notice.getNoticeId()).removeValue()
                            .addOnSuccessListener(aVoid -> Toast.makeText(getContext(), "Notice deleted", Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (noticesListener != null) {
            rtdb.getReference("station_notices").removeEventListener(noticesListener);
        }
    }
}
