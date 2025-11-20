package com.example.magoze_app.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.magoze_app.R;
import com.example.magoze_app.ui.account.AccountUser;
import com.example.magoze_app.ui.admin.manage.AccountAdmin;
import com.example.magoze_app.ui.auth.Login;
import com.example.magoze_app.ui.library.PersonalLibrary;
import com.example.magoze_app.ui.order.Order;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class HomeSearch extends AppCompatActivity {

    // Views
    private SearchView searchView;
    private RecyclerView rvSearchResults;
    private BottomNavigationView bottomNavigationView;
    private SearchAdapter searchAdapter;

    // Firebase
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    // Data
    private List<Map<String, Object>> allStories = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home_search);

        initFirebase();
        initViews();
        setupNavigation();
        setupRecyclerView();
        setupSearch();
        loadAllStories();
    }

    private void initFirebase() {
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
    }

    private void initViews() {
        searchView = findViewById(R.id.search_view);
        rvSearchResults = findViewById(R.id.rv_search_results);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
    }

    private void setupRecyclerView() {
        rvSearchResults.setLayoutManager(new LinearLayoutManager(this));
        searchAdapter = new SearchAdapter(this, new ArrayList<>());
        rvSearchResults.setAdapter(searchAdapter);
    }

    private void loadAllStories() {
        // Tải toàn bộ danh sách truyện một lần để tìm kiếm nhanh hơn ở phía client
        db.collection("stories").get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    allStories.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Map<String, Object> data = document.getData();
                        data.put("id", document.getId());
                        allStories.add(data);
                    }
                    // Ban đầu có thể hiển thị danh sách trống hoặc gợi ý
                })
                .addOnFailureListener(e -> {
                    Log.e("HomeSearch", "Lỗi tải danh sách truyện: " + e.getMessage());
                    Toast.makeText(this, "Không thể tải dữ liệu tìm kiếm", Toast.LENGTH_SHORT).show();
                });
    }

    private void setupSearch() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                performSearch(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                performSearch(newText);
                return true;
            }
        });
    }

    private void performSearch(String query) {
        if (query == null || query.isEmpty()) {
            searchAdapter.updateList(new ArrayList<>()); // Xóa kết quả nếu ô tìm kiếm trống
            return;
        }

        List<Map<String, Object>> filteredList = new ArrayList<>();
        String lowerCaseQuery = query.toLowerCase().trim();

        for (Map<String, Object> story : allStories) {
            String name = (String) story.get("name");
            String author = (String) story.get("author");

            boolean matchName = name != null && name.toLowerCase().contains(lowerCaseQuery);
            boolean matchAuthor = author != null && author.toLowerCase().contains(lowerCaseQuery);

            if (matchName || matchAuthor) {
                filteredList.add(story);
            }
        }

        searchAdapter.updateList(filteredList);
    }

    private void setupNavigation() {
        if (bottomNavigationView == null) return;

        bottomNavigationView.setSelectedItemId(R.id.nav_search);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                navigateToActivity(Home.class);
                return true;
            } else if (itemId == R.id.nav_search) {
                return true;
            } else if (itemId == R.id.nav_store) {
                navigateToActivity(Order.class);
                return true;
            } else if (itemId == R.id.nav_favorite) {
                navigateToActivity(PersonalLibrary.class);
                return true;
            } else if (itemId == R.id.nav_profile) {
                navigateToProfile();
                return true;
            }
            return false;
        });
    }

    private void navigateToProfile() {
        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Vui lòng đăng nhập trước", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, Login.class));
            return;
        }

        db.collection("users").document(mAuth.getCurrentUser().getUid()).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists() && "admin".equals(documentSnapshot.getString("role"))) {
                        navigateToActivity(AccountAdmin.class);
                    } else {
                        navigateToActivity(AccountUser.class);
                    }
                })
                .addOnFailureListener(e -> {
                    navigateToActivity(AccountUser.class);
                });
    }

    private void navigateToActivity(Class<?> activityClass) {
        Intent intent = new Intent(this, activityClass);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(intent);
        overridePendingTransition(0, 0);
    }
}
