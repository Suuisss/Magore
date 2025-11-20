package com.example.magoze_app.ui.admin.report;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AnaReportSell extends AppCompatActivity {

    private ImageView ivBack;
    private RecyclerView rvTopSellList;
    private FirebaseFirestore db;
    
    // Top 3 Views
    private ImageView ivTop1, ivTop2, ivTop3;
    private TextView tvNameTop1, tvNameTop2, tvNameTop3;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.ana_report_sell);

        db = FirebaseFirestore.getInstance();
        initViews();
        
        ivBack.setOnClickListener(v -> finish());
        loadData();
    }

    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        rvTopSellList = findViewById(R.id.rv_top_sell_list);
        
        ivTop1 = findViewById(R.id.iv_top1);
        ivTop2 = findViewById(R.id.iv_top2);
        ivTop3 = findViewById(R.id.iv_top3);
        
        tvNameTop1 = findViewById(R.id.tv_name_top1);
        tvNameTop2 = findViewById(R.id.tv_name_top2);
        tvNameTop3 = findViewById(R.id.tv_name_top3);
    }

    private void loadData() {
        // Load danh sách truyện sắp xếp theo lượt xem (view_count) giảm dần
        db.collection("stories")
                .orderBy("view_count", Query.Direction.DESCENDING)
                .limit(20) // Lấy top 20
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Map<String, Object>> allStories = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        allStories.add(doc.getData());
                    }
                    
                    updateUI(allStories);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi tải dữ liệu: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
    
    private void updateUI(List<Map<String, Object>> stories) {
        if (stories.isEmpty()) return;
        
        // Xử lý Top 1
        if (stories.size() > 0) {
            loadTopStory(stories.get(0), ivTop1, tvNameTop1);
        }
        
        // Xử lý Top 2
        if (stories.size() > 1) {
            loadTopStory(stories.get(1), ivTop2, tvNameTop2);
        }
        
        // Xử lý Top 3
        if (stories.size() > 2) {
            loadTopStory(stories.get(2), ivTop3, tvNameTop3);
        }
        
        // Xử lý danh sách còn lại (từ vị trí 3 trở đi, tức Rank 4)
        if (stories.size() > 3) {
            List<Map<String, Object>> remainingStories = stories.subList(3, stories.size());
            
            ReportSellAdapter adapter = new ReportSellAdapter(this, remainingStories);
            rvTopSellList.setLayoutManager(new LinearLayoutManager(this));
            rvTopSellList.setAdapter(adapter);
        }
    }
    
    private void loadTopStory(Map<String, Object> story, ImageView imageView, TextView textView) {
        String name = (String) story.get("name");
        String imageUrl = (String) story.get("image_url");
        
        textView.setText(name != null ? name : "No Name");
        
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(this).load(imageUrl).placeholder(R.drawable.mangore).into(imageView);
        } else {
            imageView.setImageResource(R.drawable.mangore);
        }
    }
}
