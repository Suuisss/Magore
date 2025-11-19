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

public class ForgotPassword extends AppCompatActivity {

    private EditText edtEmail;
    private Button btnSend;
    private TextView tvLogin;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.forget_password);

        firebaseAuth = FirebaseAuth.getInstance();

        edtEmail = findViewById(R.id.edt_email_forget_password);
        btnSend = findViewById(R.id.btn_xac_nhan_gui_mail_forget_password);
        tvLogin = findViewById(R.id.tv_tao_tai_khoan_forget_password);

        btnSend.setOnClickListener(v -> sendResetEmail());
        tvLogin.setOnClickListener(v -> {
            startActivity(new Intent(ForgotPassword.this, Login.class));
            finish();
        });
    }

    private void sendResetEmail() {
        String email = edtEmail.getText().toString().trim();
        if (email.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập email!", Toast.LENGTH_SHORT).show();
            return;
        }

        firebaseAuth.sendPasswordResetEmail(email)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Đã gửi email đặt lại mật khẩu!", Toast.LENGTH_LONG).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Gửi thất bại: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
    }
}
