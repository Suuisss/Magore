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
 * Màn hình Báo cáo Doanh thu Sách giấy (Physical Report)
 * CHỨC NĂNG: Thống kê doanh thu từ việc bán sách giấy qua đơn đặt hàng (Orders).
 * CÁCH HOẠT ĐỘNG: Lọc dữ liệu từ collection "orders" và tính tổng tiền, hiển thị các tập sách bán chạy.
 */
public class AnaReportPhysical extends AppCompatActivity implements View.OnClickListener {

    // Thành phần giao diện
    private ImageView ivBack; // Nút quay lại
    private TextView tvTotalRevenue; // Tổng doanh thu hiển thị
    private Button btnDay, btnMonth, btnYear; // Các nút lọc
    private LineChart lineChartDay, lineChartMonth, lineChartYear; // Biểu đồ (chưa dùng)
    private ListView lvGrowthList; // Danh sách top sản phẩm bán chạy
    
    // Firebase
    private FirebaseFirestore db;

    // Lưu trữ toàn bộ dữ liệu đơn hàng tải về để lọc offline (Client-side filter)
    private List<QueryDocumentSnapshot> allOrders = new ArrayList<>();
    
    // Định nghĩa các hằng số lọc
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
        
        // Mặc định chọn chế độ xem theo Tháng
        updateFilterButtons(btnMonth);
        
