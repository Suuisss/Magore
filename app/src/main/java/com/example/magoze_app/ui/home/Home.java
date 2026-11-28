package com.example.magoze_app.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;
import com.example.magoze_app.adapter.NotificationAdapter;
import com.example.magoze_app.adapter.StoryAdapter;
import com.example.magoze_app.ui.account.AccountUser;
import com.example.magoze_app.ui.cart.Cart;
import com.example.magoze_app.ui.library.PersonalLibrary;
import com.example.magoze_app.ui.admin.notification.NotificationActivity;
import com.example.magoze_app.ui.story_detail.StoryDetail;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.ismaeldivita.chipnavigation.ChipNavigationBar;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Màn hình Trang Chủ (Home)
 * CHỨC NĂNG: Hiển thị tổng quan các nội dung nổi bật: Banner, Top truyện bán chạy, Truyện mới, Truyện đề cử, Thông báo.
 * CÁCH HOẠT ĐỘNG: Tải dữ liệu từ nhiều collection Firebase khác nhau (banners, story, notifications) và hiển thị lên các RecyclerView.
 */
public class Home extends AppCompatActivity {

    // Thành phần giao diện chính
    private RecyclerView topCarouselRecyclerView; // Danh sách Banner trượt ngang
    private RecyclerView rvNewWorks; // Danh sách Truyện mới
    private RecyclerView rvRecommendedWorks; // Danh sách Truyện đề cử
    private RecyclerView rvNotifications; // Danh sách Thông báo
    
    // Các nút "Xem thêm"
    private TextView tvMoreNewWorks, tvMoreRecommendedWorks, tvMoreNotifications;
    
    // Thanh điều hướng dưới đáy (Bottom Navigation)
    private ChipNavigationBar bottomNavigationView;
    
    // Nút chuông thông báo góc trên
    private ImageView ivNotificationBell;

    // Views riêng lẻ cho phần Top 3 Bán Chạy (Không dùng RecyclerView vì layout đặc biệt)
    private CardView cvTop1, cvTop2, cvTop3; // Khung thẻ
    private ImageView ivTop1, ivTop2, ivTop3; // Ảnh bìa
    private TextView tvNameTop1, tvNameTop2, tvNameTop3; // Tên truyện

    // Firebase & Data
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    
    // Helper class để xử lý việc tự động trượt Banner
    private BannerHelper bannerHelper;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        initViews();
        setupNavigation();

        // 1. Khởi tạo và tải Banner (Slide ảnh đầu trang)
        // Sử dụng class BannerHelper để tách biệt logic xử lý auto-scroll
        bannerHelper = new BannerHelper(this, topCarouselRecyclerView, db);
        bannerHelper.loadBanners();

