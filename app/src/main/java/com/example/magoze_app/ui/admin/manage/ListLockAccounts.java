package com.example.magoze_app.ui.admin.manage;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.magoze_app.R;
import com.example.magoze_app.adapter.UserAdapter;
import com.example.magoze_app.model.User;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ListLockAccounts extends AppCompatActivity implements UserAdapter.OnEditClickListener {

    private Toolbar toolbar;
    private RecyclerView rvLockedUsers;

    private FirebaseFirestore db;
    private UserAdapter adapter;
    private List<User> lockedUserList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.list_lock_account);

        toolbar = findViewById(R.id.toolbar);
        rvLockedUsers = findViewById(R.id.rv_locked_users);

        setupToolbar();

        db = FirebaseFirestore.getInstance();
        setupRecyclerView();
        loadLockedUsers();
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
                    if (task.isSuccessful() && task.getResult() != null) {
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
