package com.example.magoze_app.ui.admin.manage;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.ui.admin.story.PostNewStory;
import com.example.magoze_app.ui.auth.Login;
import com.example.magoze_app.ui.home.Home;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class AdminAccountMangaManage extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.admin_account_manga_manage);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // KIỂM TRA QUYỀN ADMIN
        checkAdminStatus();

        findViewById(R.id.ll_upload_admin_account_manga_manage).setOnClickListener(v -> {
            startActivity(new Intent(this, PostNewStory.class));
        });

        // TODO: Thêm listener cho các nút khác
    }

    private void checkAdminStatus() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            redirectToLogin();
            return;
        }

        db.collection("users").document(currentUser.getUid()).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                Boolean isAdmin = documentSnapshot.getBoolean("isAdmin");
                if (isAdmin == null || !isAdmin) {
                    redirectToHome();
                }
            } else {
                redirectToHome();
            }
        }).addOnFailureListener(e -> redirectToHome());
    }

    private void redirectToLogin() {
        Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, Login.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void redirectToHome() {
        Toast.makeText(this, "Bạn không có quyền truy cập trang này", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, Home.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
