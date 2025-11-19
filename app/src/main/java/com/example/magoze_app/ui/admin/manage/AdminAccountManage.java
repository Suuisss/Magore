package com.example.magoze_app.ui.admin.manage;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.ui.admin.story.PostNewStory;

public class AdminAccountManage extends AppCompatActivity {

    private LinearLayout llUserManagement;
    private LinearLayout llMangaManagement;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.admin_account_manage);

        llUserManagement = findViewById(R.id.ll_usermanage_admin_account_manage);
        llMangaManagement = findViewById(R.id.ll_manga_manage_admin_account_manage);

        llUserManagement.setOnClickListener(v -> {
            Intent intent = new Intent(this, UserManagementDashboard.class);
            startActivity(intent);
        });

        llMangaManagement.setOnClickListener(v -> {
            Intent intent = new Intent(this, AdminAccountMangaManage.class);
            startActivity(intent);
        });
    }
}
