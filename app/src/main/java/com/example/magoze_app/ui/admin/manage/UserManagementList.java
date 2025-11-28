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

public class UserManagementList extends AppCompatActivity implements UserAdapter.OnEditClickListener {

    private Toolbar toolbar;
    private EditText etSearch;
    private Button btnSearch;
    private RecyclerView rvUsers;

    private FirebaseFirestore db;
    private UserAdapter adapter;
    private List<User> userList;
    private List<User> originalUserList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.user_management_list);

        toolbar = findViewById(R.id.toolbar);
        etSearch = findViewById(R.id.et_search);
        btnSearch = findViewById(R.id.btn_search);
        rvUsers = findViewById(R.id.rv_users);

        setupToolbar();

        db = FirebaseFirestore.getInstance();
        setupRecyclerView();
        btnSearch.setOnClickListener(v -> filterUsers(etSearch.getText().toString().trim()));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Tải lại danh sách người dùng mỗi khi quay lại màn hình
        loadUsers();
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
        userList = new ArrayList<>();
        originalUserList = new ArrayList<>();
        adapter = new UserAdapter(this, userList, this);
        rvUsers.setLayoutManager(new LinearLayoutManager(this));
        rvUsers.setAdapter(adapter);
    }

    private void loadUsers() {
        db.collection("users").get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                originalUserList.clear();
                for (QueryDocumentSnapshot doc : task.getResult()) {
                    // Sửa ở đây: Đọc thủ công để map đúng trường "fullName"
                    User user = new User();
                    user.setUid(doc.getId());
                    user.setEmail(doc.getString("email"));
                    user.setUsername(doc.getString("fullName")); // Map "fullName" từ DB vào "username" của model
                    originalUserList.add(user);
                }
                // Cập nhật lại danh sách hiển thị với query hiện tại
                filterUsers(etSearch.getText().toString().trim());
            } else {
                Toast.makeText(this, "Lỗi tải danh sách người dùng", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterUsers(String query) {
        userList.clear();
        if (query.isEmpty()) {
            userList.addAll(originalUserList);
        } else {
            String lowerCaseQuery = query.toLowerCase();
            for (User user : originalUserList) {
                // Thêm kiểm tra null để tìm kiếm an toàn hơn
                boolean nameMatches = user.getUsername() != null && user.getUsername().toLowerCase().contains(lowerCaseQuery);
                boolean emailMatches = user.getEmail() != null && user.getEmail().toLowerCase().contains(lowerCaseQuery);

                if (nameMatches || emailMatches) {
                    userList.add(user);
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
