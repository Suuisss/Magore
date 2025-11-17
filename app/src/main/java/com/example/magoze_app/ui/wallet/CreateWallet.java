package com.example.magoze_app.ui.wallet;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.MainActivity; // Import MainActivity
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

        initViews();
        setupListeners();
    }

    private void initViews() {
        etWalletPassword = findViewById(R.id.et_wallet_password);
        etConfirmWalletPassword = findViewById(R.id.et_confirm_wallet_password);
        btnCreateWallet = findViewById(R.id.btn_create_wallet);
        btnBack = findViewById(R.id.btn_back_create_wallet);
    }

    private void setupListeners() {
        // SỬA ĐỔI: Chuyển thẳng về trang chính (nơi chứa AccountUser)
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(CreateWallet.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            // Bạn có thể thêm extra để MainActivity biết cần chọn tab AccountUser
            // intent.putExtra("NAVIGATE_TO", "PROFILE"); 
            startActivity(intent);
            finish();
        });
        btnCreateWallet.setOnClickListener(v -> createWallet());
    }

    private void createWallet() {
        String password = etWalletPassword.getText().toString().trim();
        String confirmPassword = etConfirmWalletPassword.getText().toString().trim();

        if (TextUtils.isEmpty(password) || TextUtils.isEmpty(confirmPassword)) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ mật khẩu", Toast.LENGTH_SHORT).show();
            return;
        }

        // Kiểm tra mật khẩu phải là 6 chữ số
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

        // Mã hóa mật khẩu bằng jBCrypt
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

        // Tạo dữ liệu ví
        Map<String, Object> walletData = new HashMap<>();
        walletData.put("walletBalance", 0);
        walletData.put("walletPassword", hashedPassword);

        // Lưu vào Firestore
        db.collection("users").document(currentUser.getUid())
                .update(walletData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(CreateWallet.this, "Tạo ví thành công!", Toast.LENGTH_SHORT).show();
                    // Chuyển đến màn hình PasswordWallet
                    Intent intent = new Intent(CreateWallet.this, PasswordWallet.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(CreateWallet.this, "Lỗi: Không thể tạo ví.", Toast.LENGTH_SHORT).show();
                });
    }
}
