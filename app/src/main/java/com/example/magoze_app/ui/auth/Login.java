package com.example.magoze_app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.ui.home.Home;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class Login extends AppCompatActivity {

    private Button btnContinueLogin;
    private EditText edtEmailLogin, edtPasswordLogin;
    private TextView tvForgotPasswordLogin, tvCreateAccountLogin;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login);

        firebaseAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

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

        // Check if account is locked
        db.collection("users").document(email).get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DocumentSnapshot document = task.getResult();
                if (document != null && document.exists()) {
                    Boolean isLocked = document.getBoolean("isLocked");
                    if (isLocked != null && isLocked) {
                        Toast.makeText(this, "Tài khoản của bạn đã bị khóa.", Toast.LENGTH_LONG).show();
                        return; // Stop login process
                    }
                }
            }
            // If user doc doesn't exist, or is not locked, or if task failed, proceed to try auth.
            // Firebase Auth will handle user-not-found error.
            proceedWithFirebaseAuth(email, password);
        });
    }

    private void proceedWithFirebaseAuth(String email, String password) {
        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        navigateToHome();
                    } else {
                        Exception e = task.getException();
                        boolean userNotFound = false;

                        if (e instanceof FirebaseAuthInvalidUserException) {
                            userNotFound = true;
                        } else if (e instanceof FirebaseAuthException) {
                            String errorCode = ((FirebaseAuthException) e).getErrorCode();
                            if ("ERROR_USER_NOT_FOUND".equals(errorCode)) {
                                userNotFound = true;
                            }
                        }

                        if (userNotFound) {
                            new AlertDialog.Builder(this)
                                    .setTitle("Tài khoản không tồn tại")
                                    .setMessage("Bạn có muốn tạo tài khoản mới với email này không?")
                                    .setPositiveButton("Đăng ký", (dialog, which) -> {
                                        Intent intent = new Intent(Login.this, Register.class);
                                        startActivity(intent);
                                    })
                                    .setNegativeButton("Hủy", null)
                                    .show();
                        } else {
                            // Các lỗi khác (sai mật khẩu, mạng yếu, ...)
                            Toast.makeText(this, "Email hoặc mật khẩu không chính xác.", Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void navigateToHome() {
        Intent intent = new Intent(Login.this, Home.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
