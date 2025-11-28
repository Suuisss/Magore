package com.example.magoze_app.ui.admin.report;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;

public class Ana_report extends AppCompatActivity implements View.OnClickListener {

    private ImageView ivBack;
    private Button btnTotal, btnPhysic, btnDigital;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.ana_report);

        initViews();
        setupListeners();
    }

    private void initViews() {
        ivBack = findViewById(R.id.iv_back);

        // Menu Items (Các nút Doanh thu/Báo cáo/Phản hồi đã xóa khỏi XML nên xóa code liên quan)
        btnTotal = findViewById(R.id.btn_total_detail);
        btnPhysic = findViewById(R.id.btn_phys_detail);
        btnDigital = findViewById(R.id.btn_digi_detail);

    }

    private void setupListeners() {
        ivBack.setOnClickListener(v -> finish());

        btnTotal.setOnClickListener(this);
        btnPhysic.setOnClickListener(this);
        btnDigital.setOnClickListener(this);

    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        Intent intent = null;

        if (id == R.id.btn_total_detail) {
            intent = new Intent(this, AnaReportTotalDetail.class);
        } else if (id == R.id.btn_phys_detail) {
            intent = new Intent(this, AnaReportPhysical.class);
        } else if (id == R.id.btn_digi_detail) {
            intent = new Intent(this, AnaReportDigital.class);
        }
        if (intent != null) {
            startActivity(intent);
        }
    }
}
