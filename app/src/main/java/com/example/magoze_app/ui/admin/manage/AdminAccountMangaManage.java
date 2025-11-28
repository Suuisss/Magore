package com.example.magoze_app.ui.admin.manage;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.ui.admin.banner.BannerManage;
import com.example.magoze_app.ui.admin.story.AdminAccountMangaManageList;
import com.example.magoze_app.ui.admin.story.PostNewStory;
import com.google.firebase.auth.FirebaseAuth;

public class AdminAccountMangaManage extends AppCompatActivity {

    private ImageView iv_back;
    private Button btnAddNewStory, btnListStory, btnManageBanner;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.admin_account_manga_manage);

        mAuth = FirebaseAuth.getInstance();

        initViews();
        setupListeners();
    }

    private void initViews() {
        iv_back = findViewById(R.id.btn_back_wallet);
        btnAddNewStory = findViewById(R.id.btn_add_new_story);
        btnListStory = findViewById(R.id.btn_list_story);
        btnManageBanner = findViewById(R.id.btn_manage_banner);
    }

    private void setupListeners() {
        // Back button
        iv_back.setOnClickListener(v -> finish());

        // Thêm truyện mới
        btnAddNewStory.setOnClickListener(v ->
                startActivity(new Intent(this, PostNewStory.class)));

        // Danh sách truyện
        btnListStory.setOnClickListener(v ->
                startActivity(new Intent(this, AdminAccountMangaManageList.class)));

        // Quản lý Banner
        btnManageBanner.setOnClickListener(v ->
                startActivity(new Intent(this, BannerManage.class)));
    }

//

}
