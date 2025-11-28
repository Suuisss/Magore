package com.example.magoze_app.ui.admin.notification;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.magoze_app.R;
import com.example.magoze_app.adapter.NotificationAdapter;
import com.example.magoze_app.ui.story_detail.StoryDetail;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class NotificationActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private RecyclerView rvNotifications;
    private TextView tvEmpty;

    private FirebaseFirestore db;
    private NotificationAdapter adapter;
    private List<Map<String, Object>> notificationList;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        db = FirebaseFirestore.getInstance();

        initViews();
        setupToolbar();
        setupRecyclerView();
        loadNotifications();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar_notification);
        rvNotifications = findViewById(R.id.rv_notifications_full);
        tvEmpty = findViewById(R.id.tv_empty_notifications);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        notificationList = new ArrayList<>();
        adapter = new NotificationAdapter(this, notificationList, this::handleNotificationClick);
        rvNotifications.setLayoutManager(new LinearLayoutManager(this));
        rvNotifications.setAdapter(adapter);
    }

    private void loadNotifications() {
        db.collection("notifications")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    notificationList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Map<String, Object> data = document.getData();
                        data.put("id", document.getId());
                        notificationList.add(data);
                    }
                    adapter.notifyDataSetChanged();
                    checkEmptyState();
                })
                .addOnFailureListener(e -> {
                    checkEmptyState();
                });
    }

    private void handleNotificationClick(Map<String, Object> notification) {
        String storyId = (String) notification.get("storyId");
        if (storyId != null && !storyId.isEmpty()) {
            Intent intent = new Intent(this, StoryDetail.class);
            intent.putExtra("STORY_ID", storyId);
            startActivity(intent);
        }
    }

    private void checkEmptyState() {
        if (notificationList.isEmpty()) {
            rvNotifications.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            rvNotifications.setVisibility(View.VISIBLE);
            tvEmpty.setVisibility(View.GONE);
        }
    }
}
