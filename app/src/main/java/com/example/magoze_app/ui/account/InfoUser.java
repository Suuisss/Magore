package com.example.magoze_app.ui.account;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

public class InfoUser extends AppCompatActivity {

    // Views
    private CircleImageView ivAvatar;
    private TextView tvChangeAvatar;
    private TextInputEditText etFullname, etEmail, etPassword, etPhone, etAddress;
    private Button btnSave;
    private ImageView btnBack;

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FirebaseStorage storage;

    private Uri newImageUri;
    private String existingImageUrl;

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                    newImageUri = result.getData().getData();
                    ivAvatar.setImageURI(newImageUri);
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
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
        storage = FirebaseStorage.getInstance();
    }

    private void initViews() {
        ivAvatar = findViewById(R.id.iv_avatar_info_user);
        tvChangeAvatar = findViewById(R.id.tv_change_avatar_info_user);
        etFullname = findViewById(R.id.et_fullname_info_user);
        etEmail = findViewById(R.id.et_email_info_user);
        etPassword = findViewById(R.id.et_password_info_user);
        etPhone = findViewById(R.id.et_phone_info_user);
        etAddress = findViewById(R.id.et_address_info_user);
        btnSave = findViewById(R.id.btn_save_info_user);
        btnBack = findViewById(R.id.btn_back_info_user);

        etEmail.setEnabled(false);
        etPassword.setEnabled(false);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveChanges());

        View.OnClickListener changeAvatarListener = v -> openImagePicker();
        ivAvatar.setOnClickListener(changeAvatarListener);
        tvChangeAvatar.setOnClickListener(changeAvatarListener);
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    private void loadUserData() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        DocumentReference userDocRef = db.collection("users").document(currentUser.getUid());
        userDocRef.get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                etFullname.setText(doc.getString("fullName"));
                etEmail.setText(currentUser.getEmail());
                etPhone.setText(doc.getString("phone"));
                etAddress.setText(doc.getString("address"));
                etPassword.setText("********");

                existingImageUrl = doc.getString("avatarUrl");
                if (existingImageUrl != null && !existingImageUrl.isEmpty()) {
                    // Bỏ comment để tải ảnh
                    Glide.with(this).load(existingImageUrl).into(ivAvatar);
                }
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Lỗi tải thông tin người dùng", Toast.LENGTH_SHORT).show();
        });
    }

    private void saveChanges() {
        if (newImageUri != null) {
            uploadImageAndSaveChanges();
        } else {
            updateFirestoreData(existingImageUrl);
        }
    }

    private void uploadImageAndSaveChanges() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        btnSave.setEnabled(false);
        Toast.makeText(this, "Đang cập nhật...", Toast.LENGTH_LONG).show();

        StorageReference avatarRef = storage.getReference().child("avatars/" + user.getUid());

        avatarRef.putFile(newImageUri)
                .addOnSuccessListener(taskSnapshot -> avatarRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    updateFirestoreData(uri.toString());
                }))
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi tải ảnh lên", Toast.LENGTH_SHORT).show();
                    btnSave.setEnabled(true);
                });
    }

    private void updateFirestoreData(String avatarUrl) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        String fullName = etFullname.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String address = etAddress.getText().toString().trim();

        if (fullName.isEmpty()) {
            Toast.makeText(this, "Họ tên không được để trống", Toast.LENGTH_SHORT).show();
            btnSave.setEnabled(true);
            return;
        }

        DocumentReference userDocRef = db.collection("users").document(user.getUid());

        Map<String, Object> updates = new HashMap<>();
        updates.put("fullName", fullName);
        updates.put("phone", phone);
        updates.put("address", address);
        updates.put("avatarUrl", avatarUrl);

        userDocRef.update(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi cập nhật thông tin", Toast.LENGTH_SHORT).show();
                    btnSave.setEnabled(true);
                });
    }
}
