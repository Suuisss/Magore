package com.example.magoze_app.ui.admin.story;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class ChapterDetail extends AppCompatActivity {

    public static final String EXTRA_STORY_ID = "story_id";
    public static final String EXTRA_CHAPTER_ID = "chapter_id";

    private Toolbar toolbar;
    private LinearLayout layoutPages;
    private Button btnEditChapter;
    private Button btnDeleteChapter;

    private FirebaseFirestore db;
    private String chapterId;
    private String storyId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chapter_detail);

        toolbar = findViewById(R.id.toolbar);
        layoutPages = findViewById(R.id.layout_pages);
        btnEditChapter = findViewById(R.id.btn_edit_chapter);
        btnDeleteChapter = findViewById(R.id.btn_delete_chapter);

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        storyId = getIntent().getStringExtra(EXTRA_STORY_ID);
        chapterId = getIntent().getStringExtra(EXTRA_CHAPTER_ID);

        if (storyId == null || chapterId == null) {
            Toast.makeText(this, "Lỗi: Không có ID chương hoặc truyện", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        db = FirebaseFirestore.getInstance();

        btnEditChapter.setOnClickListener(v -> editChapter());
        btnDeleteChapter.setOnClickListener(v -> confirmDeleteChapter());

        loadChapterPages();
    }

    private void loadChapterPages() {
        db.collection("stories")
                .document(storyId)
                .collection("chapters")
                .document(chapterId)
                .collection("pages")
                .orderBy("pageNumber")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        layoutPages.removeAllViews();
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            String imageUrl = doc.getString("imageUrl");
                            if (imageUrl != null && !imageUrl.isEmpty()) {
                                ImageView imageView = new ImageView(this);
                                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT
                                );
                                params.setMargins(0, 8, 0, 8);
                                imageView.setLayoutParams(params);
                                imageView.setAdjustViewBounds(true);
                                Glide.with(this).load(imageUrl).into(imageView);
                                layoutPages.addView(imageView);
                            }
                        }
                    } else {
                        Toast.makeText(this, "Lỗi tải trang chương", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void editChapter() {
        Toast.makeText(this, "Chức năng sửa chương (chưa triển khai)", Toast.LENGTH_SHORT).show();
        // Ví dụ Intent nếu có Activity edit:
        // Intent intent = new Intent(this, EditChapter.class);
        // intent.putExtra(EditChapter.EXTRA_STORY_ID, storyId);
        // intent.putExtra(EditChapter.EXTRA_CHAPTER_ID, chapterId);
        // startActivity(intent);
    }

    private void confirmDeleteChapter() {
        new AlertDialog.Builder(this)
                .setTitle("Xóa chương")
                .setMessage("Bạn có chắc muốn xóa chương này? Hành động không thể hoàn tác.")
                .setPositiveButton("Xóa", (dialog, which) -> deleteChapter())
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void deleteChapter() {
        DocumentReference chapterRef = db.collection("stories")
                .document(storyId)
                .collection("chapters")
                .document(chapterId);

        // Xóa tất cả các trang trước khi xóa chương
        chapterRef.collection("pages").get().addOnSuccessListener(querySnapshot -> {
            for (QueryDocumentSnapshot pageDoc : querySnapshot) {
                pageDoc.getReference().delete();
            }
            // Xóa chương
            chapterRef.delete()
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Xóa chương thành công", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Xóa chương thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        }).addOnFailureListener(e -> Toast.makeText(this, "Lỗi xóa các trang chương: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
