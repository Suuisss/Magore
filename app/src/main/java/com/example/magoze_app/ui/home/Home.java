package com.example.magoze_app.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSnapHelper;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SnapHelper;

import com.example.magoze_app.R;
import com.example.magoze_app.ui.account.AccountUser;
import com.example.magoze_app.ui.admin.manage.AccountAdmin;
import com.example.magoze_app.ui.auth.Login;
import com.example.magoze_app.ui.library.PersonalLibrary;
import com.example.magoze_app.ui.order.Order;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Home extends AppCompatActivity {

    private RecyclerView topCarouselRecyclerView, bestSellerRecyclerView, newWorksRecyclerView, recommendedWorksRecyclerView, notificationListView;
    private BottomNavigationView bottomNavigationView;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    // Xử lý tự động cuộn
    private Handler sliderHandler = new Handler(Looper.getMainLooper());
    private Runnable sliderRunnable = new Runnable() {
        @Override
        public void run() {
            if (topCarouselRecyclerView != null && topCarouselRecyclerView.getAdapter() != null) {
                int itemCount = topCarouselRecyclerView.getAdapter().getItemCount();
                if (itemCount > 0) {
                    LinearLayoutManager layoutManager = (LinearLayoutManager) topCarouselRecyclerView.getLayoutManager();
                    if (layoutManager != null) {
                        int currentPosition = layoutManager.findFirstVisibleItemPosition();
                        int nextPosition = (currentPosition + 1) % itemCount; // Quay về 0 nếu đến cuối
                        topCarouselRecyclerView.smoothScrollToPosition(nextPosition);
                        
                        // Lặp lại sau 3 giây
                        sliderHandler.postDelayed(this, 3000);
                    }
                }
            }
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home);

        initFirebase();
        initViews();
        setupNavigation();
        setupRecyclerViews();
        loadAllData();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Dừng tự động cuộn khi thoát app hoặc màn hình tắt
        sliderHandler.removeCallbacks(sliderRunnable);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Tiếp tục tự động cuộn khi quay lại
        sliderHandler.postDelayed(sliderRunnable, 3000);
    }

    private void initFirebase() {
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
    }

    private void initViews() {
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        topCarouselRecyclerView = findViewById(R.id.top_carousel_recycler_view);
        
        // Các RecyclerView khác nếu có trong layout thì ánh xạ ở đây
        // bestSellerRecyclerView = findViewById(R.id.best_seller_recycler_view);
        // newWorksRecyclerView = findViewById(R.id.new_works_recycler_view);
        // recommendedWorksRecyclerView = findViewById(R.id.recommended_works_recycler_view);
        // notificationListView = findViewById(R.id.notification_list_view);
    }

    private void setupNavigation() {
        if (bottomNavigationView == null) return;

        bottomNavigationView.setSelectedItemId(R.id.nav_home);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                return true;
            } else if (itemId == R.id.nav_search) {
                navigateToActivity(HomeSearch.class);
                return true;
            } else if (itemId == R.id.nav_store) {
                navigateToActivity(Order.class);
                return true;
            } else if (itemId == R.id.nav_favorite) {
                navigateToActivity(PersonalLibrary.class);
                return true;
            } else if (itemId == R.id.nav_profile) {
                navigateToProfile();
                return true;
            }
            return false;
        });
    }

    private void navigateToProfile() {
        // Nếu chưa đăng nhập, chuyển về trang Login
        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Vui lòng đăng nhập trước", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, Login.class));
            return;
        }
        
        db.collection("users").document(mAuth.getCurrentUser().getUid()).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String role = documentSnapshot.getString("role");
                        if ("admin".equals(role)) {
                            navigateToActivity(AccountAdmin.class);
                        } else {
                            navigateToActivity(AccountUser.class);
                        }
                    } else {
                        // Có tài khoản Auth nhưng chưa có thông tin trong Firestore -> Mặc định vào User
                        navigateToActivity(AccountUser.class);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("Home", "Lỗi lấy thông tin user: " + e.getMessage());
                    // Nếu lỗi mạng hoặc lỗi khác, vẫn cho phép vào trang User để không bị kẹt
                    navigateToActivity(AccountUser.class);
                });
    }

    private void navigateToActivity(Class<?> activityClass) {
        Intent intent = new Intent(this, activityClass);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(intent);
        overridePendingTransition(0, 0);
    }

    private void setupRecyclerViews() {
        if (topCarouselRecyclerView != null) {
            // Setup LayoutManager cho Carousel nằm ngang
            topCarouselRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            
            // Hiệu ứng Snap để căn giữa item khi lướt
            SnapHelper snapHelper = new LinearSnapHelper();
            snapHelper.attachToRecyclerView(topCarouselRecyclerView);
        }
        
        // Setup cho các RecyclerView khác nếu có
        if (bestSellerRecyclerView != null) {
            bestSellerRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        }
        if (newWorksRecyclerView != null) {
            newWorksRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        }
        if (recommendedWorksRecyclerView != null) {
            recommendedWorksRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        }
        if (notificationListView != null) {
            notificationListView.setLayoutManager(new LinearLayoutManager(this));
        }
    }

    private void loadAllData() {
        loadBannerStories();
        // Gọi thêm các hàm tải dữ liệu khác ở đây
    }

    private void loadBannerStories() {
        if (topCarouselRecyclerView == null) return;

        // Lấy các truyện được đánh dấu hiển thị trên banner, giới hạn 5
        db.collection("stories")
                .whereEqualTo("show_in_banner", true)
                .limit(5)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Map<String, Object>> bannerStories = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Map<String, Object> data = document.getData();
                        // Có thể thêm ID document vào map nếu cần dùng để click vào xem chi tiết
                        data.put("id", document.getId());
                        bannerStories.add(data);
                    }
                    
                    // Tạo Adapter và set cho RecyclerView
                    CarouselAdapter adapter = new CarouselAdapter(this, bannerStories);
                    topCarouselRecyclerView.setAdapter(adapter);
                    
                    // Bắt đầu tự động cuộn sau khi có dữ liệu
                    sliderHandler.removeCallbacks(sliderRunnable);
                    sliderHandler.postDelayed(sliderRunnable, 3000);
                })
                .addOnFailureListener(e -> {
                    Log.e("Home", "Lỗi tải banner: " + e.getMessage());
                });
    }
}
