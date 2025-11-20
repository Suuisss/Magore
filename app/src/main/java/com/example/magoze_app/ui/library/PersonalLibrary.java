package com.example.magoze_app.ui.library;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.ui.account.AccountUser;
import com.example.magoze_app.ui.admin.manage.AccountAdmin;
import com.example.magoze_app.ui.auth.Login;
import com.example.magoze_app.ui.home.Home;
import com.example.magoze_app.ui.home.HomeSearch;
import com.example.magoze_app.ui.order.Order;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class PersonalLibrary extends AppCompatActivity implements View.OnClickListener {

    private ImageView iv_back;
    private Button btn_history, btn_bought, btn_collection;
    private ListView lv_history, lv_bought, lv_collection;
    private BottomNavigationView bottomNavigationView;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.personal_library);

        // Khởi tạo Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Ánh xạ views
        iv_back = findViewById(R.id.iv_back);
        btn_history = findViewById(R.id.btn_history_personal_library);
        btn_bought = findViewById(R.id.btn_bought_personal_library);
        btn_collection = findViewById(R.id.btn_collection_personal_library);
        lv_history = findViewById(R.id.lv_personal_library_history);
        lv_bought = findViewById(R.id.lv_personal_library_bought);
        lv_collection = findViewById(R.id.lv_personal_library_collection);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Gán sự kiện click
        iv_back.setOnClickListener(this);
        btn_history.setOnClickListener(this);
        btn_bought.setOnClickListener(this);
        btn_collection.setOnClickListener(this);

        // Thiết lập trạng thái ban đầu
        selectTab(btn_bought); // Mặc định chọn tab "Đã mua"

        // Xử lý thanh điều hướng dưới
        setupBottomNavigation();
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.iv_back) {
            finish(); // Quay lại màn hình trước
        } else if (id == R.id.btn_history_personal_library) {
            selectTab(btn_history);
        } else if (id == R.id.btn_bought_personal_library) {
            selectTab(btn_bought);
        } else if (id == R.id.btn_collection_personal_library) {
            selectTab(btn_collection);
        }
    }

    private void selectTab(Button selectedButton) {
        // 1. Reset tất cả các nút về trạng thái không được chọn
        btn_history.setBackgroundColor(Color.parseColor("#F6F6F6"));
        btn_history.setTextColor(Color.BLACK);
        btn_bought.setBackgroundColor(Color.parseColor("#F6F6F6"));
        btn_bought.setTextColor(Color.BLACK);
        btn_collection.setBackgroundColor(Color.parseColor("#F6F6F6"));
        btn_collection.setTextColor(Color.BLACK);

        // 2. Ẩn tất cả các ListView
        lv_history.setVisibility(View.GONE);
        lv_bought.setVisibility(View.GONE);
        lv_collection.setVisibility(View.GONE);

        // 3. Thiết lập trạng thái được chọn cho nút được nhấn
        selectedButton.setBackgroundColor(Color.parseColor("#ffa9ab")); // màu hồng
        selectedButton.setTextColor(Color.WHITE);

        // 4. Hiển thị ListView tương ứng
        if (selectedButton.getId() == R.id.btn_history_personal_library) {
            lv_history.setVisibility(View.VISIBLE);
        } else if (selectedButton.getId() == R.id.btn_bought_personal_library) {
            lv_bought.setVisibility(View.VISIBLE);
        } else if (selectedButton.getId() == R.id.btn_collection_personal_library) {
            lv_collection.setVisibility(View.VISIBLE);
        }
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setSelectedItemId(R.id.nav_favorite);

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
