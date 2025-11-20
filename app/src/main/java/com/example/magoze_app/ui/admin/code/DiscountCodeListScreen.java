package com.example.magoze_app.ui.admin.code;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.magoze_app.R;
import com.example.magoze_app.model.DiscountCode;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DiscountCodeListScreen extends AppCompatActivity implements DiscountCodeAdapter.OnEditClickListener {

    private Toolbar toolbar;
    private RecyclerView rvDiscountCodes;
    private EditText etSearch;
    private Button btnSearch;

    private FirebaseFirestore db;
    private DiscountCodeAdapter adapter;
    private List<DiscountCode> discountCodeList;
    private List<DiscountCode> originalDiscountCodeList; // Để giữ danh sách gốc cho việc lọc

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.discount_code_list_screen);

        db = FirebaseFirestore.getInstance();

        initViews();
        setupToolbar();
        setupRecyclerView();
        loadDiscountCodes();
        setupSearch();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        rvDiscountCodes = findViewById(R.id.rv_users); // Sử dụng ID từ file XML
        etSearch = findViewById(R.id.et_search);
        btnSearch = findViewById(R.id.btn_search);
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
        discountCodeList = new ArrayList<>();
        originalDiscountCodeList = new ArrayList<>();
        adapter = new DiscountCodeAdapter(this, discountCodeList, this);
        rvDiscountCodes.setLayoutManager(new LinearLayoutManager(this));
        rvDiscountCodes.setAdapter(adapter);
    }

    private void loadDiscountCodes() {
        db.collection("discountCodes").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                originalDiscountCodeList.clear();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    DiscountCode code = document.toObject(DiscountCode.class);
                    code.setId(document.getId());
                    originalDiscountCodeList.add(code);
                }
                filterData(""); // Hiển thị tất cả lúc đầu
            } else {
                Toast.makeText(this, "Lỗi tải danh sách mã giảm giá", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupSearch() {
        btnSearch.setOnClickListener(v -> {
            String query = etSearch.getText().toString().trim();
            filterData(query);
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.toString().isEmpty()) {
                    filterData("");
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterData(String query) {
        discountCodeList.clear();
        if (query.isEmpty()) {
            discountCodeList.addAll(originalDiscountCodeList);
        } else {
            List<DiscountCode> filteredList = originalDiscountCodeList.stream()
                    .filter(code -> code.getName().toLowerCase().contains(query.toLowerCase()))
                    .collect(Collectors.toList());
            discountCodeList.addAll(filteredList);
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onEditClick(DiscountCode discountCode) {
        // Điều hướng đến màn hình chỉnh sửa, có thể là DiscountCodeScreen với dữ liệu được truyền vào
        Intent intent = new Intent(this, DiscountCodeScreen.class); // Hoặc một Activity chỉnh sửa riêng
        intent.putExtra("DISCOUNT_CODE_ID", discountCode.getId());
        startActivity(intent);
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        loadDiscountCodes(); // Tải lại dữ liệu khi quay lại màn hình này
    }
}
