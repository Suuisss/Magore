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

public class Home extends AppCompatActivity {

    private RecyclerView topCarouselRecyclerView, rvNewWorks, rvRecommendedWorks, rvNotifications;
    private TextView tvMoreNewWorks, tvMoreRecommendedWorks, tvMoreNotifications;
    // Đã đổi sang ChipNavigationBar
    private ChipNavigationBar bottomNavigationView;
    private ImageView ivNotificationBell;

    // Views cho phần Top Bán Chạy
    private CardView cvTop1, cvTop2, cvTop3;
    private ImageView ivTop1, ivTop2, ivTop3;
    private TextView tvNameTop1, tvNameTop2, tvNameTop3;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private BannerHelper bannerHelper;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        initViews();
        setupNavigation();

        // Khởi tạo và tải Banner thông qua Helper
        bannerHelper = new BannerHelper(this, topCarouselRecyclerView, db);
        bannerHelper.loadBanners();

        loadTopStories(); // Tải Top truyện bán chạy
        loadNewWorks();
        loadRecommendedWorks(); // Tải truyện đề cử (nhiều views)
        loadNotifications();
    }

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

        // Init views Top Bán Chạy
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

    private void setupNavigation() {
        if (bottomNavigationView == null) return;

        // Set item Home là đang chọn
        bottomNavigationView.setItemSelected(R.id.nav_home, true);

        bottomNavigationView.setOnItemSelectedListener(itemId -> {
            if (itemId == R.id.nav_home) {
                // Đang ở trang Home rồi, không cần làm gì hoặc có thể scroll lên đầu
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

        View.OnClickListener notificationClickListener = v -> navigateToActivity(NotificationActivity.class);
        ivNotificationBell.setOnClickListener(notificationClickListener);
        tvMoreNotifications.setOnClickListener(notificationClickListener);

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

    private void loadTopStories() {
        // Lấy 3 truyện có lượt mua (purchases) cao nhất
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
                    bindTopStories(topStories);
                })
                .addOnFailureListener(e -> {
                    // Fallback: Nếu chưa có trường 'purchases', tải theo 'views'
                    loadTopStoriesByViews();
                });
    }

    private void loadTopStoriesByViews() {
        db.collection("story")
                .orderBy("views", Query.Direction.DESCENDING)
                .limit(3)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Map<String, Object>> topStories = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Map<String, Object> data = document.getData();
                        data.put("id", document.getId());
                        topStories.add(data);
                    }
                    bindTopStories(topStories);
                });
    }

    private void bindTopStories(List<Map<String, Object>> list) {
        // Reset view nếu không có dữ liệu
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

    private void setupTopItem(View card, ImageView img, TextView tv, Map<String, Object> story) {
        String title = null;
        if (story.containsKey("name")) title = (String) story.get("name");
        else if (story.containsKey("title")) title = (String) story.get("title");

        String coverUrl = null;
        if (story.containsKey("coverUrl")) coverUrl = (String) story.get("coverUrl");
        else if (story.containsKey("cover_image")) coverUrl = (String) story.get("cover_image");
        else if (story.containsKey("image_url")) coverUrl = (String) story.get("image_url");

        tv.setText(title != null ? title : "Chưa cập nhật");

        if (coverUrl != null && !coverUrl.isEmpty()) {
            Glide.with(this).load(coverUrl).placeholder(R.drawable.mangore).into(img);
        } else {
            img.setImageResource(R.drawable.mangore);
        }

        card.setOnClickListener(v -> {
            Intent intent = new Intent(Home.this, StoryDetail.class);
            intent.putExtra("STORY_ID", (String) story.get("id"));
            startActivity(intent);
        });
    }

    private void setupStoryRecyclerView(RecyclerView recyclerView, List<Map<String, Object>> stories) {
        StoryAdapter adapter = new StoryAdapter(this, stories, storyData -> {
            Intent intent = new Intent(Home.this, StoryDetail.class);
            intent.putExtra("STORY_ID", (String) storyData.get("id"));
            startActivity(intent);
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerView.setAdapter(adapter);
    }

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

    private void loadNewWorks() {
        db.collection("story")
                .orderBy("createdAt", Query.Direction.DESCENDING) // Lấy truyện mới nhất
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

    private void loadRecommendedWorks() {
        // Sửa lại: Lấy truyện có nhiều lượt xem nhất (views)
        db.collection("story")
                .orderBy("views", Query.Direction.DESCENDING)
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

    private void navigateToActivity(Class<?> activityClass) {
        Intent intent = new Intent(this, activityClass);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(intent);
        overridePendingTransition(0, 0);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (bannerHelper != null) {
            bannerHelper.stopAutoScroll();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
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
