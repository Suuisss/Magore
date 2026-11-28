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

/**
 * Màn hình Báo cáo Doanh thu Digital (Truyện Online)
 * CHỨC NĂNG: Thống kê doanh thu từ việc bán các chương truyện online.
 * CÁCH HOẠT ĐỘNG: Lọc dữ liệu từ collection "digital_revenue" theo Ngày/Tháng/Năm hiện tại và hiển thị Top truyện bán chạy.
 */
public class AnaReportDigital extends AppCompatActivity implements View.OnClickListener {

    // Thành phần giao diện
    private ImageView ivBack; // Nút quay lại
    private TextView tvTotalRevenue; // Hiển thị tổng tiền
    private Button btnDay, btnMonth, btnYear; // 3 nút lọc thời gian
    private LineChart lineChartDay, lineChartMonth, lineChartYear; // Biểu đồ (hiện tại chưa dùng, chỉ khai báo)
    private ListView lvGrowthList; // Danh sách Top truyện tăng trưởng (bán chạy)
    
    // Firebase
    private FirebaseFirestore db;

    // Danh sách chứa toàn bộ giao dịch digital để xử lý offline (Client-side filter)
    private List<QueryDocumentSnapshot> allDigitalTransactions = new ArrayList<>();

    // Định nghĩa các hằng số lọc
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
        
        // Mặc định chọn lọc theo Tháng khi vừa vào màn hình
        updateFilterButtons(btnMonth);
        
