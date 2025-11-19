package com.example.magoze_app.ui.admin.manage;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.ui.admin.story.PostNewStory;

public class AdminAccountMangaManage extends AppCompatActivity {

    private LinearLayout llUploadNewStory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.admin_account_manga_manage);

        llUploadNewStory = findViewById(R.id.ll_upload_admin_account_manga_manage);

        llUploadNewStory.setOnClickListener(v -> {
            Intent intent = new Intent(this, PostNewStory.class);
            startActivity(intent);
        });

        // TODO: thêm listener cho các nút khác nếu cần
    }
}
