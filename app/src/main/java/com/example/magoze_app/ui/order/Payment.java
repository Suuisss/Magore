package com.example.magoze_app.ui.order;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

// SỬA ĐỔI: Chuyển từ Fragment sang AppCompatActivity
public class Payment extends AppCompatActivity {

    public static final String EXTRA_SELECTED_METHOD = "SELECTED_METHOD";
    public static final String EXTRA_ORDER_TOTAL = "ORDER_TOTAL";

    private TextView tvCashOnDelivery;
    private TextView tvMangoreWallet;
    private ImageView btnBack;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private double orderTotal = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.payment);

        // Lấy tổng tiền đơn hàng từ Intent
        orderTotal = getIntent().getDoubleExtra(EXTRA_ORDER_TOTAL, 0);

        // Khởi tạo Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Ánh xạ views
        tvCashOnDelivery = findViewById(R.id.tv_receive_payment_payment);
        tvMangoreWallet = findViewById(R.id.tv_wallet_payment_payment);
        btnBack = findViewById(R.id.btn_back_payment);

        // Thiết lập sự kiện
        btnBack.setOnClickListener(v -> finish()); // Quay về màn hình Order

        tvCashOnDelivery.setOnClickListener(v -> {
            returnPaymentMethod("COD"); // COD = Cash On Delivery
        });

        tvMangoreWallet.setOnClickListener(v -> {
            checkWalletBalance();
        });
    }

    private void checkWalletBalance() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("users").document(currentUser.getUid()).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists() && documentSnapshot.contains("walletBalance")) {
                        double walletBalance = documentSnapshot.getDouble("walletBalance");

                        if (walletBalance >= orderTotal) {
                            returnPaymentMethod("WALLET");
                        } else {
                            Toast.makeText(this, "Số dư trong ví không đủ để thanh toán", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "Không tìm thấy thông tin ví", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi khi kiểm tra số dư", Toast.LENGTH_SHORT).show();
                });
    }

    // SỬA ĐỔI: Gửi kết quả về cho Activity trước đó
    private void returnPaymentMethod(String method) {
        Intent resultIntent = new Intent();
        resultIntent.putExtra(EXTRA_SELECTED_METHOD, method);
        setResult(Activity.RESULT_OK, resultIntent);
        finish(); // Đóng Activity và gửi kết quả về
    }
}
