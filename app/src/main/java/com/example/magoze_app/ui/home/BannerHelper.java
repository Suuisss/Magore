package com.example.magoze_app.ui.home;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.example.magoze_app.adapter.CarouselAdapter;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Class hỗ trợ hiển thị Banner (BannerHelper)
 * CHỨC NĂNG: Quản lý việc hiển thị và tự động cuộn (auto-scroll) cho banner quảng cáo trên trang chủ.
 * CÁCH HOẠT ĐỘNG: Sử dụng RecyclerView kết hợp với Handler/Runnable để tạo hiệu ứng cuộn tự động sau mỗi 3 giây.
 */
public class BannerHelper {
    
    // Biến lưu trữ
    private Context context;
    private RecyclerView recyclerView; // Khung hiển thị banner
    private FirebaseFirestore db; // Database Firebase
    
    // Handler dùng để chạy tác vụ lặp lại (auto-scroll)
    private Handler sliderHandler = new Handler(Looper.getMainLooper());
    private Runnable sliderRunnable; // Tác vụ cuộn trang
    private static final long SLIDE_DURATION = 3000; // Thời gian chuyển ảnh: 3 giây

    // Constructor
    public BannerHelper(Context context, RecyclerView recyclerView, FirebaseFirestore db) {
        this.context = context;
        this.recyclerView = recyclerView;
        this.db = db;
        init(); // Gọi hàm khởi tạo
    }

    // ==================== 1. KHỞI TẠO (SETUP) ====================

    /**
     * Cài đặt RecyclerView và định nghĩa hành động cuộn tự động
     */
    private void init() {
        // Cài đặt hiển thị theo chiều ngang (HORIZONTAL)
        recyclerView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false));
        
        // Gắn PagerSnapHelper để khi vuốt, ảnh sẽ dừng lại đúng giữa màn hình (giống ViewPager)
        if (recyclerView.getOnFlingListener() == null) {
            PagerSnapHelper snapHelper = new PagerSnapHelper();
            snapHelper.attachToRecyclerView(recyclerView);
        }

        // Định nghĩa tác vụ tự động cuộn
        sliderRunnable = new Runnable() {
            @Override
            public void run() {
                if (recyclerView != null && recyclerView.getAdapter() != null) {
                    int itemCount = recyclerView.getAdapter().getItemCount();
                    if (itemCount > 0) {
                        LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                        if (layoutManager != null) {
                            // Tìm vị trí ảnh hiện tại -> Tính vị trí ảnh tiếp theo
                            int currentPosition = layoutManager.findFirstVisibleItemPosition();
                            int nextPosition = currentPosition + 1;
                            // Cuộn mượt mà đến ảnh tiếp theo
                            recyclerView.smoothScrollToPosition(nextPosition);
                        }
                    }
                }
                // Lặp lại tác vụ này sau SLIDE_DURATION (3 giây)
                sliderHandler.postDelayed(this, SLIDE_DURATION);
            }
        };
    }

    // ==================== 2. TẢI DỮ LIỆU & AUTO SCROLL ====================

    /**
     * Tải danh sách banner từ Firebase
     */
    public void loadBanners() {
        db.collection("banners")
                .orderBy("createdAt", Query.Direction.DESCENDING) // Lấy banner mới nhất
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Map<String, Object>> bannerStories = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        bannerStories.add(document.getData());
                    }
                    
                    // Gán adapter cho RecyclerView
                    CarouselAdapter adapter = new CarouselAdapter(context, bannerStories);
                    recyclerView.setAdapter(adapter);

                    // Mẹo tạo hiệu ứng cuộn vô tận (Infinite Scroll):
                    // Adapter sẽ trả về số lượng item rất lớn (MAX_VALUE).
                    // Ta bắt đầu hiển thị từ vị trí giữa danh sách ảo đó.
                    if (adapter.getItemCount() > 0 && !bannerStories.isEmpty()) {
                        int middle = Integer.MAX_VALUE / 2;
                        int startPos = middle - (middle % bannerStories.size());
                        recyclerView.scrollToPosition(startPos);
                    }

                    // Bắt đầu chạy tự động
                    startAutoScroll();
                });
    }

    /**
     * Bắt đầu chế độ tự động cuộn
     */
    public void startAutoScroll() {
        // Xóa các callback cũ để tránh chạy chồng chéo
        sliderHandler.removeCallbacks(sliderRunnable);
        // Đặt lịch chạy mới
        sliderHandler.postDelayed(sliderRunnable, SLIDE_DURATION);
    }

    /**
     * Dừng chế độ tự động cuộn (Gọi khi thoát màn hình để tiết kiệm pin)
     */
    public void stopAutoScroll() {
        sliderHandler.removeCallbacks(sliderRunnable);
    }
}
