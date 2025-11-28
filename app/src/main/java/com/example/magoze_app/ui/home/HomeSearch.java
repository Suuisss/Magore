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
import com.example.magoze_app.adapter.MangaListAdapter;
import com.example.magoze_app.adapter.OnMangaClickListener;
import com.example.magoze_app.ui.account.AccountUser;
import com.example.magoze_app.ui.cart.Cart;
import com.example.magoze_app.ui.library.PersonalLibrary;
import com.example.magoze_app.ui.story_detail.StoryDetail;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.ismaeldivita.chipnavigation.ChipNavigationBar;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class HomeSearch extends AppCompatActivity {

    private SearchView searchView;
    private RecyclerView rvSearchResults;
    private ChipNavigationBar bottomNavigationView;

    private FirebaseFirestore db;
    private MangaListAdapter adapter;
    
    // Danh sách gốc chứa toàn bộ truyện tải từ Firestore
    private List<Map<String, Object>> originalStoryList;
    // Danh sách hiển thị (kết quả lọc)
    private List<Map<String, Object>> displayStoryList;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home_search);

        db = FirebaseFirestore.getInstance();

        initViews();
        setupNavigation();
        setupSearchListener();
        
        // Tải toàn bộ dữ liệu truyện một lần
        loadAllStories();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bottomNavigationView != null) {
            bottomNavigationView.setItemSelected(R.id.nav_search, true);
        }
    }

    private void initViews() {
        searchView = findViewById(R.id.search_view);
        rvSearchResults = findViewById(R.id.rv_search_results);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        originalStoryList = new ArrayList<>();
        displayStoryList = new ArrayList<>();

        rvSearchResults.setLayoutManager(new LinearLayoutManager(this));
        
        // Sử dụng MangaListAdapter đã có sẵn
        adapter = new MangaListAdapter(this, displayStoryList, new OnMangaClickListener() {
            @Override
            public void onMangaClick(Map<String, Object> mangaData) {
                // Chuyển sang trang chi tiết truyện
                Intent intent = new Intent(HomeSearch.this, StoryDetail.class);
                if (mangaData.get("id") != null) {
                    intent.putExtra("STORY_ID", (String) mangaData.get("id"));
                }
                startActivity(intent);
            }
        });
        
        rvSearchResults.setAdapter(adapter);
    }

    private void loadAllStories() {
        db.collection("story") // Tên collection chuẩn mà bạn đang dùng
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    originalStoryList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Map<String, Object> data = document.getData();
                        data.put("id", document.getId());
                        originalStoryList.add(data);
                    }
                    // Ban đầu hiển thị giới hạn (hoặc rỗng tùy ý)
                    filterStories(""); 
                })
                .addOnFailureListener(e -> {
                    Log.e("HomeSearch", "Lỗi tải truyện: " + e.getMessage());
                    Toast.makeText(this, "Lỗi tải dữ liệu", Toast.LENGTH_SHORT).show();
                });
    }

    private void setupSearchListener() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterStories(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterStories(newText);
                return true;
            }
        });
    }

    private void filterStories(String query) {
        displayStoryList.clear();
        
        if (query.isEmpty()) {
            // Nếu chưa nhập gì, chỉ hiển thị 5 truyện đầu tiên (gợi ý)
            int limit = Math.min(originalStoryList.size(), 5);
            for (int i = 0; i < limit; i++) {
                displayStoryList.add(originalStoryList.get(i));
            }
        } else {
            String lowerCaseQuery = query.toLowerCase().trim();
            
            for (Map<String, Object> story : originalStoryList) {
                String name = (String) story.get("name");
                String author = (String) story.get("author");
                
                // Xử lý thể loại (có thể là List hoặc String)
                String genres = "";
                Object genresObj = story.get("genres");
                if (genresObj instanceof List) {
                    genres = String.join(", ", (List<String>) genresObj);
                } else if (genresObj instanceof String) {
                    genres = (String) genresObj;
                }

                boolean matchName = name != null && name.toLowerCase().contains(lowerCaseQuery);
                boolean matchAuthor = author != null && author.toLowerCase().contains(lowerCaseQuery);
                boolean matchGenre = genres.toLowerCase().contains(lowerCaseQuery);

                if (matchName || matchAuthor || matchGenre) {
                    displayStoryList.add(story);
                }
            }
        }
        
        adapter.notifyDataSetChanged();
    }

    private void setupNavigation() {
        if (bottomNavigationView == null) return;

        bottomNavigationView.setItemSelected(R.id.nav_search, true);

        bottomNavigationView.setOnItemSelectedListener(itemId -> {
            if (itemId == R.id.nav_home) {
                navigateToActivity(Home.class);
            } else if (itemId == R.id.nav_search) {
                // đã ở đây
            } else if (itemId == R.id.nav_store) {
                navigateToActivity(Cart.class);
            } else if (itemId == R.id.nav_favorite) {
                navigateToActivity(PersonalLibrary.class);
            } else if (itemId == R.id.nav_profile) {
                navigateToActivity(AccountUser.class);
            }
        });
    }

    private void navigateToActivity(Class<?> activityClass) {
        Intent intent = new Intent(this, activityClass);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(intent);
        overridePendingTransition(0, 0);
    }
}
