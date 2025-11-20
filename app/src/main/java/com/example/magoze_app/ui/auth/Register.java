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

public class Register extends AppCompatActivity {
    private EditText edt_email_register, edt_password_register, edt_confirm_password_register;
    private Button continue_button_register;
    private TextView tv_login_register;
    private ImageView img_register_banner;
    private FirebaseAuth firebaseAuth;
    private TextView tv_forgotPassword_Register; // 1. ĐÃ THÊM: Khai báo biến

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.register);

        firebaseAuth = FirebaseAuth.getInstance();

        edt_email_register = findViewById(R.id.edt_email_register);
        edt_password_register = findViewById(R.id.edt_password_register);
        edt_confirm_password_register = findViewById(R.id.edt_confirm_password_register);
        continue_button_register = findViewById(R.id.continue_button_register);
        tv_login_register = findViewById(R.id.tv_login_register);
        img_register_banner = findViewById(R.id.img_register_banner);
        tv_forgotPassword_Register = findViewById(R.id.tv_forgotPassword_Register); // 2. ĐÃ THÊM: Ánh xạ view

        // 3. ĐÃ THÊM: Sự kiện click để chuyển sang màn hình Quên mật khẩu
        tv_forgotPassword_Register.setOnClickListener(v -> {
            Intent intent = new Intent(Register.this, ForgotPassword.class);
            startActivity(intent);
        });

        tv_login_register.setOnClickListener(v -> {
            // Chuyển về màn hình đăng nhập
            Intent intent = new Intent(Register.this, Login.class);
            startActivity(intent);
            finish(); // Kết thúc activity hiện tại
        });

        continue_button_register.setOnClickListener(v -> {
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

            // Tạo tài khoản mới với Firebase
            firebaseAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        if (task.isSuccessful()) {
                            // Đăng ký thành công
                            Toast.makeText(Register.this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
                            // Chuyển đến màn hình đăng nhập sau khi đăng ký thành công
                            Intent intent = new Intent(Register.this, Login.class);
                            startActivity(intent);
                            finish(); // Kết thúc activity hiện tại để người dùng không quay lại được
                        } else {
                            // Nếu đăng ký thất bại, hiển thị thông báo lỗi
                            Toast.makeText(Register.this, "Đăng ký thất bại: " + task.getException().getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }
}