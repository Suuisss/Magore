package com.example.magoze_app.ui.wallet;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class PasswordWallet extends AppCompatActivity {

    private TextView tvEmail, tvPassword;
    private ImageView ivBack;
    private RelativeLayout rlPasswordContainer;
    private Button btnAction;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.password_wallet);

        tvEmail = findViewById(R.id.tv_value_email_password_wallet);
        tvPassword = findViewById(R.id.tv_value_password_password_wallet);
        ivBack = findViewById(R.id.iv_back_password_wallet);
        rlPasswordContainer = findViewById(R.id.rl_password_container_password_wallet);
        btnAction = findViewById(R.id.btn_change_password_password_wallet);
        // SỬA ĐỔI: Bỏ findViewById cho ivTogglePassword

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        ivBack.setOnClickListener(v -> finish());

        checkWalletStatus();
    }

    private void checkWalletStatus() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvEmail.setText(currentUser.getEmail());

        db.collection("users").document(currentUser.getUid()).get().addOnSuccessListener(document -> {
            boolean walletExists = document.contains("walletPassword");

            if (walletExists) {
                setupForExistingWallet();
            } else {
                setupForNewWallet();
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Lỗi khi kiểm tra thông tin ví", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupForExistingWallet() {
        rlPasswordContainer.setVisibility(View.VISIBLE);
        btnAction.setText("Đổi mật khẩu");
        tvPassword.setText("••••••");

        btnAction.setOnClickListener(v -> {
            Intent intent = new Intent(this, ChangePasswordWallet.class);
            startActivity(intent);
        });
    }

    private void setupForNewWallet() {
        rlPasswordContainer.setVisibility(View.GONE);
        btnAction.setText("Tạo ví Magoze");
        btnAction.setOnClickListener(v -> {
            Intent intent = new Intent(this, CreateWallet.class);
            startActivity(intent);
        });
    }
}
