package com.example.magoze_app.ui.wallet;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.ui.account.AccountUser;
import com.example.magoze_app.ui.home.Home;
import com.example.magoze_app.ui.home.HomeSearch;
import com.example.magoze_app.ui.library.PersonalLibraryHistory;
import com.example.magoze_app.ui.order.Order;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Locale;

public class Wallet extends AppCompatActivity {

    private Button btnBalance;
    private ImageView btnBack;
    private BottomNavigationView bottomNavigationView;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.wallet);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        initViews();
        setupNavigation();
        loadWalletBalance();
    }

    private void initViews() {
        btnBalance = findViewById(R.id.btn_balance_wallet);
        btnBack = findViewById(R.id.btn_back_wallet);
        bottomNavigationView = findViewById(R.id.bottom_navigation_wallet);
    }

    private void setupNavigation() {
        btnBack.setOnClickListener(v -> finish()); 

        findViewById(R.id.btn_deposit_wallet).setOnClickListener(v -> navigateToActivity(Deposit.class));
        findViewById(R.id.btn_password_wallet).setOnClickListener(v -> navigateToActivity(PasswordWallet.class));
        findViewById(R.id.btn_history_wallet).setOnClickListener(v -> navigateToActivity(HistoryWallet.class));

        if (bottomNavigationView == null) return;
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                navigateToActivity(Home.class);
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

    private void loadWalletBalance() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("users").document(currentUser.getUid()).get().addOnSuccessListener(document -> {
            if (document.exists() && document.contains("walletBalance")) {
                btnBalance.setText(String.format(Locale.GERMANY, "%,.0fđ", document.getDouble("walletBalance")));
            } else {
                btnBalance.setText("0đ");
            }
        });
    }

    private void navigateToActivity(Class<?> activityClass) {
        Intent intent = new Intent(this, activityClass);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(intent);
        overridePendingTransition(0, 0);
    }
}
