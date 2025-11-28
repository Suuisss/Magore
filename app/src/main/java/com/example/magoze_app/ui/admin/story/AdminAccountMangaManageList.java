package com.example.magoze_app.ui.admin.story;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.magoze_app.R;
import com.example.magoze_app.adapter.MangaListAdapter;
import com.example.magoze_app.ui.story_detail.StoryDetail;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AdminAccountMangaManageList extends AppCompatActivity {

    private RecyclerView rvMangaList;
    private ImageView ivBack;
    private FirebaseFirestore db;
    private List<Map<String, Object>> storyList;
    private MangaListAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.admin_account_manga_manage_list);

        db = FirebaseFirestore.getInstance();

        initViews();
        loadStoryList();
    }

    private void initViews() {
        rvMangaList = findViewById(R.id.rv_admin_list_manga);
        ivBack = findViewById(R.id.iv_back);

        ivBack.setOnClickListener(v -> finish());

        storyList = new ArrayList<>();
        rvMangaList.setLayoutManager(new LinearLayoutManager(this));

        adapter = new MangaListAdapter(this, storyList, mangaData -> {
            // Khi click vào truyện, mở trang chi tiết
            Intent intent = new Intent(AdminAccountMangaManageList.this, EditStory.class);
            intent.putExtra("STORY_ID", (String) mangaData.get("id"));
            startActivity(intent);
        });
        
        rvMangaList.setAdapter(adapter);
    }

    private void loadStoryList() {
        // SỬA LỖI: Đổi "stories" thành "story" và orderBy("title") thành orderBy("name")
        db.collection("story")
                .orderBy("name", Query.Direction.ASCENDING) // Sắp xếp theo tên truyện
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    storyList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Map<String, Object> data = document.getData();
                        data.put("id", document.getId()); // lưu document ID
                        storyList.add(data);
                    }
                    adapter.notifyDataSetChanged();

                    if (storyList.isEmpty()) {
                        Toast.makeText(this, "Chưa có truyện nào", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("AdminList", "Lỗi tải danh sách: " + e.getMessage());
                    Toast.makeText(this, "Lỗi tải danh sách truyện", Toast.LENGTH_SHORT).show();
                });
    }
}
