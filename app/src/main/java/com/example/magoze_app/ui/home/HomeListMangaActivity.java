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

/**
 * Màn hình Danh sách Truyện mở rộng (Xem thêm)
 * CHỨC NĂNG: Hiển thị danh sách đầy đủ cho mục "Truyện mới" hoặc "Truyện đề cử" khi người dùng bấm "Xem thêm" ở trang chủ.
 * CÁCH HOẠT ĐỘNG: Nhận loại danh sách cần hiển thị (TYPE_NEW hoặc TYPE_RECOMMENDED) từ Intent, sau đó tải dữ liệu tương ứng từ Firebase.
 */
public class HomeListMangaActivity extends AppCompatActivity {

    // Các hằng số định danh loại danh sách (Khớp với Home.java)
    public static final String EXTRA_TITLE = "EXTRA_TITLE"; // Tiêu đề hiển thị trên Toolbar
    public static final String EXTRA_TYPE = "EXTRA_TYPE";   // Loại dữ liệu cần tải
    public static final String TYPE_NEW = "TYPE_NEW";
    public static final String TYPE_RECOMMENDED = "TYPE_RECOMMENDED";

    // Thành phần giao diện
    private TextView tvTitlePersonalLibrary; // Tiêu đề trang (dùng chung layout personal_library cho tiết kiệm hoặc id đặt tên vậy)
    private ImageView ivBack; // Nút quay lại
    private RecyclerView rvMangaList; // Danh sách hiển thị truyện
    
    // Firebase & Data
    private FirebaseFirestore db;
    private InternalMangaAdapter adapter; // Adapter để hiển thị dữ liệu lên RecyclerView
    private List<Map<String, Object>> mangaList; // Danh sách chứa dữ liệu truyện

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home_list_manga);
        
        db = FirebaseFirestore.getInstance();
        
        initViews();
        setupData();
    }

    // ==================== 1. KHỞI TẠO GIAO DIỆN ====================

    private void initViews() {
        // Ánh xạ View từ layout XML
        tvTitlePersonalLibrary = findViewById(R.id.tv_title_personal_library);
        ivBack = findViewById(R.id.iv_back);
        rvMangaList = findViewById(R.id.rv_manga_list);
        
        // Kiểm tra null để tránh crash nếu sửa layout
        if (rvMangaList == null) {
             Toast.makeText(this, "Lỗi: Không tìm thấy RecyclerView", Toast.LENGTH_LONG).show();
             return;
        }

        // Bấm nút Back -> Đóng màn hình
        ivBack.setOnClickListener(v -> finish());
        
        // Cài đặt RecyclerView
        rvMangaList.setLayoutManager(new LinearLayoutManager(this));
        mangaList = new ArrayList<>();
        
        // Khởi tạo Adapter (dùng Class nội bộ bên dưới)
        adapter = new InternalMangaAdapter(this, mangaList);
        rvMangaList.setAdapter(adapter);
    }

    // ==================== 2. XỬ LÝ DỮ LIỆU ĐẦU VÀO ====================

    /**
     * Lấy thông tin được gửi từ trang Home (Tiêu đề trang và Loại danh sách)
     */
    private void setupData() {
        String title = getIntent().getStringExtra(EXTRA_TITLE);
        String type = getIntent().getStringExtra(EXTRA_TYPE);
        
        // Hiển thị tiêu đề (Ví dụ: "Tác phẩm mới" hoặc "Tác phẩm đề cử")
        if (title != null && tvTitlePersonalLibrary != null) {
            tvTitlePersonalLibrary.setText(title);
        }
        
        // Gọi hàm tải dữ liệu tương ứng
        if (type != null) {
            loadMangaList(type);
        }
    }
    
    // ==================== 3. TẢI DỮ LIỆU TỪ FIREBASE ====================

    /**
     * Truy vấn Firebase để lấy danh sách truyện
     * @param type Loại danh sách (Mới hoặc Đề cử)
     */
    private void loadMangaList(String type) {
        Query query = db.collection("story");
        
        if (TYPE_NEW.equals(type)) {
            // Nếu là "Truyện mới" -> Sắp xếp theo ngày tạo (createdAt) giảm dần (Mới nhất lên đầu)
            query = query.orderBy("createdAt", Query.Direction.DESCENDING); 
        } else if (TYPE_RECOMMENDED.equals(type)) {
            // Nếu là "Truyện đề cử" -> Sắp xếp theo lượt xem (views) giảm dần (Xem nhiều nhất lên đầu)
            query = query.orderBy("views", Query.Direction.DESCENDING);
        }
        
        // Giới hạn lấy 20 truyện để hiển thị (Load more nếu cần có thể làm sau)
        query.limit(20)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    mangaList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Map<String, Object> data = document.getData();
                        data.put("id", document.getId()); // Lưu ID để dùng khi click vào chi tiết
                        mangaList.add(data);
                    }
                    // Cập nhật giao diện
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Log.e("HomeListManga", "Error loading manga list: " + e.getMessage());
                    Toast.makeText(this, "Lỗi tải danh sách truyện", Toast.LENGTH_SHORT).show();
                });
    }

    // ==================== 4. ADAPTER (INNER CLASS) ====================

    /**
     * Adapter nội bộ dùng để hiển thị từng dòng truyện trong danh sách
     */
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

            // Lấy dữ liệu từ Map
            String title = (String) manga.get("name"); 
            String author = (String) manga.get("author");
            String coverUrl = (String) manga.get("coverUrl"); 
            
            // Xử lý hiển thị thể loại (mảng -> chuỗi)
            String genresText = "Đang cập nhật";
            Object genresObj = manga.get("genres");
            if (genresObj instanceof List) {
                List<String> genresList = (List<String>) genresObj;
                if (!genresList.isEmpty()) {
                    genresText = String.join(", ", genresList);
                }
            }
            
            // Lấy lượt xem (ép kiểu an toàn từ Number)
            long views = 0;
            if (manga.get("views") instanceof Number) {
                views = ((Number) manga.get("views")).longValue();
            }

            // Gán text vào View
            holder.tvTitle.setText(title != null ? title : "Chưa có tên");
            holder.tvAuthor.setText(author != null ? "Tác giả: " + author : "Tác giả: Đang cập nhật");
            holder.tvGenre.setText("Thể loại: " + genresText);
            holder.tvViews.setText("Lượt xem: " + views);

            // Load ảnh bìa dùng Glide
            if (coverUrl != null && !coverUrl.isEmpty()) {
                Glide.with(context)
                        .load(coverUrl)
                        .placeholder(R.drawable.mangore)
                        .error(R.drawable.ic_profile)
                        .into(holder.ivCover);
            } else {
                holder.ivCover.setImageResource(R.drawable.mangore);
            }

            // Sự kiện Click -> Mở chi tiết truyện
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

        // ViewHolder: Giữ các thành phần giao diện của 1 item để tái sử dụng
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
