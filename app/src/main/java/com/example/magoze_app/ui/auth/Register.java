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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Register extends AppCompatActivity {
    private EditText edt_email_register, edt_password_register, edt_confirm_password_register;
    private Button continue_button_register;
    private TextView tv_login_register;
    private FirebaseAuth firebaseAuth;
    private TextView tv_forgotPassword_Register;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.register);

        firebaseAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        edt_email_register = findViewById(R.id.edt_email_register);
        edt_password_register = findViewById(R.id.edt_password_register);
        edt_confirm_password_register = findViewById(R.id.edt_confirm_password_register);
        continue_button_register = findViewById(R.id.continue_button_register);
        tv_login_register = findViewById(R.id.tv_login_register);
        tv_forgotPassword_Register = findViewById(R.id.tv_forgotPassword_Register);

        // Chuyển sang màn hình quên mật khẩu
        tv_forgotPassword_Register.setOnClickListener(v -> {
            startActivity(new Intent(Register.this, ForgotPassword.class));
        });

        // Chuyển sang màn hình login
        tv_login_register.setOnClickListener(v -> {
            startActivity(new Intent(Register.this, Login.class));
            finish();
        });

        continue_button_register.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String email = edt_email_register.getText().toString().trim();
        String password = edt_password_register.getText().toString().trim();
        String confirmPassword = edt_confirm_password_register.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Email không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Mật khẩu không khớp", Toast.LENGTH_SHORT).show();
            return;
        }

        // Bước 1: Kiểm tra xem email đã tồn tại trong Firestore chưa
        db.collection("users").document(email).get()
            .addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    // Email đã tồn tại, báo lỗi
                    Toast.makeText(this, "Email đã được sử dụng", Toast.LENGTH_SHORT).show();
                } else {
                    // Email chưa tồn tại, tiếp tục đăng ký bằng Firebase Auth
                    firebaseAuth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener(this, task -> {
                            if (task.isSuccessful()) {
                                FirebaseUser firebaseUser = firebaseAuth.getCurrentUser();
                                if (firebaseUser != null) {
                                    Map<String, Object> wallet = new HashMap<>();
                                    wallet.put("balance", 0);

                                    Map<String, Object> userData = new HashMap<>();
                                    userData.put("uid", firebaseUser.getUid());
                                    userData.put("fullName", "");
                                    userData.put("email", email);
                                    userData.put("wallet", wallet);

                                    db.collection("users").document(email)
                                            .set(userData)
                                            .addOnSuccessListener(aVoid -> {
                                                Toast.makeText(Register.this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
                                                startActivity(new Intent(Register.this, Login.class));
                                                finish();
                                            })
                                            .addOnFailureListener(e -> {
                                                Toast.makeText(Register.this, "Lỗi tạo thông tin người dùng: " + e.getMessage(),
                                                        Toast.LENGTH_SHORT).show();
                                            });
                                }
                            } else {
                                Toast.makeText(Register.this, "Đăng ký thất bại: " + task.getException().getMessage(),
                                        Toast.LENGTH_SHORT).show();
                            }
                        });
                }
            })
            .addOnFailureListener(e -> {
                Toast.makeText(this, "Lỗi kiểm tra email: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
    }
}
