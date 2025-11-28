package com.example.magoze_app.ui.admin.story;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;

public class EditStory extends AppCompatActivity {

    private ImageView ivBack;
    private Button btnEditStory, btnListChapterPhysical, btnListChapterDigital;
    private String storyId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.edit_story);

        ivBack = findViewById(R.id.iv_back);
        btnEditStory = findViewById(R.id.btn_edit_story);
        btnListChapterPhysical = findViewById(R.id.btn_list_chapter_physical);
        btnListChapterDigital = findViewById(R.id.btn_list_chapter_digital);

        storyId = getIntent().getStringExtra("STORY_ID");

        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnEditStory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(EditStory.this, UpdateInfoStory.class);
                intent.putExtra(UpdateInfoStory.EXTRA_STORY_ID, storyId);
                startActivity(intent);
            }
        });

        btnListChapterPhysical.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(EditStory.this, ListChapterPhysical.class);
                intent.putExtra(ListChapterPhysical.EXTRA_STORY_ID, storyId);
                startActivity(intent);
            }
        });

        btnListChapterDigital.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(EditStory.this, ListChapterDigital.class);
                intent.putExtra(ListChapterDigital.EXTRA_STORY_ID, storyId);
                startActivity(intent);
            }
        });
    }
}