        // Tải dữ liệu ngay lập tức
        loadAllDigitalData();
    }

    // ==================== 1. KHỞI TẠO GIAO DIỆN ====================

    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        tvTotalRevenue = findViewById(R.id.tv_total_ana_report_detail);
        
        // Các nút lọc thời gian (Lưu ý: ID trong layout có thể bị đặt tên nhầm là btn_history..., cần kiểm tra file XML)
        btnDay = findViewById(R.id.btn_history_personal_library); // Nút Ngày
        btnMonth = findViewById(R.id.btn_bought_personal_library); // Nút Tháng
        btnYear = findViewById(R.id.btn_collection_personal_library); // Nút Năm

        // Biểu đồ (chưa implement logic vẽ biểu đồ trong phiên bản này)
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

    /**
     * Xử lý sự kiện khi bấm các nút lọc Ngày/Tháng/Năm
     */
    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_history_personal_library) { // Bấm nút Ngày
            updateFilterButtons(btnDay);
            filterData(FILTER_DAY);
        } else if (id == R.id.btn_bought_personal_library) { // Bấm nút Tháng
            updateFilterButtons(btnMonth);
            filterData(FILTER_MONTH);
        } else if (id == R.id.btn_collection_personal_library) { // Bấm nút Năm
            updateFilterButtons(btnYear);
            filterData(FILTER_YEAR);
        }
    }

    /**
     * Cập nhật màu sắc nút bấm để người dùng biết đang chọn chế độ nào
     */
    private void updateFilterButtons(Button activeBtn) {
        // Reset màu tất cả về xám nhạt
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

        // Đổi màu nút được chọn thành Hồng/Đỏ
        if(activeBtn != null) {
            activeBtn.setBackgroundColor(Color.parseColor("#ffa9ab"));
            activeBtn.setTextColor(Color.WHITE);
        }
    }

    // ==================== 2. TẢI DỮ LIỆU TỪ FIREBASE ====================

    /**
     * Tải toàn bộ lịch sử giao dịch Digital (mua chương) từ Firebase
     */
    private void loadAllDigitalData() {
        // Dùng collectionGroup để quét tất cả sub-collection tên "digital_revenue"
        db.collectionGroup("digital_revenue")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    allDigitalTransactions.clear();
                    // Lưu lại toàn bộ dữ liệu thô vào list để lọc sau
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        allDigitalTransactions.add(doc);
                    }
                    // Mặc định hiển thị dữ liệu tháng hiện tại sau khi tải xong
                    filterData(FILTER_MONTH);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi tải dữ liệu: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    // ==================== 3. XỬ LÝ LOGIC LỌC & THỐNG KÊ ====================

    /**
     * Lọc dữ liệu theo mốc thời gian (Ngày/Tháng/Năm hiện tại)
     * @param filterType Loại lọc (FILTER_DAY, FILTER_MONTH, FILTER_YEAR)
     */
    private void filterData(int filterType) {
        double filteredRevenue = 0; // Tổng doanh thu sau khi lọc
        Map<String, Integer> storyCountMap = new HashMap<>(); // Đếm số lượt mua của từng truyện (Key: StoryID, Value: Count)

        // Lấy ngày giờ hiện tại
        Calendar cal = Calendar.getInstance();
        int currentDay = cal.get(Calendar.DAY_OF_YEAR);
        int currentMonth = cal.get(Calendar.MONTH);
        int currentYear = cal.get(Calendar.YEAR);

        // Duyệt qua tất cả giao dịch đã tải về
        for (QueryDocumentSnapshot document : allDigitalTransactions) {
            Timestamp timestamp = document.getTimestamp("timestamp");
            if (timestamp == null) continue;

            Date date = timestamp.toDate();
            Calendar docCal = Calendar.getInstance();
            docCal.setTime(date);

            // Kiểm tra xem giao dịch có nằm trong khoảng thời gian đang chọn không
            boolean isMatch = false;
            if (filterType == FILTER_DAY) {
                isMatch = (docCal.get(Calendar.YEAR) == currentYear && docCal.get(Calendar.DAY_OF_YEAR) == currentDay);
            } else if (filterType == FILTER_MONTH) {
                isMatch = (docCal.get(Calendar.YEAR) == currentYear && docCal.get(Calendar.MONTH) == currentMonth);
            } else if (filterType == FILTER_YEAR) {
                isMatch = (docCal.get(Calendar.YEAR) == currentYear);
            }

            // Nếu khớp thời gian -> Cộng tiền và đếm số lượt mua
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

        // Hiển thị tổng tiền lên giao diện
        tvTotalRevenue.setText(String.format(Locale.GERMANY, "%,.0f VND", filteredRevenue));
        
        // Tiếp tục xử lý hiển thị danh sách Top truyện
        fetchStoryDetailsAndProcessGrowth(storyCountMap);
    }

    /**
     * Lấy thông tin chi tiết (Tên, Ảnh bìa) của các truyện bán chạy nhất và hiển thị lên List
     */
    private void fetchStoryDetailsAndProcessGrowth(Map<String, Integer> storyCountMap) {
        // Sắp xếp map theo số lượt mua giảm dần
        List<Map.Entry<String, Integer>> sortedList = new ArrayList<>(storyCountMap.entrySet());
        Collections.sort(sortedList, (o1, o2) -> o2.getValue().compareTo(o1.getValue()));
        
        // Chỉ lấy Top 10 truyện
        int limit = Math.min(sortedList.size(), 10);
        List<String> topStoryIds = new ArrayList<>();
        for (int i = 0; i < limit; i++) {
            topStoryIds.add(sortedList.get(i).getKey());
        }

        // Nếu không có dữ liệu -> Hiển thị list rỗng
        if (topStoryIds.isEmpty()) {
            ReportGrowthAdapter adapter = new ReportGrowthAdapter(this, new ArrayList<>());
            lvGrowthList.setAdapter(adapter);
            return;
        }

        // Tải thông tin chi tiết của từng truyện trong Top 10 từ Firebase
        List<Map<String, Object>> topGrowthList = new ArrayList<>();
        final int[] loadedCount = {0}; // Biến đếm để biết khi nào tải xong hết
        
        for (String storyId : topStoryIds) {
            db.collection("story").document(storyId).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            Map<String, Object> itemMap = new HashMap<>();
                            itemMap.put("id", storyId);
                            itemMap.put("name", documentSnapshot.getString("name"));
                            itemMap.put("image_url", documentSnapshot.getString("coverUrl"));
                            itemMap.put("growth", storyCountMap.get(storyId)); // Số lượt mua

                            topGrowthList.add(itemMap);
                        }
                        
                        loadedCount[0]++;
                        // Khi đã tải xong thông tin của tất cả truyện -> Hiển thị lên List
                        if (loadedCount[0] == topStoryIds.size()) {
                            // Sắp xếp lại lần nữa để đảm bảo đúng thứ tự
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
                        // Nếu lỗi 1 truyện vẫn tiếp tục đếm để không bị treo
                        loadedCount[0]++;
                        if (loadedCount[0] == topStoryIds.size()) {
                             ReportGrowthAdapter adapter = new ReportGrowthAdapter(AnaReportDigital.this, topGrowthList);
                             lvGrowthList.setAdapter(adapter);
                        }
                    });
        }
    }
}
