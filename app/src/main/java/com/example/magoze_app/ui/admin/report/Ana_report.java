package com.example.magoze_app.ui.admin.report;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;

public class Ana_report extends AppCompatActivity implements View.OnClickListener {

    private ImageView ivBack;
    private Button btnTotal, btnReport, btnCmt;
    private LinearLayout llSatisTotal, llSatisPhysic, llSatisDigital, llSatisSell;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.ana_report);

        initViews();
        setupListeners();
    }

    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        
        // Tabs (Hiện tại chỉ để visual, chưa chuyển fragment)
        btnTotal = findViewById(R.id.btn_total_ana_report);
        btnReport = findViewById(R.id.btn_report_ana_report);
        btnCmt = findViewById(R.id.btn_cmt_ana_report);

        // Menu Items
        llSatisTotal = findViewById(R.id.ll_satis_total_ana_report);
        llSatisPhysic = findViewById(R.id.ll_satis_physic_ana_report);
        llSatisDigital = findViewById(R.id.ll_satis_digital_ana_report);

        llSatisSell = findViewById(R.id.ll_satis_sell_ana_report);
    }

    private void setupListeners() {
        ivBack.setOnClickListener(v -> finish());

        llSatisTotal.setOnClickListener(this);
        llSatisPhysic.setOnClickListener(this);
        llSatisDigital.setOnClickListener(this);

        llSatisSell.setOnClickListener(this);

        // Tabs demo
        btnTotal.setOnClickListener(v -> Toast.makeText(this, "Đang ở tab Doanh thu", Toast.LENGTH_SHORT).show());
        btnReport.setOnClickListener(v -> Toast.makeText(this, "Chuyển tab Báo cáo", Toast.LENGTH_SHORT).show());
        btnCmt.setOnClickListener(v -> Toast.makeText(this, "Chuyển tab Phản hồi", Toast.LENGTH_SHORT).show());
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        Intent intent = null;

        if (id == R.id.ll_satis_total_ana_report) {
            intent = new Intent(this, AnaReportTotalDetail.class);
        } else if (id == R.id.ll_satis_physic_ana_report) {
            intent = new Intent(this, AnaReportPhysical.class);
        } else if (id == R.id.ll_satis_digital_ana_report) {
            intent = new Intent(this, AnaReportDigital.class);
        } else if (id == R.id.ll_satis_sell_ana_report) {
            intent = new Intent(this, AnaReportSell.class);
        }

        if (intent != null) {
            startActivity(intent);
        }
    }
}