        // 2. Tải các danh sách nội dung chính
        loadTopStories(); // Top 3 truyện bán chạy
        loadNewWorks(); // Truyện mới nhất
        loadRecommendedWorks(); // Truyện đề cử (nhiều lượt xem)
        loadNotifications(); // Thông báo mới
    }

    // ==================== 1. KHỞI TẠO GIAO DIỆN ====================

    private void initViews() {
        topCarouselRecyclerView = findViewById(R.id.top_carousel_recycler_view);
        rvNewWorks = findViewById(R.id.rv_new_works);
        rvRecommendedWorks = findViewById(R.id.rv_recommended_works);
        rvNotifications = findViewById(R.id.rv_notifications);
        
        tvMoreNewWorks = findViewById(R.id.tv_more_new_works);
        tvMoreRecommendedWorks = findViewById(R.id.tv_more_recommended_works);
        tvMoreNotifications = findViewById(R.id.tv_more_notifications);
        
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        ivNotificationBell = findViewById(R.id.iv_notification_bell);

        // Ánh xạ các view cho Top 1, 2, 3 Bán Chạy
        cvTop1 = findViewById(R.id.cv_top1_home);
        ivTop1 = findViewById(R.id.iv_top1_home);
        tvNameTop1 = findViewById(R.id.tv_name_top1_home);

        cvTop2 = findViewById(R.id.cv_top2_home);
        ivTop2 = findViewById(R.id.iv_top2_home);
        tvNameTop2 = findViewById(R.id.tv_name_top2_home);

        cvTop3 = findViewById(R.id.cv_top3_home);
        ivTop3 = findViewById(R.id.iv_top3_home);
        tvNameTop3 = findViewById(R.id.tv_name_top3_home);
    }

    // ==================== 2. XỬ LÝ ĐIỀU HƯỚNG ====================

    private void setupNavigation() {
        if (bottomNavigationView == null) return;

        // Đặt trạng thái đang chọn là Home
        bottomNavigationView.setItemSelected(R.id.nav_home, true);

        // Xử lý sự kiện bấm vào các mục menu dưới đáy
        bottomNavigationView.setOnItemSelectedListener(itemId -> {
            if (itemId == R.id.nav_home) {
                // Đã ở trang Home
            } else if (itemId == R.id.nav_search) {
                navigateToActivity(HomeSearch.class);
            } else if (itemId == R.id.nav_store) {
                navigateToActivity(Cart.class);
            } else if (itemId == R.id.nav_favorite) {
                navigateToActivity(PersonalLibrary.class);
            } else if (itemId == R.id.nav_profile) {
                navigateToActivity(AccountUser.class);
            }
        });

        // Sự kiện bấm vào chuông thông báo
        View.OnClickListener notificationClickListener = v -> navigateToActivity(NotificationActivity.class);
        ivNotificationBell.setOnClickListener(notificationClickListener);
        tvMoreNotifications.setOnClickListener(notificationClickListener);

        // Sự kiện bấm "Xem thêm" ở các mục
        tvMoreNewWorks.setOnClickListener(v -> {
            Intent intent = new Intent(Home.this, HomeListMangaActivity.class);
            intent.putExtra(HomeListMangaActivity.EXTRA_TITLE, "Tác phẩm mới");
            intent.putExtra(HomeListMangaActivity.EXTRA_TYPE, HomeListMangaActivity.TYPE_NEW);
            startActivity(intent);
        });

        tvMoreRecommendedWorks.setOnClickListener(v -> {
            Intent intent = new Intent(Home.this, HomeListMangaActivity.class);
            intent.putExtra(HomeListMangaActivity.EXTRA_TITLE, "Tác phẩm đề cử");
            intent.putExtra(HomeListMangaActivity.EXTRA_TYPE, HomeListMangaActivity.TYPE_RECOMMENDED);
            startActivity(intent);
        });
    }

    // ==================== 3. TẢI DỮ LIỆU TỪ FIREBASE ====================

    /**
     * Tải Top 3 truyện bán chạy nhất (dựa trên trường 'purchases')
     */
    private void loadTopStories() {
        db.collection("story")
                .orderBy("purchases", Query.Direction.DESCENDING)
                .limit(3)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Map<String, Object>> topStories = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Map<String, Object> data = document.getData();
                        data.put("id", document.getId());
                        topStories.add(data);
                    }
                    // Hiển thị dữ liệu lên 3 CardView tĩnh
                    bindTopStories(topStories);
                });

    }


    /**
     * Gán dữ liệu vào 3 vị trí cố định (Top 1, 2, 3)
     */
    private void bindTopStories(List<Map<String, Object>> list) {
        // Ẩn trước để tránh lỗi hiển thị nếu thiếu dữ liệu
        cvTop1.setVisibility(View.INVISIBLE);
        cvTop2.setVisibility(View.INVISIBLE);
        cvTop3.setVisibility(View.INVISIBLE);

        if (list.size() >= 1) {
            cvTop1.setVisibility(View.VISIBLE);
            setupTopItem(cvTop1, ivTop1, tvNameTop1, list.get(0));
        }
        if (list.size() >= 2) {
            cvTop2.setVisibility(View.VISIBLE);
            setupTopItem(cvTop2, ivTop2, tvNameTop2, list.get(1));
        }
        if (list.size() >= 3) {
            cvTop3.setVisibility(View.VISIBLE);
            setupTopItem(cvTop3, ivTop3, tvNameTop3, list.get(2));
        }
    }

    /**
     * Helper function: Cài đặt tên, ảnh và sự kiện click cho 1 item Top
     */
    private void setupTopItem(View card, ImageView img, TextView tv, Map<String, Object> story) {
        // Lấy tên truyện (xử lý nhiều trường hợp tên trường khác nhau)
        String title = null;
        if (story.containsKey("name")) title = (String) story.get("name");
        else if (story.containsKey("title")) title = (String) story.get("title");

        // Lấy ảnh bìa
        String coverUrl = null;
        if (story.containsKey("coverUrl")) coverUrl = (String) story.get("coverUrl");
        else if (story.containsKey("cover_image")) coverUrl = (String) story.get("cover_image");
        else if (story.containsKey("image_url")) coverUrl = (String) story.get("image_url");

        tv.setText(title != null ? title : "Chưa cập nhật");

        // Load ảnh bằng thư viện Glide
        if (coverUrl != null && !coverUrl.isEmpty()) {
            Glide.with(this).load(coverUrl).placeholder(R.drawable.mangore).into(img);
        } else {
            img.setImageResource(R.drawable.mangore);
        }

        // Bấm vào thì chuyển sang chi tiết truyện
        card.setOnClickListener(v -> {
            Intent intent = new Intent(Home.this, StoryDetail.class);
            intent.putExtra("STORY_ID", (String) story.get("id"));
            startActivity(intent);
        });
    }

    /**
     * Tải danh sách Truyện Mới (dựa trên ngày tạo 'createdAt')
     */
    private void loadNewWorks() {
        db.collection("story")
                .orderBy("createdAt", Query.Direction.DESCENDING) // Mới nhất lên đầu
                .limit(5)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Map<String, Object>> newWorks = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Map<String, Object> data = document.getData();
                        data.put("id", document.getId());
                        newWorks.add(data);
                    }
                    setupStoryRecyclerView(rvNewWorks, newWorks);
                });
    }

    /**
     * Tải danh sách Truyện Đề cử (dựa trên lượt xem 'views')
     */
    private void loadRecommendedWorks() {
        db.collection("story")
                .orderBy("views", Query.Direction.DESCENDING) // Xem nhiều nhất lên đầu
                .limit(5)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Map<String, Object>> recommendedWorks = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Map<String, Object> data = document.getData();
                        data.put("id", document.getId());
                        recommendedWorks.add(data);
                    }
                    setupStoryRecyclerView(rvRecommendedWorks, recommendedWorks);
                })
                .addOnFailureListener(e -> {
                    Log.w("Home", "Không tải được truyện đề cử: " + e.getMessage());
                });
    }

    /**
     * Helper function: Cài đặt RecyclerView cho danh sách truyện ngang
     */
    private void setupStoryRecyclerView(RecyclerView recyclerView, List<Map<String, Object>> stories) {
        StoryAdapter adapter = new StoryAdapter(this, stories, storyData -> {
            Intent intent = new Intent(Home.this, StoryDetail.class);
            intent.putExtra("STORY_ID", (String) storyData.get("id"));
            startActivity(intent);
        });
        // LayoutManager nằm ngang (HORIZONTAL)
        recyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerView.setAdapter(adapter);
    }

    /**
     * Tải danh sách Thông báo mới nhất
     */
    private void loadNotifications() {
        db.collection("notifications")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(3)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Map<String, Object>> notifications = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Map<String, Object> data = document.getData();
                        data.put("id", document.getId());
                        notifications.add(data);
                    }
                    setupNotificationRecyclerView(notifications);
                });
    }

    private void setupNotificationRecyclerView(List<Map<String, Object>> notifications) {
        NotificationAdapter adapter = new NotificationAdapter(this, notifications, notification -> {
            String storyId = (String) notification.get("storyId");
            if (storyId != null && !storyId.isEmpty()) {
                Intent intent = new Intent(Home.this, StoryDetail.class);
                intent.putExtra("STORY_ID", storyId);
                startActivity(intent);
            }
        });
        rvNotifications.setLayoutManager(new LinearLayoutManager(this));
        rvNotifications.setAdapter(adapter);
    }

    /**
     * Hàm chuyển màn hình chung, giữ trạng thái (Reorder to Front)
     */
    private void navigateToActivity(Class<?> activityClass) {
        Intent intent = new Intent(this, activityClass);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(intent);
        overridePendingTransition(0, 0);
    }

    // ==================== 4. LIFECYCLE METHODS (Xử lý Auto-scroll Banner) ====================

    @Override
    protected void onPause() {
        super.onPause();
        // Tạm dừng chạy banner khi thoát ra màn hình khác
        if (bannerHelper != null) {
            bannerHelper.stopAutoScroll();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Tiếp tục chạy banner khi quay lại
        if (bannerHelper != null) {
            bannerHelper.startAutoScroll();
        }
        if (bottomNavigationView != null) {
            bottomNavigationView.setItemSelected(R.id.nav_home, true);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (bannerHelper != null) {
            bannerHelper.stopAutoScroll();
        }
    }
}
