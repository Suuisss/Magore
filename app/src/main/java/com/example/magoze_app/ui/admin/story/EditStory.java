package com.example.magoze_app.ui.admin.story;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.google.firebase.firestore.FirebaseFirestore;

public class EditStory extends AppCompatActivity {

    private ImageView ivBack, ivDeleteStory;
    private Button btnEditStory, btnListChapterPhysical, btnListChapterDigital;
    private String storyId;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.edit_story);

        ivBack = findViewById(R.id.iv_back);
        ivDeleteStory = findViewById(R.id.iv_delete_story);
        btnEditStory = findViewById(R.id.btn_edit_story);
        btnListChapterPhysical = findViewById(R.id.btn_list_chapter_physical);
        btnListChapterDigital = findViewById(R.id.btn_list_chapter_digital);

        db = FirebaseFirestore.getInstance();
        storyId = getIntent().getStringExtra("STORY_ID");

        ivBack.setOnClickListener(v -> finish());

        ivDeleteStory.setOnClickListener(v -> showDeleteConfirmationDialog());

        btnEditStory.setOnClickListener(v -> {
            Intent intent = new Intent(EditStory.this, UpdateInfoStory.class);
            intent.putExtra(UpdateInfoStory.EXTRA_STORY_ID, storyId);
            startActivity(intent);
        });

        btnListChapterPhysical.setOnClickListener(v -> {
            Intent intent = new Intent(EditStory.this, ListChapterPhysical.class);
            intent.putExtra(ListChapterPhysical.EXTRA_STORY_ID, storyId);
            startActivity(intent);
        });

        btnListChapterDigital.setOnClickListener(v -> {
            Intent intent = new Intent(EditStory.this, ListChapterDigital.class);
            intent.putExtra(ListChapterDigital.EXTRA_STORY_ID, storyId);
            startActivity(intent);
        });
    }

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa truyện")
                .setMessage("Bạn có chắc chắn muốn xóa truyện này không? Hành động này không thể hoàn tác.")
                .setPositiveButton("Xóa", (dialog, which) -> deleteStory())
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void deleteStory() {
        if (storyId == null || storyId.isEmpty()) {
            Toast.makeText(this, "Lỗi: Không tìm thấy ID truyện", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("story").document(storyId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Đã xóa truyện thành công", Toast.LENGTH_SHORT).show();
                    // Optionally, navigate back or refresh the list
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Lỗi khi xóa truyện: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
