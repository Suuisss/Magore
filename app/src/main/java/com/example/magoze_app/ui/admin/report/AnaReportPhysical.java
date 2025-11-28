package com.example.magoze_app.ui.admin.report;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.adapter.ReportGrowthAdapter;
import com.github.mikephil.charting.charts.LineChart;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AnaReportPhysical extends AppCompatActivity implements View.OnClickListener {

    private ImageView ivBack;
    private TextView tvTotalRevenue;
    private Button btnDay, btnMonth, btnYear;
    private LineChart lineChartDay, lineChartMonth, lineChartYear;
    private ListView lvGrowthList;
    private FirebaseFirestore db;

    // Lưu trữ toàn bộ dữ liệu gốc để lọc
    private List<QueryDocumentSnapshot> allOrders = new ArrayList<>();
    
    private static final int FILTER_DAY = 0;
    private static final int FILTER_MONTH = 1;
    private static final int FILTER_YEAR = 2;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.ana_report_physical);

        db = FirebaseFirestore.getInstance();
        initViews();
        setupListeners();
        
        // Mặc định chọn Tháng
        updateFilterButtons(btnMonth);
        
        loadAllOrdersData();
    }

    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        tvTotalRevenue = findViewById(R.id.tv_total_ana_report_detail);
        
        btnDay = findViewById(R.id.btn_history_personal_library); // Button Ngày
        btnMonth = findViewById(R.id.btn_bought_personal_library); // Button Tháng
        btnYear = findViewById(R.id.btn_collection_personal_library); // Button Năm

        // Giữ lại references dù đã ẩn trong XML để tránh null pointer nếu layout cũ
        lineChartDay = findViewById(R.id.lineChart_day);
        lineChartMonth = findViewById(R.id.lineChart_month);
        lineChartYear = findViewById(R.id.lineChart_year);
        
        lvGrowthList = findViewById(R.id.lv_growth_list);
    }

    private void setupListeners() {
        ivBack.setOnClickListener(v -> finish());
        if (btnDay != null) btnDay.setOnClickListener(this);
        if (btnMonth != null) btnMonth.setOnClickListener(this);
        if (btnYear != null) btnYear.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_history_personal_library) {
            updateFilterButtons(btnDay);
            filterData(FILTER_DAY);
        } else if (id == R.id.btn_bought_personal_library) {
            updateFilterButtons(btnMonth);
            filterData(FILTER_MONTH);
        } else if (id == R.id.btn_collection_personal_library) {
            updateFilterButtons(btnYear);
            filterData(FILTER_YEAR);
        }
    }

    private void updateFilterButtons(Button activeBtn) {
        // Reset style
        if(btnDay != null) {
            btnDay.setBackgroundColor(Color.parseColor("#F6F6F6"));
            btnDay.setTextColor(Color.BLACK);
        }
        if(btnMonth != null) {
            btnMonth.setBackgroundColor(Color.parseColor("#F6F6F6"));
            btnMonth.setTextColor(Color.BLACK);
        }
        if(btnYear != null) {
            btnYear.setBackgroundColor(Color.parseColor("#F6F6F6"));
            btnYear.setTextColor(Color.BLACK);
        }

        // Set active style
        if(activeBtn != null) {
            activeBtn.setBackgroundColor(Color.parseColor("#ffa9ab"));
            activeBtn.setTextColor(Color.WHITE); // Hoặc giữ màu đen nếu muốn
        }
    }

    private void loadAllOrdersData() {
        db.collection("orders")
                // .whereEqualTo("status", "success") // Uncomment nếu cần
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    allOrders.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        allOrders.add(doc);
                    }
                    // Mặc định hiển thị thống kê Tháng này sau khi load xong
                    filterData(FILTER_MONTH);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi tải dữ liệu: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void filterData(int filterType) {
        double filteredRevenue = 0;
        Map<String, Integer> volumeSalesMap = new HashMap<>();
        Map<String, String> volumeNameMap = new HashMap<>();
        Map<String, String> volumeImageMap = new HashMap<>();

        Calendar cal = Calendar.getInstance();
        int currentDay = cal.get(Calendar.DAY_OF_YEAR);
        int currentMonth = cal.get(Calendar.MONTH);
        int currentYear = cal.get(Calendar.YEAR);

        for (QueryDocumentSnapshot document : allOrders) {
            Timestamp timestamp = document.getTimestamp("createdAt");
            if (timestamp == null) continue;

            Date date = timestamp.toDate();
            Calendar docCal = Calendar.getInstance();
            docCal.setTime(date);

            boolean isMatch = false;
            if (filterType == FILTER_DAY) {
                isMatch = (docCal.get(Calendar.YEAR) == currentYear && docCal.get(Calendar.DAY_OF_YEAR) == currentDay);
            } else if (filterType == FILTER_MONTH) {
                isMatch = (docCal.get(Calendar.YEAR) == currentYear && docCal.get(Calendar.MONTH) == currentMonth);
            } else if (filterType == FILTER_YEAR) {
                isMatch = (docCal.get(Calendar.YEAR) == currentYear);
            }

            if (isMatch) {
                Double orderTotal = document.getDouble("totalPrice");
                if (orderTotal != null) {
                    filteredRevenue += orderTotal;
                }

                List<Map<String, Object>> items = (List<Map<String, Object>>) document.get("items");
                if (items != null) {
                    for (Map<String, Object> item : items) {
                        String volumeId = (String) item.get("volumeId");
                        String name = (String) item.get("name");
                        // Sửa lỗi lấy ảnh:
                        // Ưu tiên "coverUrl" theo screenshot của bạn
                        String image = (String) item.get("coverUrl");
                        Long qtyLong = (Long) item.get("quantity");
                        int quantity = qtyLong != null ? qtyLong.intValue() : 0;

                        if (volumeId != null && quantity > 0) {
                            volumeSalesMap.put(volumeId, volumeSalesMap.getOrDefault(volumeId, 0) + quantity);
                            volumeNameMap.put(volumeId, name);
                            // Lưu ảnh vào map nếu có
                            if (image != null && !image.isEmpty()) {
                                volumeImageMap.put(volumeId, image);
                            }
                        }
                    }
                }
            }
        }

        // Update UI
        tvTotalRevenue.setText(String.format(Locale.GERMANY, "%,.0f VND", filteredRevenue));
        processTopGrowthList(volumeSalesMap, volumeNameMap, volumeImageMap);
    }

    private void processTopGrowthList(Map<String, Integer> salesMap, Map<String, String> nameMap, Map<String, String> imgMap) {
        List<Map<String, Object>> topGrowthList = new ArrayList<>();
        List<Map.Entry<String, Integer>> list = new ArrayList<>(salesMap.entrySet());
        Collections.sort(list, (o1, o2) -> o2.getValue().compareTo(o1.getValue()));

        for (Map.Entry<String, Integer> entry : list) {
            String volumeId = entry.getKey();
            int count = entry.getValue();
            
            Map<String, Object> itemMap = new HashMap<>();
            itemMap.put("id", volumeId);
            itemMap.put("name", nameMap.get(volumeId));
            itemMap.put("image_url", imgMap.get(volumeId)); // Đảm bảo key này khớp với ReportGrowthAdapter
            itemMap.put("growth", count);
            
            topGrowthList.add(itemMap);
        }

        ReportGrowthAdapter adapter = new ReportGrowthAdapter(this, topGrowthList);
        lvGrowthList.setAdapter(adapter);
    }
}
