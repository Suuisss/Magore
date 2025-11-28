package com.example.magoze_app.ui.account;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;
import com.example.magoze_app.ui.admin.manage.AdminAccountManage;
import com.example.magoze_app.ui.auth.Login;
import com.example.magoze_app.ui.cart.Cart;
import com.example.magoze_app.ui.home.Home;
import com.example.magoze_app.ui.home.HomeSearch;
import com.example.magoze_app.ui.library.PersonalLibrary;
import com.example.magoze_app.ui.order.OrderStatus;
import com.example.magoze_app.ui.wallet.Wallet;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.ismaeldivita.chipnavigation.ChipNavigationBar;

import java.util.HashMap;
import java.util.Map;

public class AccountUser extends AppCompatActivity {
    private TextView tvUsername;
    private ImageView ivAvatar;
    private ChipNavigationBar bottomNavigationView;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private boolean isAdmin = false;
    private View manage;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.account_user);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initViews();
        setupBottomNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserProfileAndSetupUI();
        if (bottomNavigationView != null) {
            bottomNavigationView.setItemSelected(R.id.nav_profile, true);
        }
    }

    private void initViews() {
        tvUsername = findViewById(R.id.tv_username_account_user);
        ivAvatar = findViewById(R.id.iv_avatar_account_user);
        bottomNavigationView = findViewById(R.id.bottom_navigation_account_user);
        manage = findViewById(R.id.manage);

        View layoutWallet = findViewById(R.id.wallet);
        View layoutOrder = findViewById(R.id.order);
        View layoutLogout = findViewById(R.id.logout);
        ImageView btnEdit = findViewById(R.id.edit_account_user);

        if (layoutWallet != null) layoutWallet.setOnClickListener(v -> navigateTo(Wallet.class));
        if (layoutOrder != null) layoutOrder.setOnClickListener(v -> navigateTo(OrderStatus.class));
        if (layoutLogout != null) layoutLogout.setOnClickListener(v -> showLogoutDialog());
        if (btnEdit != null) btnEdit.setOnClickListener(v -> navigateTo(InfoUser.class));
    }

    private void loadUserProfileAndSetupUI() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null || currentUser.getEmail() == null) {
            Intent intent = new Intent(this, Login.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            return;
        }

        isAdmin = "admin@mangore.com".equalsIgnoreCase(currentUser.getEmail());
        if (isAdmin) {
            manage.setVisibility(View.VISIBLE);
            manage.setOnClickListener(v -> navigateTo(AdminAccountManage.class));
        } else {
            manage.setVisibility(View.GONE);
        }

        DocumentReference userRef = db.collection("users").document(currentUser.getEmail());
        userRef.get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                String fullName = doc.getString("fullName");
                String avatarUrl = doc.getString("avatarUrl");

                if (fullName != null && !fullName.isEmpty()) {
                    tvUsername.setText(fullName);
                } else {
                    tvUsername.setText(currentUser.getEmail());
                }

                if (avatarUrl != null && !avatarUrl.isEmpty()) {
                    Glide.with(this).load(avatarUrl).placeholder(R.drawable.ic_profile).into(ivAvatar);
                } else {
                    ivAvatar.setImageResource(R.drawable.ic_profile);
                }

                if (!isAdmin) {
                    setupUserCollectionsIfNeeded(userRef);
                }

            } else {
                tvUsername.setText(currentUser.getEmail());
                ivAvatar.setImageResource(R.drawable.ic_profile);
                Log.w("AccountUser", "Không tìm thấy document cho user: " + currentUser.getEmail());
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Lỗi tải thông tin.", Toast.LENGTH_SHORT).show();
            tvUsername.setText(currentUser.getEmail());
        });
    }

    private void setupUserCollectionsIfNeeded(DocumentReference userRef) {
        DocumentReference walletRef = userRef.collection("wallet").document("main");
        walletRef.get().addOnSuccessListener(w -> {
            if (!w.exists()) {
                Map<String, Object> wallet = new HashMap<>();
                wallet.put("balance", 0);
                walletRef.set(wallet);
            }
        });
    }

    private void setupBottomNavigation() {
        if (bottomNavigationView != null) {
            bottomNavigationView.setItemSelected(R.id.nav_profile, true);
            bottomNavigationView.setOnItemSelectedListener(itemId -> {
                if (itemId == R.id.nav_home) {
                    navigateTo(Home.class);
                } else if (itemId == R.id.nav_search) {
                    navigateTo(HomeSearch.class);
                } else if (itemId == R.id.nav_store) {
                    navigateTo(Cart.class);
                } else if (itemId == R.id.nav_favorite) {
                    navigateTo(PersonalLibrary.class);
                } else if (itemId == R.id.nav_profile) {
                    // Current
                }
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

    private void navigateTo(Class<?> activityClass) {
        Intent intent = new Intent(this, activityClass);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(intent);
        overridePendingTransition(0, 0);
    }
}
