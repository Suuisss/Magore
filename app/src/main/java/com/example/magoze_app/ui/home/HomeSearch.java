package com.example.magoze_app.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.ui.account.AccountUser;
import com.example.magoze_app.ui.library.PersonalLibraryHistory;
import com.example.magoze_app.ui.order.Order;

// SỬA LỖI: Viết lại hoàn toàn để khớp với home_search.xml
public class HomeSearch extends AppCompatActivity {

    // Views
    private SearchView searchView;
    private ListView listViewResults; 
    private ImageView ivHome, ivSearch, ivOrder, ivFavorite, ivProfile;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home_search);

        initViews();
        setupNavigation();
        setupSearch();
    }

    private void initViews() {
        searchView = findViewById(R.id.search_view);
        // Lưu ý: ListView trong XML của bạn chưa có ID, tôi tạm thời bỏ qua
        // listViewResults = findViewById(R.id.your_list_view_id);

        // Ánh xạ các ImageView của thanh điều hướng
        ivHome = findViewById(R.id.iv_home_personal_library);
        ivSearch = findViewById(R.id.iv_search_personal_library);
        ivOrder = findViewById(R.id.iv_order_personal_library);
        ivFavorite = findViewById(R.id.iv_favorite_personal_library);
        ivProfile = findViewById(R.id.iv_profile_personal_library);
    }

    private void setupSearch() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                // Khi người dùng nhấn nút tìm kiếm trên bàn phím
                performSearch(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // Khi người dùng thay đổi văn bản trong ô tìm kiếm
                // Có thể thực hiện tìm kiếm trực tiếp ở đây nếu muốn
                return false;
            }
        });
    }

    private void performSearch(String query) {
        Toast.makeText(this, "Đang tìm kiếm: " + query, Toast.LENGTH_SHORT).show();
        // TODO: Thêm logic tìm kiếm truyện trên Firestore và cập nhật ListView
    }

    private void setupNavigation() {
        // Gán sự kiện cho từng ImageView
        ivHome.setOnClickListener(v -> navigateToActivity(Home.class));
        // ivSearch.setOnClickListener(v -> {}); // Đang ở đây, không cần làm gì
        ivOrder.setOnClickListener(v -> navigateToActivity(Order.class));
        ivFavorite.setOnClickListener(v -> navigateToActivity(PersonalLibraryHistory.class));
        ivProfile.setOnClickListener(v -> navigateToActivity(AccountUser.class));
    }

    private void navigateToActivity(Class<?> activityClass) {
        Intent intent = new Intent(this, activityClass);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(intent);
        overridePendingTransition(0, 0);
    }
}
