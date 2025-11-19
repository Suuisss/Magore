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

    public static final String EXTRA_USER_UID = "USER_UID";

    private Toolbar toolbar;
    private EditText etUserName, etEmail, etPhone;
    private CheckBox cbLockAccount;
    private Button btnSave;

    private FirebaseFirestore db;
    private String userUid;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.form_user_edit);

        userUid = getIntent().getStringExtra(EXTRA_USER_UID);
        if (userUid == null || userUid.isEmpty()) {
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
        etPhone = findViewById(R.id.et_phone);
        cbLockAccount = findViewById(R.id.cb_lock_account);
        btnSave = findViewById(R.id.btn_save);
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
        DocumentReference userDocRef = db.collection("users").document(userUid);
        userDocRef.get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        etUserName.setText(doc.getString("username"));
                        etEmail.setText(doc.getString("email"));
                        etPhone.setText(doc.getString("phone"));
                        Boolean isLocked = doc.getBoolean("isLocked");
                        cbLockAccount.setChecked(isLocked != null && isLocked);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi tải thông tin người dùng", Toast.LENGTH_SHORT).show();
                });
    }

    private void saveUserData() {
        String username = etUserName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        boolean isLocked = cbLockAccount.isChecked();

        if (username.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Tên và Email không được để trống", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSave.setEnabled(false);

        DocumentReference userDocRef = db.collection("users").document(userUid);
        Map<String, Object> updatedData = new HashMap<>();
        updatedData.put("username", username);
        updatedData.put("email", email);
        updatedData.put("phone", phone);
        updatedData.put("isLocked", isLocked);

        userDocRef.update(updatedData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Cập nhật thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    btnSave.setEnabled(true);
                });
    }
}
