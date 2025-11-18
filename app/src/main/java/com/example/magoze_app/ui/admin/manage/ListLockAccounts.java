package com.example.magoze_app.ui.admin.manage;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.RecyclerView;

import com.example.magoze_app.R;
import com.example.magoze_app.model.User;
import com.example.magoze_app.ui.auth.Login;
import com.example.magoze_app.ui.home.Home;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ListLockAccounts extends AppCompatActivity implements UserAdapter.OnEditClickListener {

    // Views
    private Toolbar toolbar;
    private RecyclerView rvLockedUsers;

    // Firebase & Data
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private UserAdapter adapter;
    private List<User> lockedUserList;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.list_lock_account);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // KIỂM TRA QUYỀN ADMIN
        checkAdminStatus();

        initViews();
        setupToolbar();
        setupRecyclerView();
        loadLockedUsers();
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

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        rvLockedUsers = findViewById(R.id.rv_locked_users);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        lockedUserList = new ArrayList<>();
        adapter = new UserAdapter(this, lockedUserList, this);
        rvLockedUsers.setLayoutManager(new LinearLayoutManager(this));
        rvLockedUsers.setAdapter(adapter);
    }

    private void loadLockedUsers() {
        db.collection("users").whereEqualTo("isLocked", true)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        lockedUserList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            User user = document.toObject(User.class);
                            user.setUid(document.getId());
                            lockedUserList.add(user);
                        }
                        adapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(this, "Lỗi tải danh sách tài khoản bị khóa", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onEditClick(User user) {
        Intent intent = new Intent(this, FormUserEdit.class);
        intent.putExtra("USER_UID", user.getUid());
        startActivity(intent);
    }
}
