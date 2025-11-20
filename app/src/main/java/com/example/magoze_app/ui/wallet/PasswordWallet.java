package com.example.magoze_app.ui.wallet;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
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
        rlPasswordContainer = findViewById(R.id.rl_password_container_password_wallet);
        btnAction = findViewById(R.id.btn_change_password_password_wallet);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        checkWalletStatus();
    }

    private void checkWalletStatus() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show();
            return;
        }

        tvEmail.setText(currentUser.getEmail());

        db.collection("users").document(currentUser.getUid()).get()
                .addOnSuccessListener(document -> {
                    boolean walletExists = document.contains("walletPassword");

                    if (walletExists) {
                        setupForExistingWallet();
                    } else {
                        setupForNewWallet();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi khi kiểm tra thông tin ví", Toast.LENGTH_SHORT).show();
                });
    }

    private void setupForExistingWallet() {
        rlPasswordContainer.setVisibility(RelativeLayout.VISIBLE);
        btnAction.setText("Đổi mật khẩu");
        tvPassword.setText("••••••");

        btnAction.setOnClickListener(v -> {
            // Mở ChangePasswordWallet Activity bằng Intent
            Intent intent = new Intent(this, ChangePasswordWallet.class);
            startActivity(intent);
        });
    }

    private void setupForNewWallet() {
        rlPasswordContainer.setVisibility(RelativeLayout.GONE);
        btnAction.setText("Tạo ví Magoze");

        btnAction.setOnClickListener(v -> {
            // Mở CreateWallet Activity bằng Intent
            Intent intent = new Intent(this, CreateWallet.class);
            startActivity(intent);
        });
    }
}
