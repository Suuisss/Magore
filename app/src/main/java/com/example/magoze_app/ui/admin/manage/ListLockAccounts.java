package com.example.magoze_app.ui.admin.manage;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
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
    private EditText etSearch;
    private Button btnSearch;

    private FirebaseFirestore db;
    private UserAdapter adapter;
    private List<User> lockedUserList;
    private List<User> originalLockedUserList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.list_lock_account);

        toolbar = findViewById(R.id.toolbar);
        rvLockedUsers = findViewById(R.id.rv_locked_users);
        etSearch = findViewById(R.id.et_search);
        btnSearch = findViewById(R.id.btn_search);

        setupToolbar();
        db = FirebaseFirestore.getInstance();
        setupRecyclerView();

        btnSearch.setOnClickListener(v -> filterLockedUsers(etSearch.getText().toString().trim()));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Tải lại danh sách mỗi khi quay lại màn hình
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
        originalLockedUserList = new ArrayList<>();
        adapter = new UserAdapter(this, lockedUserList, this);
        rvLockedUsers.setLayoutManager(new LinearLayoutManager(this));
        rvLockedUsers.setAdapter(adapter);
    }

    private void loadLockedUsers() {
        db.collection("locked_users")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        originalLockedUserList.clear();
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            // Sửa ở đây: Đọc thủ công để đảm bảo map đúng trường
                            User user = new User();
                            user.setUid(doc.getId()); // doc.getId() chính là email
                            user.setEmail(doc.getString("email"));
                            user.setUsername(doc.getString("fullName")); // Map "fullName" từ DB vào "username" của model
                            originalLockedUserList.add(user);
                        }
                        // Cập nhật lại danh sách hiển thị
                        filterLockedUsers(etSearch.getText().toString().trim());
                    } else {
                        Toast.makeText(this, "Lỗi tải danh sách tài khoản bị khóa", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void filterLockedUsers(String query) {
        lockedUserList.clear();
        if (query.isEmpty()) {
            lockedUserList.addAll(originalLockedUserList);
        } else {
            String lowerCaseQuery = query.toLowerCase();
            for (User user : originalLockedUserList) {
                // Thêm kiểm tra null để tìm kiếm an toàn hơn
                boolean nameMatches = user.getUsername() != null && user.getUsername().toLowerCase().contains(lowerCaseQuery);
                boolean emailMatches = user.getEmail() != null && user.getEmail().toLowerCase().contains(lowerCaseQuery);

                if (nameMatches || emailMatches) {
                    lockedUserList.add(user);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onEditClick(User user) {
        Intent intent = new Intent(this, FormUserEdit.class);
        // Chuyển đi docId (chính là email)
        intent.putExtra(FormUserEdit.EXTRA_USER_UID, user.getUid());
        startActivity(intent);
    }
}
