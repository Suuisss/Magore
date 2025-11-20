package com.example.magoze_app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class Register extends AppCompatActivity {
    private EditText edt_email_register, edt_password_register, edt_confirm_password_register;
    private Button continue_button_register;
    private TextView tv_login_register;
    private ImageView img_register_banner;
    private TextView tv_forgotPassword_Register;
    
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore db; // Thêm Firestore

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.register);

        firebaseAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance(); // Khởi tạo Firestore

        initViews();
        setupListeners();
    }

    private void initViews() {
        edt_email_register = findViewById(R.id.edt_email_register);
        edt_password_register = findViewById(R.id.edt_password_register);
        edt_confirm_password_register = findViewById(R.id.edt_confirm_password_register);
        continue_button_register = findViewById(R.id.continue_button_register);
        tv_login_register = findViewById(R.id.tv_login_register);
        img_register_banner = findViewById(R.id.img_register_banner);
        tv_forgotPassword_Register = findViewById(R.id.tv_forgotPassword_Register);
    }

    private void setupListeners() {
        tv_forgotPassword_Register.setOnClickListener(v -> {
            Intent intent = new Intent(Register.this, ForgotPassword.class);
            startActivity(intent);
        });

        tv_login_register.setOnClickListener(v -> {
            Intent intent = new Intent(Register.this, Login.class);
            startActivity(intent);
            finish();
        });

        continue_button_register.setOnClickListener(v -> {
            String email = edt_email_register.getText().toString().trim();
            String password = edt_password_register.getText().toString().trim();
            String confirmPassword = edt_confirm_password_register.getText().toString().trim();

            if (validateInput(email, password, confirmPassword)) {
                registerUser(email, password);
            }
        });
    }

    private boolean validateInput(String email, String password, String confirmPassword) {
        if (email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Email không hợp lệ", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Mật khẩu không khớp", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        if (password.length() < 6) {
            Toast.makeText(this, "Mật khẩu phải có ít nhất 6 ký tự", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void registerUser(String email, String password) {
        continue_button_register.setEnabled(false); // Chặn click nhiều lần
        Toast.makeText(this, "Đang đăng ký...", Toast.LENGTH_SHORT).show();

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = firebaseAuth.getCurrentUser();
                        if (firebaseUser != null) {
                            saveUserToFirestore(firebaseUser.getUid(), email);
                        }
                    } else {
                        continue_button_register.setEnabled(true);
                        Toast.makeText(Register.this, "Đăng ký thất bại: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saveUserToFirestore(String uid, String email) {
        Map<String, Object> user = new HashMap<>();
        user.put("email", email);
        user.put("role", "user"); // Mặc định là user thường
        user.put("username", email); // Tạm lấy email làm username
        user.put("fullName", ""); // Để trống, người dùng cập nhật sau
        user.put("avatarUrl", "");
        user.put("walletBalance", 0); // Khởi tạo ví 0đ

        db.collection("users").document(uid)
                .set(user)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(Register.this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
                    // Chuyển đến màn hình đăng nhập
                    Intent intent = new Intent(Register.this, Login.class);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    continue_button_register.setEnabled(true);
                    Toast.makeText(Register.this, "Lỗi lưu dữ liệu: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
