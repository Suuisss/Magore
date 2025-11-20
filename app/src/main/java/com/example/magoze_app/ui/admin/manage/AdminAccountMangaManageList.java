package com.example.magoze_app.ui.admin.manage;

import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AdminAccountMangaManageList extends AppCompatActivity {

    private ListView lvMangaList;
    private ImageView ivBack;
    private FirebaseFirestore db;
    private List<Map<String, Object>> storyList;
    private AdminStoryAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.admin_account_manga_manage_list);

        db = FirebaseFirestore.getInstance();
        
        initViews();
        loadStoryList();
    }

    private void initViews() {
        lvMangaList = findViewById(R.id.lv_adminListManga);
        ivBack = findViewById(R.id.iv_back);

        ivBack.setOnClickListener(v -> finish());

        storyList = new ArrayList<>();
        adapter = new AdminStoryAdapter(this, storyList);
        lvMangaList.setAdapter(adapter);
    }

    private void loadStoryList() {
        // Sắp xếp theo ngày tạo để STT tăng dần theo thời gian thêm vào
        db.collection("stories")
                .orderBy("created_at", Query.Direction.ASCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    storyList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Map<String, Object> data = document.getData();
                        data.put("id", document.getId());
                        storyList.add(data);
                    }
                    adapter.notifyDataSetChanged();
                    
                    if (storyList.isEmpty()) {
                        Toast.makeText(this, "Chưa có truyện nào được đăng", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("AdminList", "Lỗi tải danh sách: " + e.getMessage());
                    Toast.makeText(this, "Lỗi tải danh sách truyện", Toast.LENGTH_SHORT).show();
                });
    }
}
