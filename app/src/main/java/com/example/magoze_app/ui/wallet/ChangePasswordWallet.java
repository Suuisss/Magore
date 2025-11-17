package com.example.magoze_app.ui.wallet;

import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

// SỬA ĐỔI: Chuyển từ Fragment sang AppCompatActivity
public class ChangePasswordWallet extends AppCompatActivity {

    private EditText etOldPassword, etNewPassword, etConfirmNewPassword;
    private ImageView ivToggleOldPassword, ivToggleNewPassword, ivToggleConfirmNewPassword;
    private Button btnConfirm;
    private ImageView btnBack;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.change_password_wallet);

        // Khởi tạo views
        etOldPassword = findViewById(R.id.et_old_password_change_password_wallet);
        etNewPassword = findViewById(R.id.et_new_password_change_password_wallet);
        etConfirmNewPassword = findViewById(R.id.et_confirm_new_password_change_password_wallet);
        ivToggleOldPassword = findViewById(R.id.iv_toggle_old_password_change_password_wallet);
        ivToggleNewPassword = findViewById(R.id.iv_toggle_new_password_change_password_wallet);
        ivToggleConfirmNewPassword = findViewById(R.id.iv_toggle_confirm_new_password_change_password_wallet);
        btnConfirm = findViewById(R.id.btn_confirm_change_password_wallet);
        btnBack = findViewById(R.id.btn_back_change_password_wallet);

        mAuth = FirebaseAuth.getInstance();

        // Thiết lập sự kiện
        btnBack.setOnClickListener(v -> finish()); // SỬA ĐỔI: Dùng finish() để quay lại

        setupPasswordToggle(etOldPassword, ivToggleOldPassword);
        setupPasswordToggle(etNewPassword, ivToggleNewPassword);
        setupPasswordToggle(etConfirmNewPassword, ivToggleConfirmNewPassword);

        btnConfirm.setOnClickListener(v -> changePassword());
    }

    private void setupPasswordToggle(final EditText editText, final ImageView imageView) {
        imageView.setOnClickListener(v -> {
            if (editText.getInputType() == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD)) {
                editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                imageView.setImageResource(R.drawable.ic_visibility);
            } else {
                editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                imageView.setImageResource(R.drawable.ic_visibility_off);
            }
            editText.setSelection(editText.length());
        });
    }

    private void changePassword() {
        String oldPassword = etOldPassword.getText().toString().trim();
        String newPassword = etNewPassword.getText().toString().trim();
        String confirmNewPassword = etConfirmNewPassword.getText().toString().trim();

        if (oldPassword.isEmpty() || newPassword.isEmpty() || confirmNewPassword.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        if (newPassword.length() < 6) {
            Toast.makeText(this, "Mật khẩu mới phải có ít nhất 6 ký tự", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPassword.equals(confirmNewPassword)) {
            Toast.makeText(this, "Mật khẩu mới không khớp", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null || user.getEmail() == null) {
            Toast.makeText(this, "Không thể xác thực người dùng", Toast.LENGTH_SHORT).show();
            return;
        }

        AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), oldPassword);
        user.reauthenticate(credential).addOnCompleteListener(reauthTask -> {
            if (reauthTask.isSuccessful()) {
                user.updatePassword(newPassword).addOnCompleteListener(updateTask -> {
                    if (updateTask.isSuccessful()) {
                        Toast.makeText(this, "Đổi mật khẩu thành công", Toast.LENGTH_SHORT).show();
                        finish(); // SỬA ĐỔI: Dùng finish() để quay lại
                    } else {
                        Toast.makeText(this, "Lỗi: " + updateTask.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                Toast.makeText(this, "Mật khẩu cũ không chính xác", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
