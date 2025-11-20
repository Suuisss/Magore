package com.example.magoze_app.ui.admin.manage;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.ui.account.AccountUser;
import com.example.magoze_app.ui.account.InfoUser;
import com.example.magoze_app.ui.auth.Login;
import com.example.magoze_app.ui.home.Home;
import com.example.magoze_app.ui.home.HomeSearch;
import com.example.magoze_app.ui.library.PersonalLibrary;
import com.example.magoze_app.ui.order.Order;
import com.example.magoze_app.ui.order.OrderStatus;
import com.example.magoze_app.ui.wallet.Wallet;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class AccountAdmin extends AppCompatActivity {
    private BottomNavigationView bottomNavigationView;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private LinearLayout ll_library_admin_account, ll_wallet_admin_account, ll_order_admin_account, ll_edit_admin_account, ll_output_admin_account;
    private Button btn_edit_admin_account;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.admin_account);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        //Ánh xạ
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        btn_edit_admin_account = findViewById(R.id.btn_edit_admin_account);
        ll_library_admin_account = findViewById(R.id.ll_library_admin_account);
        ll_wallet_admin_account = findViewById(R.id.ll_wallet_admin_account);
        ll_order_admin_account = findViewById(R.id.ll_order_admin_account);
        ll_edit_admin_account = findViewById(R.id.ll_edit_admin_account);
        ll_output_admin_account = findViewById(R.id.ll_output_admin_account);

        //Chuyển đến infoUser
        btn_edit_admin_account.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseUser currentUser = mAuth.getCurrentUser();
                if (currentUser != null) {
                    Intent intent = new Intent(AccountAdmin.this, InfoUser.class);
                    intent.putExtra("uid", currentUser.getUid());
                    startActivity(intent);
                }
            }
        });

        //Chuyển đến thư viện cá nhân
        ll_library_admin_account.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(AccountAdmin.this, PersonalLibrary.class));
            }
        });
        //Chuyển đến ví mangore
        ll_wallet_admin_account.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(AccountAdmin.this, Wallet.class));
            }
        });
        //Chuyển đến giỏ hàng
        ll_order_admin_account.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(AccountAdmin.this, OrderStatus.class));
            }
        });
        //Chuyển đến chỉnh sửa thông tin
        ll_edit_admin_account.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(AccountAdmin.this, AdminAccountManage.class));
            }
        });
        //Logout
        ll_output_admin_account.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLogoutDialog();
            }
        });

        setupBottomNavigation();
    }

    private void setupBottomNavigation() {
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
                    // Đã ở trang này, không cần làm gì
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

    private void navigateTo(Class<?> activityClass) {
        Intent intent = new Intent(this, activityClass);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(intent);
        overridePendingTransition(0, 0); // Tắt hiệu ứng chuyển cảnh
    }
}
