package com.example.magoze_app.ui.story_detail;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class ChapterManageDetail extends AppCompatActivity {

    private FirebaseFirestore db;
    private String storyId, chapterId;

    private TextView tvChapterTitle;
    private LinearLayout layoutPages;
    private ImageView btnBack;
    private Button btnDeleteChapter, btnReuploadImages;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chapter_manage_detail);

        db = FirebaseFirestore.getInstance();

        storyId = getIntent().getStringExtra("STORY_ID");
        chapterId = getIntent().getStringExtra("CHAPTER_ID");

        if (storyId == null || chapterId == null) {
            Toast.makeText(this, "Không tìm thấy thông tin chương", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        loadChapterImages();
    }

    private void initViews() {
        tvChapterTitle = findViewById(R.id.tv_chapter_title);
        layoutPages = findViewById(R.id.layout_pages);
        btnBack = findViewById(R.id.btn_back_chapter);
        btnDeleteChapter = findViewById(R.id.btn_delete_chapter);
        btnReuploadImages = findViewById(R.id.btn_reupload_images);

        btnBack.setOnClickListener(v -> finish());
        btnDeleteChapter.setOnClickListener(v -> showDeleteConfirmationDialog());
        btnReuploadImages.setOnClickListener(v -> {
            // TODO: Implement image re-upload logic
            Toast.makeText(this, "Chức năng tải lên lại đang được phát triển", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadChapterImages() {
        db.collection("story").document(storyId)
                .collection("Chapters").document(chapterId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (!documentSnapshot.exists()) {
                        Toast.makeText(this, "Chương không còn tồn tại.", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }

                    String title = documentSnapshot.getString("title");
                    tvChapterTitle.setText(title);

                    List<String> imageUrls = (List<String>) documentSnapshot.get("img");
                    if (imageUrls != null && !imageUrls.isEmpty()) {
                        layoutPages.removeAllViews(); // Xóa ảnh cũ trước khi thêm
                        for (String url : imageUrls) {
                            ImageView imageView = new ImageView(this);
                            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                            );
                            params.setMargins(0, 0, 0, 16);
                            imageView.setLayoutParams(params);
                            imageView.setAdjustViewBounds(true);
                            Glide.with(this).load(url).into(imageView);
                            layoutPages.addView(imageView);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi tải ảnh: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc chắn muốn xóa chương này không? Hành động này không thể hoàn tác.")
                .setPositiveButton("Xóa", (dialog, which) -> deleteChapter())
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void deleteChapter() {
        db.collection("story").document(storyId)
                .collection("Chapters").document(chapterId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Đã xóa chương thành công", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi khi xóa chương: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
