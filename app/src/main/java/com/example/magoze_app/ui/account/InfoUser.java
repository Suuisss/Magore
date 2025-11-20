package com.example.magoze_app.ui.account;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;
import com.example.magoze_app.ui.auth.Login;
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

    private CircleImageView ivAvatar;
    private TextInputEditText etFullname, etEmail, etPassword;
    private Button btnSave;
    private ImageView btnBack;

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
                    Glide.with(this).load(newImageUri).into(ivAvatar);
                }
            });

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
        storage = FirebaseStorage.getInstance();
    }

    private void initViews() {
        ivAvatar = findViewById(R.id.iv_avatar_info_user);
        etFullname = findViewById(R.id.et_fullname_info_user);
        etEmail = findViewById(R.id.et_email_info_user);
        etPassword = findViewById(R.id.et_password_info_user);
        btnSave = findViewById(R.id.btn_save_info_user);
        btnBack = findViewById(R.id.btn_back_info_user);

        etEmail.setEnabled(false);
        etPassword.setEnabled(false);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish()); // Quay lại Activity trước
        btnSave.setOnClickListener(v -> saveChanges());

        ivAvatar.setOnClickListener(v -> openImagePicker());
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    private void loadUserData() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, Login.class));
            finish();
            return;
        }

        DocumentReference userDocRef = db.collection("users").document(currentUser.getUid());
        userDocRef.get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                etFullname.setText(doc.getString("fullName"));
                etEmail.setText(currentUser.getEmail());
                etPassword.setText("********");

                existingImageUrl = doc.getString("avatarUrl");
                if (existingImageUrl != null && !existingImageUrl.isEmpty()) {
                    Glide.with(this).load(existingImageUrl).into(ivAvatar);
                }
            }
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

        StorageReference avatarRef = storage.getReference().child("avatars/" + user.getUid());

        avatarRef.putFile(newImageUri)
                .addOnSuccessListener(taskSnapshot -> avatarRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    updateFirestoreData(uri.toString());
                }))
                .addOnFailureListener(e -> Toast.makeText(this, "Lỗi tải ảnh lên", Toast.LENGTH_SHORT).show());
    }

    private void updateFirestoreData(String avatarUrl) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        String fullName = etFullname.getText().toString().trim();

        if (fullName.isEmpty()) {
            Toast.makeText(this, "Họ tên không được để trống", Toast.LENGTH_SHORT).show();
            return;
        }

        DocumentReference userDocRef = db.collection("users").document(user.getUid());

        Map<String, Object> updates = new HashMap<>();
        updates.put("fullName", fullName);
        updates.put("avatarUrl", avatarUrl);

        userDocRef.update(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                    finish(); // Quay lại AccountUserActivity
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Lỗi cập nhật thông tin", Toast.LENGTH_SHORT).show());
    }
}
