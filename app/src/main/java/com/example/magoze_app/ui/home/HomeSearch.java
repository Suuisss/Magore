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

/**
 * Màn hình Tìm kiếm (HomeSearch)
 * CHỨC NĂNG: Tìm truyện theo tên, tác giả hoặc thể loại.
 * CÁCH HOẠT ĐỘNG: Tải toàn bộ danh sách về (Client-side search) rồi lọc để tăng tốc độ tìm kiếm nhiều tiêu chí.
 */
public class HomeSearch extends AppCompatActivity {

    // Thành phần giao diện
    private SearchView searchView; // Thanh nhập từ khóa tìm kiếm
    private RecyclerView rvSearchResults; // Danh sách hiển thị kết quả
    private ChipNavigationBar bottomNavigationView; // Thanh điều hướng dưới đáy

    // Firebase & Data
    private FirebaseFirestore db; // Database
    private MangaListAdapter adapter; // Bộ chuyển đổi dữ liệu lên danh sách
    
    // Danh sách gốc chứa toàn bộ truyện tải từ Firestore (Dữ liệu thô)
    private List<Map<String, Object>> originalStoryList;
    // Danh sách hiển thị (Kết quả sau khi lọc)
    private List<Map<String, Object>> displayStoryList;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home_search);

        db = FirebaseFirestore.getInstance();

        initViews();
        setupNavigation();
        setupSearchListener();
        
        // Tự động tải dữ liệu ngay khi mở màn hình
        loadAllStories();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Đảm bảo icon Search sáng lên khi quay lại trang này
        if (bottomNavigationView != null) {
            bottomNavigationView.setItemSelected(R.id.nav_search, true);
        }
    }

    // ==================== 1. KHỞI TẠO GIAO DIỆN ====================

    private void initViews() {
        searchView = findViewById(R.id.search_view);
        rvSearchResults = findViewById(R.id.rv_search_results);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Khởi tạo 2 danh sách rỗng
        originalStoryList = new ArrayList<>();
        displayStoryList = new ArrayList<>();

        // Cài đặt RecyclerView
        rvSearchResults.setLayoutManager(new LinearLayoutManager(this));
        
        // Cài đặt Adapter và xử lý sự kiện khi bấm vào một truyện
        adapter = new MangaListAdapter(this, displayStoryList, new OnMangaClickListener() {
            @Override
            public void onMangaClick(Map<String, Object> mangaData) {
                // Chuyển sang trang chi tiết truyện (StoryDetail)
                Intent intent = new Intent(HomeSearch.this, StoryDetail.class);
                if (mangaData.get("id") != null) {
                    intent.putExtra("STORY_ID", (String) mangaData.get("id"));
                }
                startActivity(intent);
            }
        });
        
        rvSearchResults.setAdapter(adapter);
    }

    // ==================== 2. TẢI DỮ LIỆU TỪ FIREBASE ====================

    /**
     * Tải toàn bộ truyện từ Firebase về list gốc (originalStoryList).
     * Đây là kỹ thuật Client-side Search: Tải 1 lần, lọc nhiều lần.
     */
    private void loadAllStories() {
        db.collection("story") 
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    originalStoryList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Map<String, Object> data = document.getData();
                        data.put("id", document.getId()); // Lưu lại ID để dùng khi click
                        originalStoryList.add(data);
                    }
                    // Mặc định ban đầu hiển thị list rỗng (hoặc vài truyện gợi ý)
                    filterStories(""); 
                })
                .addOnFailureListener(e -> {
                    Log.e("HomeSearch", "Lỗi tải truyện: " + e.getMessage());
                    Toast.makeText(this, "Lỗi tải dữ liệu", Toast.LENGTH_SHORT).show();
                });
    }

    // ==================== 3. XỬ LÝ TÌM KIẾM (LỌC DỮ LIỆU) ====================

    /**
     * Lắng nghe sự kiện khi người dùng gõ chữ vào ô tìm kiếm
     */
    private void setupSearchListener() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterStories(query); // Lọc khi nhấn Enter
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterStories(newText); // Lọc ngay khi gõ từng chữ
                return true;
            }
        });
    }

    /**
     * Hàm lọc cốt lõi: So sánh từ khóa nhập vào với Tên/Tác giả/Thể loại
     * @param query Từ khóa người dùng nhập
     */
    private void filterStories(String query) {
        displayStoryList.clear(); // Xóa kết quả cũ
        
        if (query.isEmpty()) {
            // Nếu chưa nhập gì, hiển thị 5 truyện đầu tiên làm gợi ý
            int limit = Math.min(originalStoryList.size(), 5);
            for (int i = 0; i < limit; i++) {
                displayStoryList.add(originalStoryList.get(i));
            }
        } else {
            // Chuyển từ khóa về chữ thường để so sánh không phân biệt hoa thường
            String lowerCaseQuery = query.toLowerCase().trim();
            
            // Duyệt qua từng truyện trong kho dữ liệu gốc
            for (Map<String, Object> story : originalStoryList) {
                String name = (String) story.get("name");
                String author = (String) story.get("author");
                
                // Xử lý thể loại (có thể lưu dạng List hoặc String)
                String genres = "";
                Object genresObj = story.get("genres");
                if (genresObj instanceof List) {
                    genres = String.join(", ", (List<String>) genresObj);
                } else if (genresObj instanceof String) {
                    genres = (String) genresObj;
                }

                // Kiểm tra: Nếu tên HOẶC tác giả HOẶC thể loại có chứa từ khóa -> Chọn
                boolean matchName = name != null && name.toLowerCase().contains(lowerCaseQuery);
                boolean matchAuthor = author != null && author.toLowerCase().contains(lowerCaseQuery);
                boolean matchGenre = genres.toLowerCase().contains(lowerCaseQuery);

                if (matchName || matchAuthor || matchGenre) {
                    displayStoryList.add(story);
                }
            }
        }
        
        // Thông báo cho Adapter cập nhật lại giao diện
        adapter.notifyDataSetChanged();
    }

    // ==================== 4. ĐIỀU HƯỚNG (NAVIGATION) ====================

    private void setupNavigation() {
        if (bottomNavigationView == null) return;

        bottomNavigationView.setItemSelected(R.id.nav_search, true);

        bottomNavigationView.setOnItemSelectedListener(itemId -> {
            if (itemId == R.id.nav_home) {
                navigateToActivity(Home.class);
            } else if (itemId == R.id.nav_search) {
                // Đang ở đây rồi
            } else if (itemId == R.id.nav_store) {
                navigateToActivity(Cart.class);
            } else if (itemId == R.id.nav_favorite) {
                navigateToActivity(PersonalLibrary.class);
            } else if (itemId == R.id.nav_profile) {
                navigateToActivity(AccountUser.class);
            }
        });
    }

    /**
     * Hàm chung để chuyển màn hình và giữ trạng thái (Reorder to front)
     */
    private void navigateToActivity(Class<?> activityClass) {
        Intent intent = new Intent(this, activityClass);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(intent);
        overridePendingTransition(0, 0); // Tắt hiệu ứng chuyển cảnh
    }
}
