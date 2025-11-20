package com.example.magoze_app.ui.admin.report;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnaReportPhysical extends AppCompatActivity implements View.OnClickListener {

    private ImageView ivBack;
    private TextView tvTotalRevenue;
    private Button btnDay, btnMonth, btnYear;
    private LineChart lineChartDay, lineChartMonth, lineChartYear;
    private ListView lvGrowthList;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.ana_report_physical);

        db = FirebaseFirestore.getInstance();
        initViews();
        setupListeners();
        loadData();
    }

    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        tvTotalRevenue = findViewById(R.id.tv_total_ana_report_detail);
        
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
        btnDay.setOnClickListener(this);
        btnMonth.setOnClickListener(this);
        btnYear.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_history_personal_library) {
            showChart(lineChartDay);
        } else if (id == R.id.btn_bought_personal_library) {
            showChart(lineChartMonth);
        } else if (id == R.id.btn_collection_personal_library) {
            showChart(lineChartYear);
        }
    }

    private void showChart(LineChart chartToShow) {
        // Ẩn hiện chart tương tự file trước
        ((View)lineChartDay.getParent()).setVisibility(View.GONE);
        ((View)lineChartMonth.getParent()).setVisibility(View.GONE);
        ((View)lineChartYear.getParent()).setVisibility(View.GONE);
        ((View)chartToShow.getParent()).setVisibility(View.VISIBLE);
    }

    private void loadData() {
        tvTotalRevenue.setText("5,000,000");
        setupDummyChart(lineChartDay);
        
        // Load danh sách tăng trưởng giả lập
        List<Map<String, Object>> dummyList = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", "Truyện tập " + i);
            item.put("growth", i * 50);
            dummyList.add(item);
        }
        
        ReportGrowthAdapter adapter = new ReportGrowthAdapter(this, dummyList);
        lvGrowthList.setAdapter(adapter);
    }

    private void setupDummyChart(LineChart chart) {
        List<Entry> entries = new ArrayList<>();
        entries.add(new Entry(1, 100));
        entries.add(new Entry(2, 200));
        
        LineDataSet dataSet = new LineDataSet(entries, "Vật lý");
        chart.setData(new LineData(dataSet));
        chart.invalidate();
    }
}
