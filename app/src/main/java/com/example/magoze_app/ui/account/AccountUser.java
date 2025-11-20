package com.example.magoze_app.ui.account;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;
import com.example.magoze_app.ui.auth.Login;
import com.example.magoze_app.ui.home.Home;
import com.example.magoze_app.ui.home.HomeSearch;
import com.example.magoze_app.ui.library.PersonalLibrary;
import com.example.magoze_app.ui.order.Order;
import com.example.magoze_app.ui.order.OrderInDelivery;
import com.example.magoze_app.ui.wallet.Wallet;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import de.hdodenhof.circleimageview.CircleImageView;

public class AccountUser extends AppCompatActivity {

    private TextView tvUsername;
    private CircleImageView ivAvatar;
    private BottomNavigationView bottomNavigationView;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.account_user);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initViews();
        setupNavigation();
        loadUserProfile();
    }

    private void initViews() {
        tvUsername = findViewById(R.id.tv_username_account_user);
        ivAvatar = findViewById(R.id.iv_profile_icon_account_user);
        bottomNavigationView = findViewById(R.id.bottom_navigation_account_user);
    }

    private void setupNavigation() {
        ImageButton btnEditAccountUser = findViewById(R.id.btn_edit_account_user);
        View layoutLibrary = findViewById(R.id.layout_library_account_user);
        View layoutWallet = findViewById(R.id.layout_wallet_account_user);
        View layoutOrder = findViewById(R.id.layout_order_account_user);
        View layoutLogout = findViewById(R.id.layout_logout_account_user);

        // Nút edit profile
        btnEditAccountUser.setOnClickListener(v -> {
            Intent intent = new Intent(AccountUser.this, InfoUser.class);
            startActivity(intent);
        });

        // Các mục menu chính
        layoutLibrary.setOnClickListener(v -> navigateTo(PersonalLibrary.class));
        layoutWallet.setOnClickListener(v -> navigateTo(Wallet.class));
        layoutOrder.setOnClickListener(v -> navigateTo(OrderInDelivery.class));
        layoutLogout.setOnClickListener(v -> showLogoutDialog());
        
        // Các nút mũi tên (forward buttons)
        View btnForwardLibrary = findViewById(R.id.btn_forward_library_account_user);
        if (btnForwardLibrary != null) btnForwardLibrary.setOnClickListener(v -> navigateTo(PersonalLibrary.class));
        
        View btnForwardWallet = findViewById(R.id.btn_forward_wallet_account_user);
        if (btnForwardWallet != null) btnForwardWallet.setOnClickListener(v -> navigateTo(Wallet.class));
        
        View btnForwardOrder = findViewById(R.id.btn_forward_order_account_user);
        if (btnForwardOrder != null) btnForwardOrder.setOnClickListener(v -> navigateTo(OrderInDelivery.class));

        // Bottom Navigation
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_profile);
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
                    return true;
                }
                return false;
            });
        }
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc chắn muốn đăng xuất?")
                .setPositiveButton("Đồng ý", (dialog, which) -> {
                    mAuth.signOut();
                    Intent intent = new Intent(this, Login.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void loadUserProfile() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            DocumentReference userRef = db.collection("users").document(currentUser.getUid());
            userRef.get().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    DocumentSnapshot document = task.getResult();
                    if (document != null && document.exists()) {
                        // Ưu tiên lấy fullName, nếu không có thì lấy username
                        String fullName = document.getString("fullName");
                        if (fullName == null || fullName.isEmpty()) {
                            fullName = document.getString("username");
                        }
                        // Nếu vẫn null thì để mặc định
                        if (fullName == null || fullName.isEmpty()) {
                            fullName = "Người dùng";
                        }
                        
                        tvUsername.setText(fullName);

                        String avatarUrl = document.getString("avatarUrl");
                        if (avatarUrl != null && !avatarUrl.isEmpty()) {
                            Glide.with(this).load(avatarUrl).into(ivAvatar);
                        }
                    }
                }
            });
        } else {
            Intent intent = new Intent(this, Login.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        }
    }

    private void navigateTo(Class<?> activityClass) {
        Intent intent = new Intent(this, activityClass);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(intent);
        overridePendingTransition(0, 0);
    }
}
