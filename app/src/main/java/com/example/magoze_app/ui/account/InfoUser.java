package com.example.magoze_app.ui.account;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.ui.auth.Login;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class InfoUser extends AppCompatActivity {

    private TextInputEditText etFullname, etEmail, etPhone, etAddress;
    private Button btnSave;
    private ImageView btnBack;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.info_user);

        initFirebase();
        initViews();
        setupListeners();
        loadUserData();
    }

    private void initFirebase() {
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    private void initViews() {
        etFullname = findViewById(R.id.et_fullname_info_user);
        etEmail = findViewById(R.id.et_email_info_user);
        etPhone = findViewById(R.id.et_phone_info_user);
        etAddress = findViewById(R.id.et_address_info_user);
        btnSave = findViewById(R.id.btn_save_info_user);
        btnBack = findViewById(R.id.btn_back_info_user);

        etEmail.setEnabled(false);
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Đang cập nhật...");
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveChanges());
    }

    private void loadUserData() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null || currentUser.getEmail() == null) {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, Login.class));
            finish();
            return;
        }

        DocumentReference userDocRef = db.collection("users").document(currentUser.getEmail());
        userDocRef.get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                etFullname.setText(doc.getString("fullName"));
                etEmail.setText(currentUser.getEmail());
                etPhone.setText(doc.getString("phone"));
                etAddress.setText(doc.getString("address"));
            }
        });
    }

    private void saveChanges() {
        showPasswordConfirmationDialog();
    }

    private void showPasswordConfirmationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Xác nhận thay đổi");
        builder.setMessage("Vui lòng nhập mật khẩu của bạn để tiếp tục.");

        final EditText passwordInput = new EditText(this);
        passwordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        passwordInput.setHint("Mật khẩu");
        builder.setView(passwordInput);

        builder.setPositiveButton("Xác nhận", (dialog, which) -> {
            String password = passwordInput.getText().toString();
            if (password.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập mật khẩu", Toast.LENGTH_SHORT).show();
                return;
            }
            reauthenticateAndProceed(password);
        });
        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void reauthenticateAndProceed(String password) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null || user.getEmail() == null) {
            return;
        }

        AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), password);
        user.reauthenticate(credential)
                .addOnSuccessListener(aVoid -> {
                    updateUserInfo();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(InfoUser.this, "Mật khẩu không chính xác.", Toast.LENGTH_SHORT).show();
                });
    }

    private void updateUserInfo() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null || user.getEmail() == null) return;

        String fullName = etFullname.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String address = etAddress.getText().toString().trim();

        if (fullName.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền họ tên", Toast.LENGTH_SHORT).show();
            return;
        }

        progressDialog.show();

        DocumentReference userDocRef = db.collection("users").document(user.getEmail());

        Map<String, Object> updates = new HashMap<>();
        updates.put("fullName", fullName);
        updates.put("phone", phone);
        updates.put("address", address);

        userDocRef.update(updates)
                .addOnSuccessListener(aVoid -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Lỗi cập nhật thông tin", Toast.LENGTH_SHORT).show();
                });
    }
}
