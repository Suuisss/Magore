package com.example.magoze_app.ui.admin.story;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.adapter.ImageAdapter;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PostChapterDigital extends AppCompatActivity {

    public static final String EXTRA_STORY_ID = "STORY_ID";

    private EditText edtChapterTitle;
    private Button btnChooseImages, btnUploadChapter;
    private GridView gridImages;
    private ImageView btnBack;

    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private String storyId;

    private ArrayList<Uri> imageUris;
    private ImageAdapter imageAdapter;

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    imageUris.clear();
                    if (result.getData().getClipData() != null) {
                        int count = result.getData().getClipData().getItemCount();
                        for (int i = 0; i < count; i++) {
                            imageUris.add(result.getData().getClipData().getItemAt(i).getUri());
                        }
                    } else if (result.getData().getData() != null) {
                        imageUris.add(result.getData().getData());
                    }
                    imageAdapter.notifyDataSetChanged();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.post_chapter_digital);

        edtChapterTitle = findViewById(R.id.edt_chapter_title_post_chapter_digital);
        btnChooseImages = findViewById(R.id.btn_choose_images_post_chapter_digital);
        btnUploadChapter = findViewById(R.id.btn_upload_chapter_post_chapter_digital);
        gridImages = findViewById(R.id.grid_images_post_chapter_digital);
        btnBack = findViewById(R.id.btn_back_post_chapter_digital);

        storyId = getIntent().getStringExtra(EXTRA_STORY_ID);
        if (storyId == null) {
            Toast.makeText(this, "Lỗi: Không có ID truyện", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();

        imageUris = new ArrayList<>();
        imageAdapter = new ImageAdapter(this, imageUris);
        gridImages.setAdapter(imageAdapter);

        btnBack.setOnClickListener(v -> finish());
        btnChooseImages.setOnClickListener(v -> openImageChooser());
        btnUploadChapter.setOnClickListener(v -> uploadChapter());
    }

    private void openImageChooser() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        imagePickerLauncher.launch(intent);
    }

    private void uploadChapter() {
        String chapterTitle = edtChapterTitle.getText().toString().trim();
        if (chapterTitle.isEmpty() || imageUris.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tên chương và chọn ảnh", Toast.LENGTH_SHORT).show();
            return;
        }

        btnUploadChapter.setEnabled(false);
        Toast.makeText(this, "Đang tải lên...", Toast.LENGTH_LONG).show();

        final int totalImages = imageUris.size();
        final List<String> imageUrls = new ArrayList<>(Collections.nCopies(totalImages, null));
        final int[] successUploads = {0};

        StorageReference chapterStorageRef = storage.getReference().child("stories").child(storyId).child("chapters");

        for (int i = 0; i < totalImages; i++) {
            final int index = i;
            Uri imageUri = imageUris.get(index);
            StorageReference imageRef = chapterStorageRef.child(UUID.randomUUID().toString() + "_" + index);

            imageRef.putFile(imageUri)
                    .addOnSuccessListener(taskSnapshot -> imageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                        imageUrls.set(index, uri.toString());
                        successUploads[0]++;

                        if (successUploads[0] == totalImages) {
                            saveChapterToFirestore(chapterTitle, imageUrls);
                        }
                    }))
                    .addOnFailureListener(e -> {
                        btnUploadChapter.setEnabled(true);
                        Toast.makeText(this, "Lỗi tải lên ảnh " + (index + 1), Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private void saveChapterToFirestore(String title, List<String> imageUrls) {
        db.collection("stories").document(storyId).collection("chapters").get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int chapterNumber = queryDocumentSnapshots.size() + 1;

                    Map<String, Object> chapterData = new HashMap<>();
                    chapterData.put("title", title);
                    chapterData.put("chapterNumber", chapterNumber);
                    chapterData.put("imageUrls", imageUrls);
                    chapterData.put("price", 0);

                    db.collection("stories").document(storyId).collection("chapters").add(chapterData)
                            .addOnSuccessListener(documentReference -> {
                                Toast.makeText(this, "Đăng chương thành công!", Toast.LENGTH_SHORT).show();
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                btnUploadChapter.setEnabled(true);
                                Toast.makeText(this, "Lỗi khi lưu thông tin chương", Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    btnUploadChapter.setEnabled(true);
                    Toast.makeText(this, "Lỗi khi lấy thông tin chương", Toast.LENGTH_SHORT).show();
                });
    }
}
