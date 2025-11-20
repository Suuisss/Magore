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
import androidx.core.content.ContextCompat;

import com.example.magoze_app.R;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AnaReportTotalDetail extends AppCompatActivity implements View.OnClickListener {

    private ImageView ivBack;
    private TextView tvTotalRevenue;
    private Button btnDay, btnMonth, btnYear;
    private LineChart lineChartDay, lineChartMonth, lineChartYear;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.ana_report_total_detail);

        db = FirebaseFirestore.getInstance();
        initViews();
        setupListeners();
        loadData();
    }

    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        tvTotalRevenue = findViewById(R.id.tv_total_ana_report_detail);
        
        btnDay = findViewById(R.id.btn_history_personal_library); // Đang dùng lại ID từ layout cũ
        btnMonth = findViewById(R.id.btn_bought_personal_library);
        btnYear = findViewById(R.id.btn_collection_personal_library);

        lineChartDay = findViewById(R.id.lineChart_day);
        lineChartMonth = findViewById(R.id.lineChart_month);
        lineChartYear = findViewById(R.id.lineChart_year);
    }

    private void setupListeners() {
        ivBack.setOnClickListener(v -> finish());
        btnDay.setOnClickListener(this);
        btnMonth.setOnClickListener(this);
        btnYear.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        resetButtonColors();
        
        if (id == R.id.btn_history_personal_library) { // Nút Ngày
            setButtonActive(btnDay);
            showChart(lineChartDay);
        } else if (id == R.id.btn_bought_personal_library) { // Nút Tháng
            setButtonActive(btnMonth);
            showChart(lineChartMonth);
        } else if (id == R.id.btn_collection_personal_library) { // Nút Năm
            setButtonActive(btnYear);
            showChart(lineChartYear);
        }
    }

    private void loadData() {
        // Giả lập dữ liệu (Thay thế bằng query Firestore thực tế)
        tvTotalRevenue.setText("15,000,000");
        
        setupDummyChart(lineChartDay, 7);
        setupDummyChart(lineChartMonth, 12);
        setupDummyChart(lineChartYear, 5);
        
        // Mặc định hiện biểu đồ Ngày
        showChart(lineChartDay);
    }

    private void setupDummyChart(LineChart chart, int count) {
        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            entries.add(new Entry(i, (float) (Math.random() * 1000)));
        }

        LineDataSet dataSet = new LineDataSet(entries, "Doanh thu");
        dataSet.setColor(Color.RED);
        dataSet.setValueTextColor(Color.BLACK);

        LineData lineData = new LineData(dataSet);
        chart.setData(lineData);
        chart.invalidate(); // Refresh
    }

    private void showChart(LineChart chartToShow) {
        lineChartDay.setVisibility(View.GONE);
        lineChartMonth.setVisibility(View.GONE);
        lineChartYear.setVisibility(View.GONE);
        
        // Parent layout của chart đang set visibility, cần xử lý cả parent nếu cần
        // Ở đây tạm thời set visibility trực tiếp cho chart hoặc parent của nó
        ((View)chartToShow.getParent()).setVisibility(View.VISIBLE);
    }

    private void resetButtonColors() {
        // Reset màu các nút về mặc định
        // Lưu ý: Cần mã màu chính xác từ colors.xml hoặc hex
    }

    private void setButtonActive(Button button) {
        // Set màu active
    }
}
