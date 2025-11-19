package com.example.magoze_app.ui.home;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;

public class HomeSearch extends AppCompatActivity {

    private SearchView searchView;
    private ListView listViewResults;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home_search);

        initViews();
        setupSearch();
    }

    private void initViews() {
        searchView = findViewById(R.id.search_view);
        // listViewResults = findViewById(R.id.your_list_view_id);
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
                // Nếu muốn filter realtime, thêm logic ở đây
                return false;
            }
        });
    }

    private void performSearch(String query) {
        // TODO: Thêm logic tìm kiếm
        Toast.makeText(this, "Tìm kiếm: " + query, Toast.LENGTH_SHORT).show();
    }
}
