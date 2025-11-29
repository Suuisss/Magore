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

public class BannerHelper {
    private Context context;
    private RecyclerView recyclerView;
    private FirebaseFirestore db;
    private Handler sliderHandler = new Handler(Looper.getMainLooper());
    private Runnable sliderRunnable;
    private static final long SLIDE_DURATION = 3000; // 3 giây

    public BannerHelper(Context context, RecyclerView recyclerView, FirebaseFirestore db) {
        this.context = context;
        this.recyclerView = recyclerView;
        this.db = db;
        init();
    }

    private void init() {
        recyclerView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false));
        
        // Gắn SnapHelper nếu chưa có
        if (recyclerView.getOnFlingListener() == null) {
            PagerSnapHelper snapHelper = new PagerSnapHelper();
            snapHelper.attachToRecyclerView(recyclerView);
        }

        sliderRunnable = new Runnable() {
            @Override
            public void run() {
                if (recyclerView != null && recyclerView.getAdapter() != null) {
                    int itemCount = recyclerView.getAdapter().getItemCount();
                    if (itemCount > 0) {
                        LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                        if (layoutManager != null) {
                            int currentPosition = layoutManager.findFirstVisibleItemPosition();
                            int nextPosition = currentPosition + 1;
                            recyclerView.smoothScrollToPosition(nextPosition);
                        }
                    }
                }
                sliderHandler.postDelayed(this, SLIDE_DURATION);
            }
        };
    }

    public void loadBanners() {
        db.collection("banners")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Map<String, Object>> bannerStories = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        bannerStories.add(document.getData());
                    }
                    CarouselAdapter adapter = new CarouselAdapter(context, bannerStories);
                    recyclerView.setAdapter(adapter);

                    // Logic cuộn vô tận: bắt đầu từ giữa
                    if (adapter.getItemCount() > 0 && !bannerStories.isEmpty()) {
                        int middle = Integer.MAX_VALUE / 2;
                        int startPos = middle - (middle % bannerStories.size());
                        recyclerView.scrollToPosition(startPos);
                    }

                    startAutoScroll();
                });
    }

    public void startAutoScroll() {
        sliderHandler.removeCallbacks(sliderRunnable);
        sliderHandler.postDelayed(sliderRunnable, SLIDE_DURATION);
    }

    public void stopAutoScroll() {
        sliderHandler.removeCallbacks(sliderRunnable);
    }
}
