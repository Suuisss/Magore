package com.example.magoze_app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.ui.home.Home;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

// SỬA ĐỔI: Không dùng ViewBinding
public class Login extends AppCompatActivity {

    // Khai báo các biến cho View
    private Button btnContinueLogin;
    private EditText edtEmailLogin;
    private EditText edtPasswordLogin;
    private TextView tvForgotPasswordLogin;
    private TextView tvCreateAccountLogin;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // SỬA ĐỔI: Dùng setContentView với layout ID
        setContentView(R.layout.login);

        // SỬA ĐỔI: Dùng findViewById để ánh xạ views
        initViews();

        firebaseAuth = FirebaseAuth.getInstance();

        checkUserSession();
        setupClickListeners();
    }

    private void initViews() {
        btnContinueLogin = findViewById(R.id.btn_Continue_Login);
        edtEmailLogin = findViewById(R.id.edt_email_login);
        edtPasswordLogin = findViewById(R.id.edt_password_login);
        tvForgotPasswordLogin = findViewById(R.id.tv_forgotPassword_Login);
        tvCreateAccountLogin = findViewById(R.id.tv_CreateAccount_Login);
    }

    private void checkUserSession() {
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser != null) {
            navigateToHomeScreen(currentUser);
        }
    }

    private void setupClickListeners() {
        // SỬA ĐỔI: Dùng các biến đã ánh xạ
        tvCreateAccountLogin.setOnClickListener(v -> {
            startActivity(new Intent(Login.this, Register.class));
        });

        tvForgotPasswordLogin.setOnClickListener(v -> {
            startActivity(new Intent(Login.this, ForgotPassword.class));
        });

        btnContinueLogin.setOnClickListener(v -> {
            loginUser();
        });
    }

    private void loginUser() {
        // SỬA ĐỔI: Dùng các biến đã ánh xạ
        String email = edtEmailLogin.getText().toString().trim();
        String password = edtPasswordLogin.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Đăng nhập thành công.", Toast.LENGTH_SHORT).show();
                        navigateToHomeScreen(task.getResult().getUser());
                    } else {
                        Toast.makeText(this, "Đăng nhập thất bại: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void navigateToHomeScreen(FirebaseUser user) {
        String email = user.getEmail();
        String adminEmail = "admin@magoze.com";

        Intent intent;
        if (email != null && email.equalsIgnoreCase(adminEmail)) {
            intent = new Intent(Login.this, Home.class);
        } else {
            intent = new Intent(Login.this, Home.class);
        }

        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
