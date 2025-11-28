package com.example.magoze_app.ui.wallet;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Locale;

public class Wallet extends AppCompatActivity {

    private TextView tvBalance;
    private Button btnDeposit, btnHistory;
    private ImageView btnBack;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.wallet);

        initViews();
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Tải lại dữ liệu ví mỗi khi quay lại màn hình để đảm bảo số dư luôn mới
        loadWalletData();
    }

    private void initViews() {
        tvBalance = findViewById(R.id.btn_balance_wallet); 
        btnDeposit = findViewById(R.id.btn_deposit_wallet);
        btnHistory = findViewById(R.id.btn_history_wallet);
        btnBack = findViewById(R.id.btn_back_wallet);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnDeposit.setOnClickListener(v -> {
            startActivity(new Intent(this, Deposit.class));
        });
        btnHistory.setOnClickListener(v -> {
            startActivity(new Intent(this, HistoryWallet.class));
        });
    }

    private void loadWalletData() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null || currentUser.getEmail() == null) {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show();
            return;
        }

        // Sửa ở đây: Dùng email thay vì uid để tìm đúng document người dùng
        DocumentReference walletRef = db.collection("users").document(currentUser.getEmail()).collection("wallet").document("main");

        walletRef.addSnapshotListener((snapshot, e) -> {
            if (e != null) {
                Toast.makeText(this, "Lỗi tải dữ liệu ví", Toast.LENGTH_SHORT).show();
                return;
            }

            if (snapshot != null && snapshot.exists()) {
                Double balance = snapshot.getDouble("balance");
                if (balance != null) {
                    tvBalance.setText(String.format(Locale.GERMANY, "%,.0fđ", balance));
                }
            } else {
                // Nếu ví không tồn tại, có thể tạo mới hoặc hiển thị 0
                tvBalance.setText("0đ");
            }
        });
    }
}
