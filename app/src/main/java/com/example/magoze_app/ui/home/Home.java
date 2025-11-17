package com.example.magoze_app.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.magoze_app.R;
import com.example.magoze_app.ui.account.AccountUser;
import com.example.magoze_app.ui.library.PersonalLibraryHistory;
import com.example.magoze_app.ui.order.Order;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class Home extends AppCompatActivity {

    private RecyclerView topCarouselRecyclerView, bestSellerRecyclerView, newWorksRecyclerView, recommendedWorksRecyclerView, notificationListView;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home);

        initViews();
        setupNavigation();
        setupRecyclerViews();
        loadAllData();
    }

    private void initViews() {
        bottomNavigationView = findViewById(R.id.bottom_navigation);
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
                navigateToActivity(PersonalLibraryHistory.class);
                return true;
            } else if (itemId == R.id.nav_profile) {
                navigateToActivity(AccountUser.class);
                return true;
            }
            return false;
        });
    }

    private void navigateToActivity(Class<?> activityClass) {
        Intent intent = new Intent(this, activityClass);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(intent);
        overridePendingTransition(0, 0);
    }

    // SỬA ĐỔI: Thêm kiểm tra null để đảm bảo an toàn
    private void setupRecyclerViews() {
        if (topCarouselRecyclerView != null) {
            topCarouselRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        }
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
        // Bạn có thể bắt đầu tải dữ liệu cho các RecyclerView ở đây
    }
}
