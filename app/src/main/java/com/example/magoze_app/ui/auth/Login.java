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

/**
 * Màn hình Đăng nhập (Login)
 * CHỨC NĂNG: Cho phép người dùng đăng nhập vào ứng dụng bằng Email/Mật khẩu
 */
public class Login extends AppCompatActivity {

    // Khai báo các thành phần giao diện
    private Button btnContinueLogin; // Nút đăng nhập
    private EditText edtEmailLogin, edtPasswordLogin; // Ô nhập email, mật khẩu
    private TextView tvForgotPasswordLogin, tvCreateAccountLogin; // Chuyển màn hình
    
    // Khai báo Firebase
    private FirebaseAuth firebaseAuth; // Dùng để xác thực đăng nhập
    private FirebaseFirestore db; // Dùng để kiểm tra trạng thái khóa tài khoản

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login);

        // 1. Khởi tạo Firebase
        firebaseAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // 2. Kiểm tra xem đã đăng nhập chưa
        checkUserSession();

        // 3. Ánh xạ view và bắt sự kiện
        initViews();
        setupClickListeners();
    }

    // ==================== 1. CÁC HÀM KHỞI TẠO & SETUP ====================

    /**
     * Ánh xạ các view từ file giao diện XML sang biến Java
     */
    private void initViews() {
        edtEmailLogin = findViewById(R.id.edt_email_login);
        edtPasswordLogin = findViewById(R.id.edt_password_login);
        btnContinueLogin = findViewById(R.id.btn_continue_login);
        tvForgotPasswordLogin = findViewById(R.id.tv_forgot_password_login);
        tvCreateAccountLogin = findViewById(R.id.tv_create_account_login);
    }

    /**
     * Cài đặt sự kiện Click cho các nút bấm
     */
    private void setupClickListeners() {
        // Bấm nút Đăng nhập -> gọi hàm loginUser()
        btnContinueLogin.setOnClickListener(v -> loginUser());

        // Bấm Quên mật khẩu -> Mở màn hình ForgotPassword
        tvForgotPasswordLogin.setOnClickListener(v ->
                startActivity(new Intent(Login.this, ForgotPassword.class))
        );

        // Bấm Tạo tài khoản -> Mở màn hình Register
        tvCreateAccountLogin.setOnClickListener(v ->
                startActivity(new Intent(Login.this, Register.class))
        );
    }

    // ==================== 2. CÁC HÀM LOGIC XỬ LÝ ====================

    /**
     * Kiểm tra xem người dùng có đang đăng nhập sẵn không.
     * Nếu có -> Chuyển thẳng vào Home, không cần nhập lại pass.
     */
    private void checkUserSession() {
        if (firebaseAuth.getCurrentUser() != null) {
            navigateToHome();
        }
    }

    /**
     * Xử lý logic khi bấm nút "Đăng nhập"
     */
    private void loginUser() {
        // Lấy dữ liệu từ ô nhập
        String email = edtEmailLogin.getText().toString().trim();
        String password = edtPasswordLogin.getText().toString().trim();

        // Kiểm tra rỗng
        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        // Bước 1: Kiểm tra xem tài khoản có bị Admin khóa không
        db.collection("users").document(email).get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DocumentSnapshot document = task.getResult();
                // Nếu tài khoản tồn tại VÀ trường isLocked = true
                if (document != null && document.exists()) {
                    Boolean isLocked = document.getBoolean("isLocked");
                    if (isLocked != null && isLocked) {
                        Toast.makeText(this, "Tài khoản của bạn đã bị khóa.", Toast.LENGTH_LONG).show();
                        return; // Dừng lại, không đăng nhập tiếp
                    }
                }
            }
            
            // Bước 2: Nếu không bị khóa, tiến hành xác thực với Firebase Auth
            proceedWithFirebaseAuth(email, password);
        });
    }

    /**
     * Gửi email/pass lên Google (Firebase Auth) để kiểm tra đúng sai
     */
    private void proceedWithFirebaseAuth(String email, String password) {
        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Đăng nhập thành công -> Vào trang chủ
                        navigateToHome();
                    } else {
                        // Đăng nhập thất bại -> Xử lý lỗi
                        handleLoginError(task.getException());
                    }
                });
    }

    /**
     * Xử lý các lỗi đăng nhập để thông báo cho người dùng
     */
    private void handleLoginError(Exception e) {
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
            // Nếu lỗi là "Không tìm thấy tài khoản" -> Gợi ý đăng ký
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
            // Các lỗi khác (sai mật khẩu, lỗi mạng...)
            Toast.makeText(this, "Email hoặc mật khẩu không chính xác.", Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Chuyển màn hình sang Trang chủ (Home) và đóng màn hình Login lại
     */
    private void navigateToHome() {
        Intent intent = new Intent(Login.this, Home.class);
        // Xóa lịch sử activity cũ để người dùng không bấm Back quay lại Login được
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
