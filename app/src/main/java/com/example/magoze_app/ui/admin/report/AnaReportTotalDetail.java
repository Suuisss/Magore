package com.example.magoze_app.ui.admin.report;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.magoze_app.R;
import com.example.magoze_app.adapter.RevenueAdapter;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Màn hình Báo cáo Doanh thu Tổng hợp (Admin Report)
 * CHỨC NĂNG: Thống kê tổng tiền từ cả bán sách giấy (Physical) và bán truyện online (Digital).
 * CÁCH HOẠT ĐỘNG: Tải dữ liệu từ 2 nguồn khác nhau trên Firebase, gộp lại, và tính tổng theo Tháng hoặc Năm.
 */
public class AnaReportTotalDetail extends AppCompatActivity implements View.OnClickListener {

    // Thành phần giao diện
    private ImageView ivBack; // Nút quay lại
    private TextView tvTotalRevenue; // Hiển thị tổng tiền toàn bộ
    private Button btnFilterMonth, btnFilterYear; // Nút lọc theo Tháng / Năm
    private RecyclerView rvRevenueList; // Danh sách chi tiết doanh thu từng tháng/năm
    
    // Firebase & Data
    private FirebaseFirestore db;

    // Danh sách chứa toàn bộ giao dịch (cả 2 loại) để xử lý
    private List<RevenueTransaction> allTransactions = new ArrayList<>();
    private double totalRevenue = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.ana_report_total_detail);

        db = FirebaseFirestore.getInstance();
        
        initViews();
        setupListeners();
        
        // Mặc định chọn lọc theo tháng khi mới vào
        setButtonActive(btnFilterMonth);
        
        // Tải dữ liệu ngay lập tức
        loadAllData();
    }

    // ==================== 1. KHỞI TẠO GIAO DIỆN ====================

    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        tvTotalRevenue = findViewById(R.id.tv_total_ana_report_detail);
        btnFilterMonth = findViewById(R.id.btn_filter_month);
        btnFilterYear = findViewById(R.id.btn_filter_year);
        rvRevenueList = findViewById(R.id.rv_revenue_list);
        rvRevenueList.setLayoutManager(new LinearLayoutManager(this));
    }

    private void setupListeners() {
        ivBack.setOnClickListener(v -> finish());
        btnFilterMonth.setOnClickListener(this);
        btnFilterYear.setOnClickListener(this);
    }

    /**
     * Xử lý sự kiện khi bấm nút lọc
     */
    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_filter_month) {
            setButtonActive(btnFilterMonth); // Đổi màu nút
            processAndDisplayData(true); // Xử lý hiển thị theo THÁNG
        } else if (id == R.id.btn_filter_year) {
            setButtonActive(btnFilterYear); // Đổi màu nút
            processAndDisplayData(false); // Xử lý hiển thị theo NĂM
        }
    }

    /**
     * Đổi màu nút đang chọn để người dùng biết
     */
    private void setButtonActive(Button activeBtn) {
        // Reset màu cả 2 nút về mặc định (Xám)
        btnFilterMonth.setBackgroundColor(Color.parseColor("#E0E0E0"));
        btnFilterMonth.setTextColor(Color.BLACK);
        btnFilterYear.setBackgroundColor(Color.parseColor("#E0E0E0"));
        btnFilterYear.setTextColor(Color.BLACK);

        // Đổi màu nút đang chọn thành Hồng/Đỏ
        activeBtn.setBackgroundColor(Color.parseColor("#ffa9ab"));
        activeBtn.setTextColor(Color.WHITE);
    }

    // ==================== 2. TẢI DỮ LIỆU TỪ 2 NGUỒN ====================

    /**
     * Tải toàn bộ dữ liệu doanh thu từ Firebase
     * Nguồn 1: collection "orders" (Sách giấy)
     * Nguồn 2: collection "digital_revenue" (Truyện online)
     */
    private void loadAllData() {
        allTransactions.clear();
        totalRevenue = 0;

        // --- BƯỚC 1: Tải doanh thu Sách Giấy ---
        db.collection("orders")
                .get()
                .addOnSuccessListener(orderSnapshots -> {
                    for (QueryDocumentSnapshot doc : orderSnapshots) {
                        Double amount = doc.getDouble("totalPrice");
                        Timestamp timestamp = doc.getTimestamp("createdAt");
                        
                        // Chỉ lấy đơn có đủ tiền và ngày tháng
                        if (amount != null && timestamp != null) {
                            allTransactions.add(new RevenueTransaction(amount, timestamp.toDate()));
                            totalRevenue += amount;
                        }
                    }
                    
                    // --- BƯỚC 2: Tải doanh thu Truyện Online (Sau khi tải xong bước 1) ---
                    // Dùng collectionGroup để quét tất cả sub-collection có tên "digital_revenue" (nếu có)
                    // Hoặc collection top-level "digital_revenue" như trong code StoryDetail
                    db.collection("digital_revenue") // Sửa lại thành collection thường thay vì Group nếu cấu trúc phẳng
                            .get()
                            .addOnSuccessListener(digitalSnapshots -> {
                                for (QueryDocumentSnapshot doc : digitalSnapshots) {
                                    Double amount = doc.getDouble("price");
                                    Timestamp timestamp = doc.getTimestamp("timestamp");
                                    
                                    if (amount != null && timestamp != null) {
                                        allTransactions.add(new RevenueTransaction(amount, timestamp.toDate()));
                                        totalRevenue += amount;
                                    }
                                }

                                // --- BƯỚC 3: Cập nhật Tổng tiền lên màn hình ---
                                tvTotalRevenue.setText(String.format(Locale.GERMANY, "%,.0f", totalRevenue));
                                
                                // --- BƯỚC 4: Hiển thị danh sách chi tiết (Mặc định là Tháng) ---
                                processAndDisplayData(true);
                            })
                            .addOnFailureListener(e -> Toast.makeText(this, "Lỗi tải digital: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Lỗi tải orders: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    // ==================== 3. XỬ LÝ THỐNG KÊ & GOM NHÓM ====================

    /**
     * Hàm xử lý logic: Gom nhóm các giao dịch theo Tháng hoặc Năm
     * @param isMonthly True nếu muốn xem theo Tháng, False nếu xem theo Năm
     */
    private void processAndDisplayData(boolean isMonthly) {
        // Map dùng để gom nhóm: Key là Thời gian (vd: "11/2025"), Value là Tổng tiền
        Map<String, Double> groupMap = new HashMap<>();
        
        SimpleDateFormat sdf;
        // Chọn định dạng ngày tháng phù hợp
        if (isMonthly) {
            sdf = new SimpleDateFormat("MM/yyyy", Locale.getDefault()); // Định dạng: Tháng/Năm
        } else {
            sdf = new SimpleDateFormat("yyyy", Locale.getDefault()); // Định dạng: Năm
        }

        // Duyệt qua từng giao dịch để cộng dồn vào nhóm tương ứng
        for (RevenueTransaction transaction : allTransactions) {
            String key = sdf.format(transaction.date); // Chuyển ngày giao dịch thành key (vd: 05/11/2025 -> 11/2025)
            
            double currentAmount = groupMap.getOrDefault(key, 0.0);
            groupMap.put(key, currentAmount + transaction.amount); // Cộng dồn tiền
        }

        // Chuyển kết quả từ Map sang List để hiển thị lên RecyclerView
        List<Map<String, Object>> displayList = new ArrayList<>();
        
        // Lấy danh sách các mốc thời gian và sắp xếp giảm dần (Mới nhất lên đầu)
        List<String> sortedKeys = new ArrayList<>(groupMap.keySet());
        Collections.sort(sortedKeys, (d1, d2) -> {
            try {
                Date date1 = sdf.parse(d1);
                Date date2 = sdf.parse(d2);
                return date2.compareTo(date1); // Sắp xếp giảm dần (Mới > Cũ)
            } catch (Exception e) {
                return d2.compareTo(d1); // Fallback so sánh chuỗi
            }
        });

        // Tạo dữ liệu hiển thị
        for (String key : sortedKeys) {
            Map<String, Object> item = new HashMap<>();
            String timeLabel = isMonthly ? "Tháng " + key : "Năm " + key;
            
            item.put("time", timeLabel);
            item.put("amount", String.format(Locale.GERMANY, "%,.0f VND", groupMap.get(key)));
            
            displayList.add(item);
        }

        // Đẩy dữ liệu vào Adapter để hiển thị
        RevenueAdapter adapter = new RevenueAdapter(this, displayList);
        rvRevenueList.setAdapter(adapter);
    }

    // Class nội bộ (Model tạm) để lưu trữ thông tin giao dịch khi tải về
    private static class RevenueTransaction {
        double amount;
        Date date;

        public RevenueTransaction(double amount, Date date) {
            this.amount = amount;
            this.date = date;
        }
    }
}
