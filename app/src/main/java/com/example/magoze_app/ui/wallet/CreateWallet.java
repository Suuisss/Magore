package com.example.magoze_app.ui.wallet;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import org.mindrot.jbcrypt.BCrypt;

import java.util.HashMap;
import java.util.Map;

public class CreateWallet extends AppCompatActivity {

    private TextInputEditText etWalletPassword, etConfirmWalletPassword;
    private Button btnCreateWallet;
    private ImageView btnBack;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.create_wallet);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        etWalletPassword = findViewById(R.id.et_wallet_password);
        etConfirmWalletPassword = findViewById(R.id.et_confirm_wallet_password);
        btnCreateWallet = findViewById(R.id.btn_create_wallet);
        btnBack = findViewById(R.id.btn_back_create_wallet);

        // Back button
        btnBack.setOnClickListener(v -> finish());

        // Create wallet button
        btnCreateWallet.setOnClickListener(v -> createWallet());
    }

    private void createWallet() {
        String password = etWalletPassword.getText().toString().trim();
        String confirmPassword = etConfirmWalletPassword.getText().toString().trim();

        if (TextUtils.isEmpty(password) || TextUtils.isEmpty(confirmPassword)) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ mật khẩu", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.matches("\\d{6}")) {
            Toast.makeText(this, "Mật khẩu phải là 6 chữ số.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Mật khẩu không khớp", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Bạn chưa đăng nhập", Toast.LENGTH_SHORT).show();
            return;
        }

        // Mã hóa mật khẩu
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

        Map<String, Object> walletData = new HashMap<>();
        walletData.put("walletBalance", 0);
        walletData.put("walletPassword", hashedPassword);

        db.collection("users").document(currentUser.getUid())
                .update(walletData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Tạo ví thành công!", Toast.LENGTH_SHORT).show();
                    finish(); // Đóng Activity sau khi tạo ví thành công
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi: Không thể tạo ví.", Toast.LENGTH_SHORT).show();
                });
    }
}
