package com.example.magoze_app.ui.account;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;
import com.example.magoze_app.ui.auth.Login;
import com.example.magoze_app.ui.home.Home;
import com.example.magoze_app.ui.home.HomeSearch;
import com.example.magoze_app.ui.library.PersonalLibraryHistory;
import com.example.magoze_app.ui.order.Order;
import com.example.magoze_app.ui.order.OrderInDelivery;
import com.example.magoze_app.ui.wallet.Wallet;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import de.hdodenhof.circleimageview.CircleImageView;

public class AccountUser extends AppCompatActivity {

    private static final String TAG = "AccountUser";

    private TextView tvUsername;
    private CircleImageView ivAvatar;
    private BottomNavigationView bottomNavigationView;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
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
        findViewById(R.id.layout_library_account_user).setOnClickListener(v ->
                startActivity(new Intent(AccountUser.this, PersonalLibraryHistory.class))
        );
        findViewById(R.id.layout_wallet_account_user).setOnClickListener(v ->
                startActivity(new Intent(AccountUser.this, Wallet.class))
        );
        findViewById(R.id.layout_order_account_user).setOnClickListener(v ->
                startActivity(new Intent(AccountUser.this, OrderInDelivery.class))
        );
        findViewById(R.id.layout_logout_account_user).setOnClickListener(v -> showLogoutDialog());

        btnEditAccountUser.setOnClickListener(v ->
                startActivity(new Intent(AccountUser.this, InfoUser.class))
        );

        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_profile);
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    startActivity(new Intent(AccountUser.this, Home.class));
                    finish();
                } else if (itemId == R.id.nav_search) {
                    startActivity(new Intent(AccountUser.this, HomeSearch.class));
                    finish();
                } else if (itemId == R.id.nav_store) {
                    startActivity(new Intent(AccountUser.this, Order.class));
                    finish();
                } else if (itemId == R.id.nav_favorite) {
                    startActivity(new Intent(AccountUser.this, PersonalLibraryHistory.class));
                    finish();
                }
                return true;
            });
        }
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc chắn muốn đăng xuất?")
                .setPositiveButton("Đồng ý", (dialog, which) -> {
                    mAuth.signOut();
                    Intent intent = new Intent(AccountUser.this, Login.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void loadUserProfile() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Log.w(TAG, "User chưa đăng nhập, chuyển sang Login");
            startLoginActivity();
            return;
        }

        String email = currentUser.getEmail();
        tvUsername.setText(email != null ? email : "Người dùng Magoze");

        String uid = currentUser.getUid();

        // Nếu bạn vẫn muốn load avatar từ Firestore thì giữ đoạn này
        DocumentReference userRef = db.collection("users").document(uid);
        userRef.get().addOnSuccessListener(document -> {
            if (document != null && document.exists()) {
                String avatarUrl = document.getString("avatarUrl");
                if (avatarUrl != null && !avatarUrl.isEmpty()) {
                    Glide.with(this).load(avatarUrl).into(ivAvatar);
                } else {
                    ivAvatar.setImageResource(R.drawable.ic_profile);
                }
            } else {
                ivAvatar.setImageResource(R.drawable.ic_profile);
            }
        }).addOnFailureListener(e -> {
            Log.e(TAG, "Lỗi tải avatar: ", e);
            ivAvatar.setImageResource(R.drawable.ic_profile);
        });
    }


    private void startLoginActivity() {
        Intent intent = new Intent(AccountUser.this, Login.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
