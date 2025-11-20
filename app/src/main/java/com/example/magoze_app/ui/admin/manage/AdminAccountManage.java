package com.example.magoze_app.ui.admin.manage;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.ui.account.AccountUser;
import com.example.magoze_app.ui.admin.report.Ana_report;
import com.example.magoze_app.ui.auth.Login;
import com.example.magoze_app.ui.home.Home;
import com.example.magoze_app.ui.home.HomeSearch;
import com.example.magoze_app.ui.library.PersonalLibrary;
import com.example.magoze_app.ui.order.Order;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class AdminAccountManage extends AppCompatActivity {
    private ImageView iv_back;
    private LinearLayout ll_manga_manage_admin_account_manage, ll_nocti_admin_account_manage, ll_report_admin_account_manage, ll_usermanage_admin_account_manage;
    private BottomNavigationView bottomNavigationView;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.admin_account_manage);

        // Khởi tạo Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Ánh xạ views
        iv_back = findViewById(R.id.iv_back);
        ll_manga_manage_admin_account_manage = findViewById(R.id.ll_manga_manage_admin_account_manage);
        ll_nocti_admin_account_manage = findViewById(R.id.ll_nocti_admin_account_manage);
        ll_report_admin_account_manage = findViewById(R.id.ll_report_admin_account_manage);
        ll_usermanage_admin_account_manage = findViewById(R.id.ll_usermanage_admin_account_manage);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Sự kiện nút back
        iv_back.setOnClickListener(view -> finish());

        // Sự kiện các mục quản lý
        ll_manga_manage_admin_account_manage.setOnClickListener(view -> {
            Intent intent = new Intent(AdminAccountManage.this, AdminAccountMangaManage.class);
            startActivity(intent);
        });

        ll_report_admin_account_manage.setOnClickListener(view -> {
            Intent intent = new Intent(AdminAccountManage.this, Ana_report.class);
            startActivity(intent);
        });

        // Các mục chưa có chức năng
        ll_usermanage_admin_account_manage.setOnClickListener(view -> {
            Toast.makeText(AdminAccountManage.this, "Chức năng đang được phát triển", Toast.LENGTH_SHORT).show();
        });

        ll_nocti_admin_account_manage.setOnClickListener(view -> {
            Toast.makeText(AdminAccountManage.this, "Chức năng đang được phát triển", Toast.LENGTH_SHORT).show();
        });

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
