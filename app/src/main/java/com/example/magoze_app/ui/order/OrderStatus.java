package com.example.magoze_app.ui.order;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.ui.account.AccountUser;
import com.example.magoze_app.ui.admin.manage.AccountAdmin;
import com.example.magoze_app.ui.auth.Login;
import com.example.magoze_app.ui.home.Home;
import com.example.magoze_app.ui.home.HomeSearch;
import com.example.magoze_app.ui.library.PersonalLibrary;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class OrderStatus extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.order_status);

        // Khởi tạo Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Ánh xạ View
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Xử lý thanh điều hướng
        setupBottomNavigation();
    }

    private void setupBottomNavigation() {
        // Đặt mục 'Cửa hàng' là được chọn
        bottomNavigationView.setSelectedItemId(R.id.nav_store);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                navigateTo(Home.class);
                return true;
            } else if (itemId == R.id.nav_search) {
                navigateTo(HomeSearch.class);
                return true;
            } else if (itemId == R.id.nav_store) {
                // Đã ở trang này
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
                    // Lỗi mạng -> Mặc định về User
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
