package com.example.magoze_app.ui.admin.manage;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.magoze_app.R;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class FormUserEdit extends AppCompatActivity {

    // Tên biến này có thể gây hiểu nhầm, nó thực chất là document ID (email)
    public static final String EXTRA_USER_UID = "USER_UID";

    private Toolbar toolbar;
    private EditText etUserName, etEmail;
    private CheckBox cbLockAccount;
    private Button btnSave;

    private FirebaseFirestore db;
    private String userDocId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.form_user_edit);

        userDocId = getIntent().getStringExtra(EXTRA_USER_UID);
        if (userDocId == null || userDocId.isEmpty()) {
            Toast.makeText(this, "Lỗi: Không tìm thấy người dùng", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupToolbar();
        db = FirebaseFirestore.getInstance();
        loadUserData();

        btnSave.setOnClickListener(v -> saveUserData());
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        etUserName = findViewById(R.id.et_user_name);
        etEmail = findViewById(R.id.et_email);
        cbLockAccount = findViewById(R.id.cb_lock_account);
        btnSave = findViewById(R.id.btn_save);

        // Không cho phép sửa email vì nó là khóa chính
        etEmail.setEnabled(false);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void loadUserData() {
        DocumentReference userDocRef = db.collection("users").document(userDocId);
        userDocRef.get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        etUserName.setText(doc.getString("fullName")); // Sửa thành fullName cho nhất quán
                        etEmail.setText(doc.getString("email"));
                        Boolean isLocked = doc.getBoolean("isLocked");
                        cbLockAccount.setChecked(isLocked != null && isLocked);
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Lỗi tải thông tin người dùng", Toast.LENGTH_SHORT).show());
    }

    private void saveUserData() {
        String username = etUserName.getText().toString().trim();
        // Không lấy email từ EditText nữa vì không cho sửa
        boolean isLocked = cbLockAccount.isChecked();

        if (username.isEmpty()) {
            Toast.makeText(this, "Tên không được để trống", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSave.setEnabled(false);

        DocumentReference userDocRef = db.collection("users").document(userDocId);
        Map<String, Object> updatedData = new HashMap<>();
        updatedData.put("fullName", username); // Sửa thành fullName
        // Không cập nhật email
        updatedData.put("isLocked", isLocked);

        userDocRef.update(updatedData)
                .addOnSuccessListener(aVoid -> {
                    DocumentReference lockedUserRef = db.collection("locked_users").document(userDocId);
                    if (isLocked) {
                        Map<String, Object> lockData = new HashMap<>();
                        lockData.put("fullName", username);
                        lockData.put("email", userDocId); // email chính là document ID
                        lockedUserRef.set(lockData)
                                .addOnSuccessListener(aVoid1 -> {
                                    Toast.makeText(this, "Cập nhật và khoá tài khoản thành công!", Toast.LENGTH_SHORT).show();
                                    finish();
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(this, "Cập nhật thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                    btnSave.setEnabled(true);
                                });
                    } else {
                        lockedUserRef.delete()
                                .addOnSuccessListener(aVoid1 -> {
                                    Toast.makeText(this, "Cập nhật thông tin thành công!", Toast.LENGTH_SHORT).show();
                                    finish();
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(this, "Cập nhật thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                    btnSave.setEnabled(true);
                                });
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Cập nhật thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    btnSave.setEnabled(true);
                });
    }
}
