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

public class AnaReportDigital extends AppCompatActivity implements View.OnClickListener {

    private ImageView ivBack;
    private TextView tvTotalRevenue;
    private Button btnDay, btnMonth, btnYear;
    private LineChart lineChartDay, lineChartMonth, lineChartYear;
    private ListView lvGrowthList;
    private FirebaseFirestore db;

    // Lưu trữ toàn bộ dữ liệu gốc để lọc
    private List<QueryDocumentSnapshot> allDigitalTransactions = new ArrayList<>();

    private static final int FILTER_DAY = 0;
    private static final int FILTER_MONTH = 1;
    private static final int FILTER_YEAR = 2;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.ana_report_digital);

        db = FirebaseFirestore.getInstance();
        initViews();
        setupListeners();
        
        // Mặc định chọn Tháng
        updateFilterButtons(btnMonth);
        
        loadAllDigitalData();
    }

    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        tvTotalRevenue = findViewById(R.id.tv_total_ana_report_detail);
        
        // Đã thêm lại phần tìm View
        btnDay = findViewById(R.id.btn_history_personal_library);
        btnMonth = findViewById(R.id.btn_bought_personal_library);
        btnYear = findViewById(R.id.btn_collection_personal_library);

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

        if(activeBtn != null) {
            activeBtn.setBackgroundColor(Color.parseColor("#ffa9ab"));
            activeBtn.setTextColor(Color.WHITE);
        }
    }

    private void loadAllDigitalData() {
        db.collectionGroup("digital_revenue")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    allDigitalTransactions.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        allDigitalTransactions.add(doc);
                    }
                    // Mặc định lọc theo tháng sau khi tải xong
                    filterData(FILTER_MONTH);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi tải dữ liệu: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void filterData(int filterType) {
        double filteredRevenue = 0;
        Map<String, Integer> storyCountMap = new HashMap<>();

        Calendar cal = Calendar.getInstance();
        int currentDay = cal.get(Calendar.DAY_OF_YEAR);
        int currentMonth = cal.get(Calendar.MONTH);
        int currentYear = cal.get(Calendar.YEAR);

        for (QueryDocumentSnapshot document : allDigitalTransactions) {
            Timestamp timestamp = document.getTimestamp("timestamp");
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
                Double price = document.getDouble("price");
                if (price != null) {
                    filteredRevenue += price;
                }

                String storyId = document.getString("storyId");
                if (storyId != null) {
                    storyCountMap.put(storyId, storyCountMap.getOrDefault(storyId, 0) + 1);
                }
            }
        }

        tvTotalRevenue.setText(String.format(Locale.GERMANY, "%,.0f VND", filteredRevenue));
        fetchStoryDetailsAndProcessGrowth(storyCountMap);
    }

    private void fetchStoryDetailsAndProcessGrowth(Map<String, Integer> storyCountMap) {
        List<Map.Entry<String, Integer>> sortedList = new ArrayList<>(storyCountMap.entrySet());
        Collections.sort(sortedList, (o1, o2) -> o2.getValue().compareTo(o1.getValue()));
        
        int limit = Math.min(sortedList.size(), 10);
        List<String> topStoryIds = new ArrayList<>();
        for (int i = 0; i < limit; i++) {
            topStoryIds.add(sortedList.get(i).getKey());
        }

        if (topStoryIds.isEmpty()) {
            ReportGrowthAdapter adapter = new ReportGrowthAdapter(this, new ArrayList<>());
            lvGrowthList.setAdapter(adapter);
            return;
        }

        List<Map<String, Object>> topGrowthList = new ArrayList<>();
        final int[] loadedCount = {0};
        
        for (String storyId : topStoryIds) {
            db.collection("story").document(storyId).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            Map<String, Object> itemMap = new HashMap<>();
                            itemMap.put("id", storyId);
                            itemMap.put("name", documentSnapshot.getString("name"));
                            itemMap.put("image_url", documentSnapshot.getString("coverUrl"));
                            itemMap.put("growth", storyCountMap.get(storyId));

                            topGrowthList.add(itemMap);
                        }
                        
                        loadedCount[0]++;
                        if (loadedCount[0] == topStoryIds.size()) {
                            Collections.sort(topGrowthList, (o1, o2) -> {
                                Integer g1 = (Integer) o1.get("growth");
                                Integer g2 = (Integer) o2.get("growth");
                                return g2.compareTo(g1);
                            });
                            
                            ReportGrowthAdapter adapter = new ReportGrowthAdapter(AnaReportDigital.this, topGrowthList);
                            lvGrowthList.setAdapter(adapter);
                        }
                    })
                    .addOnFailureListener(e -> {
                        loadedCount[0]++;
                        if (loadedCount[0] == topStoryIds.size()) {
                             ReportGrowthAdapter adapter = new ReportGrowthAdapter(AnaReportDigital.this, topGrowthList);
                             lvGrowthList.setAdapter(adapter);
                        }
                    });
        }
    }
}
