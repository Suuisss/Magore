package com.example.magoze_app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.magoze_app.R;
import com.google.firebase.auth.FirebaseAuth;

public class ForgotPassword extends AppCompatActivity {
    private EditText edt_email_forget_password;
    private Button btn_xac_nhan_gui_mail_forget_password;
    private FirebaseAuth firebaseAuth;
    private TextView tao_tai_khoan_forget_password;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.forget_password);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.forget_password), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Khởi tạo Firebase Auth
        firebaseAuth = FirebaseAuth.getInstance();

        // Ánh xạ view
        edt_email_forget_password = findViewById(R.id.edt_email_forget_password);
        btn_xac_nhan_gui_mail_forget_password = findViewById(R.id.btn_xac_nhan_gui_mail_forget_password);
        tao_tai_khoan_forget_password = findViewById(R.id.tao_tai_khoan_forget_password);

        // Chuyển sang màn hình đăng ký
        tao_tai_khoan_forget_password.setOnClickListener(v -> {
            Intent intent = new Intent(ForgotPassword.this, Register.class);
            startActivity(intent);
        });

        // Gửi email reset mật khẩu
        btn_xac_nhan_gui_mail_forget_password.setOnClickListener(v -> {
            String email = edt_email_forget_password.getText().toString().trim();

            if (email.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập email!", Toast.LENGTH_SHORT).show();
                return;
            }

            firebaseAuth.sendPasswordResetEmail(email)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Đã gửi email đặt lại mật khẩu! Vui lòng kiểm tra hộp thư.", Toast.LENGTH_LONG).show();
                        finish(); // Quay lại màn hình đăng nhập
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Gửi thất bại: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });
    }
}
