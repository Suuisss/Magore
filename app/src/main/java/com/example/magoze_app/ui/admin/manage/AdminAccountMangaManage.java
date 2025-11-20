package com.example.magoze_app.ui.admin.manage;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.ui.account.AccountUser;
import com.example.magoze_app.ui.admin.story.PostNewStory;
import com.example.magoze_app.ui.auth.Login;
import com.example.magoze_app.ui.home.Home;
import com.example.magoze_app.ui.home.HomeSearch;
import com.example.magoze_app.ui.library.PersonalLibrary;
import com.example.magoze_app.ui.order.Order;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class AdminAccountMangaManage extends AppCompatActivity {

    // Khai báo views
    private ImageView iv_back;
    private LinearLayout ll_manga_list, ll_upload, ll_set_price, ll_set_release;
    private BottomNavigationView bottomNavigationView;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.admin_account_manga_manage);

        // Khởi tạo Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Ánh xạ View
        iv_back = findViewById(R.id.iv_back);
        ll_manga_list = findViewById(R.id.ll_manga_list_admin_account_manga_manage);
        ll_upload = findViewById(R.id.ll_upload_admin_account_manga_manage);
        ll_set_price = findViewById(R.id.ll_set_price_admin_account_manga_manage);
        ll_set_release = findViewById(R.id.ll_set_release_admin_account_manga_manage);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Điều hướng
        iv_back.setOnClickListener(v -> finish());

        //Danh sách truyện
        ll_manga_list.setOnClickListener(v -> {
             startActivity(new Intent(AdminAccountMangaManage.this, AdminAccountMangaManageList.class));
        });

        //Đăng truyện
        ll_upload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(AdminAccountMangaManage.this, PostNewStory.class));
            }
        });

        // Các nút khác
        ll_set_price.setOnClickListener(v -> Toast.makeText(this, "Chức năng đang được phát triển", Toast.LENGTH_SHORT).show());
        ll_set_release.setOnClickListener(v -> Toast.makeText(this, "Chức năng đang được phát triển", Toast.LENGTH_SHORT).show());


        // Xử lý thanh điều hướng
        setupBottomNavigation();
    }

    private void setupBottomNavigation() {
        if (bottomNavigationView != null) {
            // Có thể cần đặt setSelectedItemId ở đây nếu bạn muốn mục nào đó được highlight
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    navigateTo(Home.class);
                    return true;
                } else if (itemId == R.id.nav_search) {
                    navigateTo(HomeSearch.class);
                    return true;
                } else if (itemId == R.id.nav_store) {
                    navigateTo(Order.class);
                    return true;
                } else if (itemId == R.id.nav_favorite) {
                    navigateTo(PersonalLibrary.class);
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    navigateToProfile();
                    return true;
                }
                return false;
            });
        }
    }

    private void navigateToProfile() {
        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Vui lòng đăng nhập trước", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, Login.class));
            return;
        }

        db.collection("users").document(mAuth.getCurrentUser().getUid()).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists() && "admin".equals(documentSnapshot.getString("role"))) {
                        navigateTo(AccountAdmin.class);
                    } else {
                        navigateTo(AccountUser.class);
                    }
                })
                .addOnFailureListener(e -> {
                    navigateTo(AccountUser.class);
                });
    }

    private void navigateTo(Class<?> activityClass) {
        Intent intent = new Intent(this, activityClass);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(intent);
        overridePendingTransition(0, 0); // Tắt hiệu ứng chuyển cảnh
    }
}
