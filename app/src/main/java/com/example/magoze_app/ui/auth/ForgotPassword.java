package com.example.magoze_app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.magoze_app.R;
import com.google.firebase.auth.FirebaseAuth;

public class ForgotPassword extends AppCompatActivity {

    private EditText edtEmailForgetPassword;
    private Button btnGuiMailForgetPassword;
    private TextView tvTaoTaiKhoanForgetPassword;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.forget_password);

        // Ánh xạ view
        edtEmailForgetPassword = findViewById(R.id.edt_email_forget_password);
        btnGuiMailForgetPassword = findViewById(R.id.btn_xac_nhan_gui_mail_forget_password);
        tvTaoTaiKhoanForgetPassword = findViewById(R.id.tv_tao_tai_khoan_forget_password);

        // Firebase
        firebaseAuth = FirebaseAuth.getInstance();

        // Bắt sự kiện điều chỉnh insets (nếu cần)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.layout_forget_password), (v, insets) -> {
            var systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Chuyển sang màn hình đăng ký
        tvTaoTaiKhoanForgetPassword.setOnClickListener(v -> {
            startActivity(new Intent(ForgotPassword.this, Register.class));
        });

        // Gửi email đặt lại mật khẩu
        btnGuiMailForgetPassword.setOnClickListener(v -> {
            String email = edtEmailForgetPassword.getText().toString().trim();

            if (email.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập email!", Toast.LENGTH_SHORT).show();
                return;
            }

            firebaseAuth.sendPasswordResetEmail(email)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Đã gửi email đặt lại mật khẩu! Vui lòng kiểm tra hộp thư.", Toast.LENGTH_LONG).show();
                        finish(); // Quay lại màn hình trước (thường là Login)
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Gửi thất bại: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });
    }
}
