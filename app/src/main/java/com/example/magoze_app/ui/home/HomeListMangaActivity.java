package com.example.magoze_app.ui.home;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;
import com.example.magoze_app.ui.story_detail.StoryDetail;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class HomeListMangaActivity extends AppCompatActivity {

    public static final String EXTRA_TITLE = "EXTRA_TITLE";
    public static final String EXTRA_TYPE = "EXTRA_TYPE";
    public static final String TYPE_NEW = "TYPE_NEW";
    public static final String TYPE_RECOMMENDED = "TYPE_RECOMMENDED";

    private TextView tvTitlePersonalLibrary;
    private ImageView ivBack;
    private RecyclerView rvMangaList;
    
    private FirebaseFirestore db;
    private InternalMangaAdapter adapter;
    private List<Map<String, Object>> mangaList;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home_list_manga);
        
        db = FirebaseFirestore.getInstance();
        
        initViews();
        setupData();
    }

    private void initViews() {
        tvTitlePersonalLibrary = findViewById(R.id.tv_title_personal_library);
        ivBack = findViewById(R.id.iv_back);
        rvMangaList = findViewById(R.id.rv_manga_list);
        
        if (rvMangaList == null) {
             Toast.makeText(this, "Lỗi: Không tìm thấy RecyclerView", Toast.LENGTH_LONG).show();
             return;
        }

        ivBack.setOnClickListener(v -> finish());
        
        rvMangaList.setLayoutManager(new LinearLayoutManager(this));
        mangaList = new ArrayList<>();
        
        // Khởi tạo Adapter nội bộ
        adapter = new InternalMangaAdapter(this, mangaList);
        rvMangaList.setAdapter(adapter);
    }

    private void setupData() {
        String title = getIntent().getStringExtra(EXTRA_TITLE);
        String type = getIntent().getStringExtra(EXTRA_TYPE);
        
        if (title != null && tvTitlePersonalLibrary != null) {
            tvTitlePersonalLibrary.setText(title);
        }
        
        if (type != null) {
            loadMangaList(type);
        }
    }
    
    private void loadMangaList(String type) {
        // SỬA: Đổi tên collection thành "story"
        Query query = db.collection("story");
        
        if (TYPE_NEW.equals(type)) {
            // Sắp xếp theo ngày tạo (nếu có) hoặc tên
            // query.orderBy("createdAt", Query.Direction.DESCENDING); 
            query = query.limit(20);
        } else if (TYPE_RECOMMENDED.equals(type)) {
            // query.whereEqualTo("isRecommended", true);
             query = query.limit(20);
        }
        
        query.get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    mangaList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Map<String, Object> data = document.getData();
                        data.put("id", document.getId());
                        mangaList.add(data);
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Log.e("HomeListManga", "Error loading manga list: " + e.getMessage());
                    Toast.makeText(this, "Lỗi tải danh sách truyện", Toast.LENGTH_SHORT).show();
                });
    }

    // --- INNER CLASS ADAPTER ---
    public class InternalMangaAdapter extends RecyclerView.Adapter<InternalMangaAdapter.MangaViewHolder> {

        private Context context;
        private List<Map<String, Object>> list;

        public InternalMangaAdapter(Context context, List<Map<String, Object>> list) {
            this.context = context;
            this.list = list;
        }

        @NonNull
        @Override
        public MangaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_manga_list, parent, false);
            return new MangaViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull MangaViewHolder holder, int position) {
            Map<String, Object> manga = list.get(position);

            // SỬA: Lấy đúng tên trường dữ liệu từ Firestore
            String title = (String) manga.get("name"); // title -> name
            String author = (String) manga.get("author");
            String coverUrl = (String) manga.get("coverUrl"); // cover_image -> coverUrl
            
            // Xử lý thể loại (Array -> String)
            String genresText = "Đang cập nhật";
            Object genresObj = manga.get("genres");
            if (genresObj instanceof List) {
                List<String> genresList = (List<String>) genresObj;
                if (!genresList.isEmpty()) {
                    genresText = String.join(", ", genresList);
                }
            }
            
            long views = 0;
            if (manga.get("views") instanceof Number) {
                views = ((Number) manga.get("views")).longValue();
            }

            holder.tvTitle.setText(title != null ? title : "Chưa có tên");
            holder.tvAuthor.setText(author != null ? "Tác giả: " + author : "Tác giả: Đang cập nhật");
            holder.tvGenre.setText("Thể loại: " + genresText);
            holder.tvViews.setText("Lượt xem: " + views);

            if (coverUrl != null && !coverUrl.isEmpty()) {
                Glide.with(context)
                        .load(coverUrl)
                        .placeholder(R.drawable.mangore)
                        .error(R.drawable.ic_profile)
                        .into(holder.ivCover);
            } else {
                holder.ivCover.setImageResource(R.drawable.mangore);
            }

            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(HomeListMangaActivity.this, StoryDetail.class);
                if (manga.get("id") != null) {
                    intent.putExtra("STORY_ID", (String) manga.get("id"));
                }
                startActivity(intent);
            });
        }

        @Override
        public int getItemCount() {
            return list != null ? list.size() : 0;
        }

        public class MangaViewHolder extends RecyclerView.ViewHolder {
            ImageView ivCover;
            TextView tvTitle, tvAuthor, tvGenre, tvViews;

            public MangaViewHolder(@NonNull View itemView) {
                super(itemView);
                ivCover = itemView.findViewById(R.id.iv_manga_cover);
                tvTitle = itemView.findViewById(R.id.tv_manga_title);
                tvAuthor = itemView.findViewById(R.id.tv_manga_author);
                tvGenre = itemView.findViewById(R.id.tv_manga_genre);
                tvViews = itemView.findViewById(R.id.tv_manga_views);
            }
        }
    }
}
