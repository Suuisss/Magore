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
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PostChapterDigital extends AppCompatActivity {

    private EditText edtChapterTitle;
    private Button btnChooseImages, btnUploadChapter;
    private GridView gridImages;
    private ImageView btnBack;

    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private String storyId;

    private ArrayList<Uri> imageUris;
    private ImageAdapter imageAdapter;

    // SỬA ĐỔI: Dùng ActivityResultLauncher thay cho onActivityResult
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
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.post_chapter_digital);

        storyId = getIntent().getStringExtra("STORY_ID");
        if (storyId == null) {
            Toast.makeText(this, "Lỗi: Không có ID truyện", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();

        initViews();
        setupListeners();
    }

    private void initViews() {
        edtChapterTitle = findViewById(R.id.edt_chapter_title_post_chapter_digital);
        btnChooseImages = findViewById(R.id.btn_choose_images_post_chapter_digital);
        btnUploadChapter = findViewById(R.id.btn_upload_chapter_post_chapter_digital);
        gridImages = findViewById(R.id.grid_images_post_chapter_digital);
        btnBack = findViewById(R.id.btn_back_post_chapter_digital);

        imageUris = new ArrayList<>();
        imageAdapter = new ImageAdapter(this, imageUris);
        gridImages.setAdapter(imageAdapter);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish()); // Đúng: Quay về DigitalVersion
        btnChooseImages.setOnClickListener(v -> openImageChooser());
        btnUploadChapter.setOnClickListener(v -> uploadChapter());
    }

    private void openImageChooser() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        imagePickerLauncher.launch(intent); // SỬA ĐỔI: Dùng launcher mới
    }

    // SỬA ĐỔI: Viết lại hoàn toàn để đảm bảo thứ tự ảnh
    private void uploadChapter() {
        String chapterTitle = edtChapterTitle.getText().toString().trim();
        if (chapterTitle.isEmpty() || imageUris.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tên chương và chọn ảnh", Toast.LENGTH_SHORT).show();
            return;
        }

        btnUploadChapter.setEnabled(false);
        Toast.makeText(this, "Đang tải lên...", Toast.LENGTH_LONG).show();

        final int totalImages = imageUris.size();
        final String[] imageUrls = new String[totalImages];
        final int[] successUploads = {0};

        StorageReference chapterStorageRef = storage.getReference().child("stories").child(storyId).child("chapters");

        for (int i = 0; i < totalImages; i++) {
            final int index = i;
            Uri imageUri = imageUris.get(index);
            // Tạo tên file duy nhất, có thể thêm index để dễ debug
            StorageReference imageRef = chapterStorageRef.child(UUID.randomUUID().toString() + "_" + index);

            imageRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> imageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    // Đặt URL vào đúng vị trí trong mảng
                    imageUrls[index] = uri.toString();
                    successUploads[0]++;

                    // Khi tất cả ảnh đã được tải lên thành công
                    if (successUploads[0] == totalImages) {
                        saveChapterToFirestore(chapterTitle, Arrays.asList(imageUrls));
                    }
                }))
                .addOnFailureListener(e -> {
                    btnUploadChapter.setEnabled(true);
                    Toast.makeText(PostChapterDigital.this, "Lỗi tải lên ảnh " + (index + 1), Toast.LENGTH_SHORT).show();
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
                chapterData.put("imageUrls", imageUrls); // Lưu danh sách URL đã đúng thứ tự
                chapterData.put("price", 0); 

                db.collection("stories").document(storyId).collection("chapters").add(chapterData)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(PostChapterDigital.this, "Đăng chương thành công!", Toast.LENGTH_SHORT).show();
                        finish(); // Đúng: Quay về DigitalVersion
                    })
                    .addOnFailureListener(e -> {
                        btnUploadChapter.setEnabled(true);
                        Toast.makeText(PostChapterDigital.this, "Lỗi khi lưu thông tin chương", Toast.LENGTH_SHORT).show();
                    });
            });
    }
}
