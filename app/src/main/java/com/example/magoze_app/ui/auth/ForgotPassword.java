package com.example.magoze_app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class ForgotPassword extends AppCompatActivity {

    private EditText edtEmail;
    private Button btnSend;
    private TextView tvLogin;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.forget_password);

        firebaseAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        edtEmail = findViewById(R.id.edt_email_forget_password);
        btnSend = findViewById(R.id.btn_xac_nhan_gui_mail_forget_password);
        tvLogin = findViewById(R.id.tv_tao_tai_khoan_forget_password);

        btnSend.setOnClickListener(v -> sendResetEmail());
        tvLogin.setOnClickListener(v -> {
            startActivity(new Intent(ForgotPassword.this, Register.class));
            finish();
        });
    }

    private void sendResetEmail() {
        String email = edtEmail.getText().toString().trim();
        if (email.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập email!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Bước 1: Kiểm tra xem tài khoản có tồn tại trong Firestore không
        db.collection("users").document(email).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Bước 2: Nếu tồn tại, gửi email reset
                        firebaseAuth.sendPasswordResetEmail(email)
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(this, "Đã gửi email đặt lại mật khẩu!", Toast.LENGTH_LONG).show();
                                    finish();
                                })
                                .addOnFailureListener(e ->
                                        Toast.makeText(this, "Gửi thất bại: " + e.getMessage(), Toast.LENGTH_LONG).show()
                                );
                    } else {
                        // Nếu không tồn tại, báo lỗi
                        Toast.makeText(this, "Tài khoản không tồn tại.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi kiểm tra email: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
