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
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class AnaReportTotalDetail extends AppCompatActivity implements View.OnClickListener {

    private ImageView ivBack;
    private TextView tvTotalRevenue;
    private Button btnFilterMonth, btnFilterYear;
    private RecyclerView rvRevenueList;
    private FirebaseFirestore db;

    // Lưu trữ toàn bộ transaction (cả vật lý và điện tử)
    private List<RevenueTransaction> allTransactions = new ArrayList<>();
    private double totalRevenue = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.ana_report_total_detail);

        db = FirebaseFirestore.getInstance();
        initViews();
        setupListeners();
        
        // Mặc định chọn filter theo tháng
        setButtonActive(btnFilterMonth);
        
        loadAllData();
    }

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

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_filter_month) {
            setButtonActive(btnFilterMonth);
            processAndDisplayData(true); // true = theo tháng
        } else if (id == R.id.btn_filter_year) {
            setButtonActive(btnFilterYear);
            processAndDisplayData(false); // false = theo năm
        }
    }

    private void setButtonActive(Button activeBtn) {
        // Reset styles
        btnFilterMonth.setBackgroundColor(Color.parseColor("#E0E0E0"));
        btnFilterMonth.setTextColor(Color.BLACK);
        btnFilterYear.setBackgroundColor(Color.parseColor("#E0E0E0"));
        btnFilterYear.setTextColor(Color.BLACK);

        // Set active style
        activeBtn.setBackgroundColor(Color.parseColor("#ffa9ab"));
        activeBtn.setTextColor(Color.WHITE);
    }

    private void loadAllData() {
        allTransactions.clear();
        totalRevenue = 0;

        // 1. Load doanh thu vật lý (Orders)
        db.collection("orders")
                .get()
                .addOnSuccessListener(orderSnapshots -> {
                    for (QueryDocumentSnapshot doc : orderSnapshots) {
                        Double amount = doc.getDouble("totalPrice");
                        Timestamp timestamp = doc.getTimestamp("createdAt");
                        
                        if (amount != null && timestamp != null) {
                            allTransactions.add(new RevenueTransaction(amount, timestamp.toDate()));
                            totalRevenue += amount;
                        }
                    }
                    
                    // 2. Load doanh thu điện tử (Digital Revenue)
                    db.collectionGroup("digital_revenue")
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

                                // Cập nhật tổng doanh thu lên UI
                                tvTotalRevenue.setText(String.format(Locale.GERMANY, "%,.0f", totalRevenue));
                                
                                // Hiển thị danh sách mặc định (theo tháng)
                                processAndDisplayData(true);
                            })
                            .addOnFailureListener(e -> Toast.makeText(this, "Lỗi tải digital: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Lỗi tải orders: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void processAndDisplayData(boolean isMonthly) {
        // Map để gom nhóm: Key là chuỗi thời gian (vd: "11/2025"), Value là tổng tiền
        // Dùng TreeMap với Comparator đảo ngược để sắp xếp từ mới nhất -> cũ nhất
        Map<String, Double> groupMap = new HashMap<>();
        
        SimpleDateFormat sdf;
        if (isMonthly) {
            sdf = new SimpleDateFormat("MM/yyyy", Locale.getDefault());
        } else {
            sdf = new SimpleDateFormat("yyyy", Locale.getDefault());
        }

        // Duyệt qua tất cả transaction để gom nhóm
        for (RevenueTransaction transaction : allTransactions) {
            String key = sdf.format(transaction.date);
            double currentAmount = groupMap.getOrDefault(key, 0.0);
            groupMap.put(key, currentAmount + transaction.amount);
        }

        // Chuyển Map sang List để hiển thị lên RecyclerView
        List<Map<String, Object>> displayList = new ArrayList<>();
        
        // Sort keys (thời gian) giảm dần (mới nhất lên đầu)
        List<String> sortedKeys = new ArrayList<>(groupMap.keySet());
        Collections.sort(sortedKeys, (d1, d2) -> {
            // Simple string sort works for "yyyy" but for "MM/yyyy" we need check
            // Tuy nhiên để đơn giản và chính xác, ta nên so sánh key chuỗi theo logic ngày tháng
            // Ở đây sort tạm thời, nếu key dạng "MM/yyyy" thì "12/2025" > "01/2025" -> OK
            // Nhưng "01/2026" < "12/2025" (sai nếu sort string). 
            // Để fix nhanh: ta đảo ngược thứ tự add vào list nếu cần, hoặc parse lại date.
            
            // Cách tốt hơn: parse lại về Date để so sánh
            try {
                Date date1 = sdf.parse(d1);
                Date date2 = sdf.parse(d2);
                return date2.compareTo(date1); // Giảm dần
            } catch (Exception e) {
                return d2.compareTo(d1);
            }
        });

        for (String key : sortedKeys) {
            Map<String, Object> item = new HashMap<>();
            String timeLabel = isMonthly ? "Tháng " + key : "Năm " + key;
            item.put("time", timeLabel);
            item.put("amount", String.format(Locale.GERMANY, "%,.0f VND", groupMap.get(key)));
            displayList.add(item);
        }

        RevenueAdapter adapter = new RevenueAdapter(this, displayList);
        rvRevenueList.setAdapter(adapter);
    }

    // Class nội bộ để lưu tạm dữ liệu
    private static class RevenueTransaction {
        double amount;
        Date date;

        public RevenueTransaction(double amount, Date date) {
            this.amount = amount;
            this.date = date;
        }
    }
}
