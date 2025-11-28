package com.example.magoze_app.ui.admin.manage;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.ui.admin.order.OrderManage;
import com.example.magoze_app.ui.admin.report.Ana_report;
import com.google.firebase.auth.FirebaseAuth;

public class AdminAccountManage extends AppCompatActivity {

    private ImageView iv_back;
    private Button btnAddNewStory, btnAnaReport, btnUserManage, btnOrderManage;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.admin_account_manage);

        mAuth = FirebaseAuth.getInstance();

        initViews();
        setupListeners();
    }

    private void initViews() {
        iv_back = findViewById(R.id.iv_back);
        btnAddNewStory = findViewById(R.id.btn_add_new_story_banner);
        btnAnaReport = findViewById(R.id.btn_ana_report);
        btnUserManage = findViewById(R.id.btn_user_manage);
        btnOrderManage = findViewById(R.id.btn_order_manage);
    }

    private void setupListeners() {
        // Back button
        if (iv_back != null) {
            iv_back.setOnClickListener(view -> finish());
        }

        // Chuyển hướng các chức năng
        if (btnAddNewStory != null) {
            btnAddNewStory.setOnClickListener(view ->
                    startActivity(new Intent(this, AdminAccountMangaManage.class)));
        }
        
        if (btnAnaReport != null) {
            btnAnaReport.setOnClickListener(view ->
                    startActivity(new Intent(this, Ana_report.class)));
        }
        
        if (btnUserManage != null) {
            btnUserManage.setOnClickListener(view ->
                    startActivity(new Intent(this, UserManagement.class)));
        }

        if (btnOrderManage != null) {
            btnOrderManage.setOnClickListener(view ->
                    startActivity(new Intent(this, OrderManage.class)));
        }
    }
}
