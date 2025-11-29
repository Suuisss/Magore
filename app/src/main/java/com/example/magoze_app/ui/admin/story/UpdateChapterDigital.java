package com.example.magoze_app.ui.admin.story;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class UpdateChapterDigital extends AppCompatActivity {

    public static final String EXTRA_STORY_ID = "STORY_ID";
    public static final String EXTRA_CHAPTER_ID = "CHAPTER_ID";
    private static final int PICK_IMAGE_REQUEST = 1;

    private ImageView ivChapterCover;
    private Button btnChangeCover, btnUpdateChapter;
    private EditText etChapterNumber, etChapterTitle, etChapterCost, etContentUrls;
    private Toolbar toolbar;

    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private String storyId, chapterId;
    private Uri coverImageUri;
    private String coverImageUrl;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.update_chapter_digital);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        ivChapterCover = findViewById(R.id.iv_chapter_cover);
        btnChangeCover = findViewById(R.id.btn_change_cover);
        btnUpdateChapter = findViewById(R.id.btn_update_chapter);
        etChapterNumber = findViewById(R.id.et_chapter_number);
        etChapterTitle = findViewById(R.id.et_chapter_title);
        etChapterCost = findViewById(R.id.et_chapter_cost);
        etContentUrls = findViewById(R.id.et_content_urls);

        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();

        storyId = getIntent().getStringExtra(EXTRA_STORY_ID);
        chapterId = getIntent().getStringExtra(EXTRA_CHAPTER_ID);

        if (storyId == null || chapterId == null) {
            Toast.makeText(this, "Lỗi: Thiếu ID truyện hoặc chương", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadChapterData();

        btnChangeCover.setOnClickListener(v -> openImageChooser());
        btnUpdateChapter.setOnClickListener(v -> updateChapter());
    }

    private void openImageChooser() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            coverImageUri = data.getData();
            ivChapterCover.setImageURI(coverImageUri);
        }
    }

    private void loadChapterData() {
        DocumentReference chapterRef = db.collection("story").document(storyId).collection("Chapters").document(chapterId);
        chapterRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                Map<String, Object> data = documentSnapshot.getData();
                etChapterNumber.setText(String.valueOf(data.get("chapterNumber")));
                etChapterTitle.setText((String) data.get("title"));
                etChapterCost.setText(String.valueOf(data.get("cost")));

                coverImageUrl = (String) data.get("coverUrl");
                if (coverImageUrl != null && !coverImageUrl.isEmpty()) {
                    Glide.with(this).load(coverImageUrl).into(ivChapterCover);
                }

                List<String> contentUrls = (List<String>) data.get("contentUrls");
                if (contentUrls != null) {
                    etContentUrls.setText(String.join("\n", contentUrls));
                }
            } else {
                Toast.makeText(this, "Không tìm thấy chương", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Lỗi tải dữ liệu chương: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void updateChapter() {
        if (coverImageUri != null) {
            uploadCoverImageAndupdateChapter();
        } else {
            updateChapterData(coverImageUrl);
        }
    }

    private void uploadCoverImageAndupdateChapter() {
        StorageReference storageRef = storage.getReference().child("chapter_covers/" + UUID.randomUUID().toString());
        storageRef.putFile(coverImageUri).addOnSuccessListener(taskSnapshot -> {
            storageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                updateChapterData(uri.toString());
            });
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Lỗi tải ảnh bìa: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void updateChapterData(String newCoverUrl) {
        String chapterNumberStr = etChapterNumber.getText().toString();
        String title = etChapterTitle.getText().toString();
        String costStr = etChapterCost.getText().toString();
        String contentUrlsStr = etContentUrls.getText().toString();

        if (chapterNumberStr.isEmpty() || title.isEmpty() || costStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        int chapterNumber = Integer.parseInt(chapterNumberStr);
        double cost = Double.parseDouble(costStr);
        List<String> contentUrls = Arrays.asList(contentUrlsStr.split("\\s*\\n\\s*"));

        Map<String, Object> updatedData = new HashMap<>();
        updatedData.put("chapterNumber", chapterNumber);
        updatedData.put("title", title);
        updatedData.put("cost", cost);
        updatedData.put("coverUrl", newCoverUrl);
        updatedData.put("contentUrls", contentUrls);

        DocumentReference chapterRef = db.collection("story").document(storyId).collection("Chapters").document(chapterId);
        chapterRef.update(updatedData).addOnSuccessListener(aVoid -> {
            Toast.makeText(this, "Cập nhật chương thành công", Toast.LENGTH_SHORT).show();
            finish();
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Lỗi cập nhật: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
}
