package com.example.magoze_app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.ui.home.Home;
import com.google.firebase.auth.FirebaseAuth;

public class Login extends AppCompatActivity {

    private Button btnContinueLogin;
    private EditText edtEmailLogin, edtPasswordLogin;
    private TextView tvForgotPasswordLogin, tvCreateAccountLogin;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login);

        firebaseAuth = FirebaseAuth.getInstance();

        // Chuyển người dùng đã đăng nhập đến màn hình chính
        checkUserSession();

        initViews();
        setupClickListeners();
    }

    private void checkUserSession() {
        if (firebaseAuth.getCurrentUser() != null) {
            navigateToHome();
        }
    }

    private void initViews() {
        edtEmailLogin = findViewById(R.id.edt_email_login);
        edtPasswordLogin = findViewById(R.id.edt_password_login);
        btnContinueLogin = findViewById(R.id.btn_continue_login);
        tvForgotPasswordLogin = findViewById(R.id.tv_forgot_password_login);
        tvCreateAccountLogin = findViewById(R.id.tv_create_account_login);
    }

    private void setupClickListeners() {
        btnContinueLogin.setOnClickListener(v -> loginUser());
        tvForgotPasswordLogin.setOnClickListener(v ->
                startActivity(new Intent(Login.this, ForgotPassword.class))
        );
        tvCreateAccountLogin.setOnClickListener(v ->
                startActivity(new Intent(Login.this, Register.class))
        );
    }

    private void loginUser() {
        String email = edtEmailLogin.getText().toString().trim();
        String password = edtPasswordLogin.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        navigateToHome();
                    } else {
                        Exception e = task.getException();
                        if (e != null) e.printStackTrace();
                        Toast.makeText(this,
                                "Đăng nhập thất bại: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void navigateToHome() {
        Intent intent = new Intent(Login.this, Home.class);
        // Xóa tất cả các activity trước đó khỏi ngăn xếp
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
