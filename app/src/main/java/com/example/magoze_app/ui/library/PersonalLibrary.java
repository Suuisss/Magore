package com.example.magoze_app.ui.library;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.magoze_app.R;
import com.example.magoze_app.adapter.LibraryStoryAdapter;
import com.example.magoze_app.ui.account.AccountUser;
import com.example.magoze_app.ui.cart.Cart;
import com.example.magoze_app.ui.home.Home;
import com.example.magoze_app.ui.home.HomeSearch;
import com.example.magoze_app.ui.story_detail.ChapterDetail;
import com.example.magoze_app.ui.story_detail.StoryDetail;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldPath;
import com.google.firebase.firestore.FirebaseFirestore;
import com.ismaeldivita.chipnavigation.ChipNavigationBar;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PersonalLibrary extends AppCompatActivity {

    private Toolbar toolbar;
    private TabLayout tabLayout;
    private RecyclerView rvFavorites, rvHistory;
    private TextView tvEmptyMessage;
    private ChipNavigationBar bottomNavigationView;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private LibraryStoryAdapter favoritesAdapter;
    private LibraryStoryAdapter historyAdapter;

    private List<Map<String, Object>> favoritesList;
    private List<Map<String, Object>> historyList;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.personal_library);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initViews();
        setupToolbar();
        setupRecyclerViews();
        setupBottomNavigation();
        setupTabLayout();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (tabLayout != null) {
            loadDataForTab(tabLayout.getSelectedTabPosition());
        }
        if (bottomNavigationView != null) {
            bottomNavigationView.setItemSelected(R.id.nav_favorite, true);
        }
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tabLayout = findViewById(R.id.tab_layout);
        rvFavorites = findViewById(R.id.rv_favorites);
        rvHistory = findViewById(R.id.rv_history);
        tvEmptyMessage = findViewById(R.id.tv_empty_message);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
    }

    private void setupRecyclerViews() {
        favoritesList = new ArrayList<>();
        favoritesAdapter = new LibraryStoryAdapter(this, favoritesList, this::navigateToStoryDetail);
        rvFavorites.setLayoutManager(new GridLayoutManager(this, 3));
        rvFavorites.setAdapter(favoritesAdapter);

        historyList = new ArrayList<>();
        historyAdapter = new LibraryStoryAdapter(this, historyList, this::navigateToHistoryItem);
        rvHistory.setLayoutManager(new GridLayoutManager(this, 3));
        rvHistory.setAdapter(historyAdapter);
    }

    private void setupTabLayout() {
        updateListView(tabLayout.getSelectedTabPosition());
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                updateListView(tab.getPosition());
                loadDataForTab(tab.getPosition());
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void updateListView(int position) {
        rvHistory.setVisibility(position == 0 ? View.VISIBLE : View.GONE);
        rvFavorites.setVisibility(position == 1 ? View.VISIBLE : View.GONE);
        tvEmptyMessage.setVisibility(View.GONE);
    }

    private void loadDataForTab(int position) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null || currentUser.getEmail() == null) {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show();
            handleEmptyState(new ArrayList<>(), position);
            return;
        }
        String userEmail = currentUser.getEmail();

        switch (position) {
            case 0:
                loadHistoryStories(userEmail);
                break;
            case 1:
                loadFavoriteStories(userEmail);
                break;
        }
    }

    private void loadFavoriteStories(String userEmail) {
        db.collection("users").document(userEmail).collection("library")
                .whereEqualTo("isFavorite", true)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Map<String, Object>> stories = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Map<String, Object> data = doc.getData();
                        if(data != null) {
                            data.put("id", doc.getId());
                            if (data.get("storyName") != null) {
                                data.put("name", data.get("storyName"));
                            }
                            stories.add(data);
                        }
                    }
                    handleEmptyState(stories, 1);
                });
    }

    private void loadHistoryStories(String userEmail) {
        db.collection("users").document(userEmail).collection("library")
                .whereEqualTo("type", "digital_purchase")
                .get()
                .addOnSuccessListener(purchaseSnapshots -> {
                    if (purchaseSnapshots.isEmpty()) {
                        handleEmptyState(new ArrayList<>(), 0); return;
                    }
                    Set<String> storyIds = new HashSet<>();
                    for(DocumentSnapshot doc : purchaseSnapshots.getDocuments()){
                        storyIds.add(doc.getString("storyId"));
                    }
                    if (storyIds.isEmpty()) {
                        handleEmptyState(new ArrayList<>(), 0);
                        return;
                    }
                    db.collection("story").whereIn(FieldPath.documentId(), new ArrayList<>(storyIds))
                            .get()
                            .addOnSuccessListener(storySnapshots -> {
                                List<Map<String, Object>> stories = new ArrayList<>();
                                for (DocumentSnapshot doc : storySnapshots) {
                                    Map<String, Object> data = doc.getData();
                                    if(data != null){
                                        data.put("id", doc.getId()); stories.add(data);
                                    }
                                }
                                handleEmptyState(stories, 0);
                            });
                });
    }

    private void handleEmptyState(List<Map<String, Object>> list, int position) {
        RecyclerView currentRv;
        List<Map<String, Object>> currentList;
        LibraryStoryAdapter currentAdapter;

        if (position == 0) { // History
            currentRv = rvHistory;
            currentList = historyList;
            currentAdapter = historyAdapter;
        } else { // Favorites
            currentRv = rvFavorites;
            currentList = favoritesList;
            currentAdapter = favoritesAdapter;
        }

        currentList.clear();
        currentList.addAll(list);
        currentAdapter.notifyDataSetChanged();

        if (currentList.isEmpty()) {
            tvEmptyMessage.setVisibility(View.VISIBLE);
            currentRv.setVisibility(View.GONE);
            tvEmptyMessage.setText("Chưa có mục nào trong danh sách này.");
        } else {
            tvEmptyMessage.setVisibility(View.GONE);
            currentRv.setVisibility(View.VISIBLE);
        }
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setItemSelected(R.id.nav_favorite, true);

        bottomNavigationView.setOnItemSelectedListener(itemId -> {
            if (itemId == R.id.nav_home) {
                navigateTo(Home.class);
            } else if (itemId == R.id.nav_search) {
                navigateTo(HomeSearch.class);
            } else if (itemId == R.id.nav_store) {
                navigateTo(Cart.class);
            } else if (itemId == R.id.nav_favorite) {
                // Current
            } else if (itemId == R.id.nav_profile) {
                navigateTo(AccountUser.class);
            }
        });
    }

    private void navigateToStoryDetail(String storyId) {
        Intent intent = new Intent(this, StoryDetail.class);
        intent.putExtra("STORY_ID", storyId);
        startActivity(intent);
    }

    private void navigateToHistoryItem(String storyId) {
        Map<String, Object> foundItem = null;
        for (Map<String, Object> item : historyList) {
            if (storyId.equals(item.get("id"))) {
                foundItem = item;
                break;
            }
        }
        if (foundItem != null && foundItem.get("lastReadChapterId") != null) {
            Intent intent = new Intent(this, ChapterDetail.class);
            intent.putExtra("STORY_ID", storyId);
            intent.putExtra("CHAPTER_ID", (String) foundItem.get("lastReadChapterId"));
            startActivity(intent);
        } else {
            navigateToStoryDetail(storyId);
        }
    }

    private void navigateTo(Class<?> activityClass) {
        Intent intent = new Intent(this, activityClass);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(intent);
        overridePendingTransition(0, 0);
    }
}