        // Tải dữ liệu đơn hàng
        loadAllOrdersData();
    }

    // ==================== 1. KHỞI TẠO GIAO DIỆN ====================

    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        tvTotalRevenue = findViewById(R.id.tv_total_ana_report_detail);
        
        // Các nút lọc thời gian
        btnDay = findViewById(R.id.btn_history_personal_library); 
        btnMonth = findViewById(R.id.btn_bought_personal_library); 
        btnYear = findViewById(R.id.btn_collection_personal_library); 

        // Biểu đồ (giữ lại reference để tránh crash nếu XML có dùng)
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
        if (id == R.id.btn_history_personal_library) { // Nút Ngày
            updateFilterButtons(btnDay);
            filterData(FILTER_DAY);
        } else if (id == R.id.btn_bought_personal_library) { // Nút Tháng
            updateFilterButtons(btnMonth);
            filterData(FILTER_MONTH);
        } else if (id == R.id.btn_collection_personal_library) { // Nút Năm
            updateFilterButtons(btnYear);
            filterData(FILTER_YEAR);
        }
    }

    /**
     * Cập nhật giao diện nút bấm (Đổi màu nút đang chọn)
     */
    private void updateFilterButtons(Button activeBtn) {
        // Reset màu về mặc định (Xám nhạt)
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

        // Đổi màu nút được chọn (Hồng/Đỏ)
        if(activeBtn != null) {
            activeBtn.setBackgroundColor(Color.parseColor("#ffa9ab"));
            activeBtn.setTextColor(Color.WHITE); 
        }
    }

    // ==================== 2. TẢI DỮ LIỆU TỪ FIREBASE ====================

    /**
     * Tải toàn bộ đơn hàng từ Firebase
     */
    private void loadAllOrdersData() {
        db.collection("orders")
                // .whereEqualTo("status", "delivered") // Có thể lọc chỉ lấy đơn thành công
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    allOrders.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        allOrders.add(doc);
                    }
                    // Sau khi tải xong, hiển thị ngay dữ liệu tháng này
                    filterData(FILTER_MONTH);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi tải dữ liệu: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    // ==================== 3. XỬ LÝ LOGIC LỌC & THỐNG KÊ ====================

    /**
     * Lọc dữ liệu đơn hàng theo mốc thời gian (Ngày/Tháng/Năm hiện tại)
     */
    private void filterData(int filterType) {
        double filteredRevenue = 0; // Tổng doanh thu sau lọc
        Map<String, Integer> volumeSalesMap = new HashMap<>(); // Đếm số lượng bán (Key: ID tập, Value: Số lượng)
        Map<String, String> volumeNameMap = new HashMap<>(); // Lưu tên tập truyện
        Map<String, String> volumeImageMap = new HashMap<>(); // Lưu ảnh bìa tập truyện

        // Lấy ngày giờ hiện tại
        Calendar cal = Calendar.getInstance();
        int currentDay = cal.get(Calendar.DAY_OF_YEAR);
        int currentMonth = cal.get(Calendar.MONTH);
        int currentYear = cal.get(Calendar.YEAR);

        // Duyệt qua danh sách đơn hàng
        for (QueryDocumentSnapshot document : allOrders) {
            Timestamp timestamp = document.getTimestamp("createdAt");
            if (timestamp == null) continue;

            Date date = timestamp.toDate();
            Calendar docCal = Calendar.getInstance();
            docCal.setTime(date);

            // Kiểm tra thời gian khớp
            boolean isMatch = false;
            if (filterType == FILTER_DAY) {
                isMatch = (docCal.get(Calendar.YEAR) == currentYear && docCal.get(Calendar.DAY_OF_YEAR) == currentDay);
            } else if (filterType == FILTER_MONTH) {
                isMatch = (docCal.get(Calendar.YEAR) == currentYear && docCal.get(Calendar.MONTH) == currentMonth);
            } else if (filterType == FILTER_YEAR) {
                isMatch = (docCal.get(Calendar.YEAR) == currentYear);
            }

            // Nếu khớp -> Cộng tiền và phân tích chi tiết sản phẩm trong đơn
            if (isMatch) {
                Double orderTotal = document.getDouble("totalPrice");
                if (orderTotal != null) {
                    filteredRevenue += orderTotal;
                }

                // Phân tích từng sản phẩm trong đơn hàng ("items")
                List<Map<String, Object>> items = (List<Map<String, Object>>) document.get("items");
                if (items != null) {
                    for (Map<String, Object> item : items) {
                        String volumeId = (String) item.get("volumeId");
                        String name = (String) item.get("name");
                        String image = (String) item.get("coverUrl");
                        Long qtyLong = (Long) item.get("quantity");
                        int quantity = qtyLong != null ? qtyLong.intValue() : 0;

                        if (volumeId != null && quantity > 0) {
                            // Cộng dồn số lượng bán
                            volumeSalesMap.put(volumeId, volumeSalesMap.getOrDefault(volumeId, 0) + quantity);
                            // Lưu lại thông tin phụ để hiển thị
                            volumeNameMap.put(volumeId, name);
                            if (image != null && !image.isEmpty()) {
                                volumeImageMap.put(volumeId, image);
                            }
                        }
                    }
                }
            }
        }

        // Cập nhật tổng tiền lên UI
        tvTotalRevenue.setText(String.format(Locale.GERMANY, "%,.0f VND", filteredRevenue));
        
        // Xử lý danh sách Top sản phẩm bán chạy
        processTopGrowthList(volumeSalesMap, volumeNameMap, volumeImageMap);
    }

    /**
     * Sắp xếp và hiển thị danh sách các tập truyện bán chạy nhất
     */
    private void processTopGrowthList(Map<String, Integer> salesMap, Map<String, String> nameMap, Map<String, String> imgMap) {
        List<Map<String, Object>> topGrowthList = new ArrayList<>();
        
        // Chuyển Map sang List và sắp xếp theo số lượng bán (giảm dần)
        List<Map.Entry<String, Integer>> list = new ArrayList<>(salesMap.entrySet());
        Collections.sort(list, (o1, o2) -> o2.getValue().compareTo(o1.getValue()));

        // Tạo dữ liệu cho Adapter
        for (Map.Entry<String, Integer> entry : list) {
            String volumeId = entry.getKey();
            int count = entry.getValue();
            
            Map<String, Object> itemMap = new HashMap<>();
            itemMap.put("id", volumeId);
            itemMap.put("name", nameMap.get(volumeId));
            itemMap.put("image_url", imgMap.get(volumeId)); // Ảnh bìa
            itemMap.put("growth", count); // Số lượng bán được dùng làm chỉ số tăng trưởng
            
            topGrowthList.add(itemMap);
        }

        // Đẩy dữ liệu vào Adapter
        ReportGrowthAdapter adapter = new ReportGrowthAdapter(this, topGrowthList);
        lvGrowthList.setAdapter(adapter);
    }
}
