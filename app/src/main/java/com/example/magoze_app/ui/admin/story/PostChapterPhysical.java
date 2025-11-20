package com.example.magoze_app.ui.admin.story;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PostChapterPhysical extends AppCompatActivity {

    public static final String EXTRA_STORY_ID = "STORY_ID";

    // Views
    private EditText edtChapterTitle, edtPrice, edtStock;
    private ImageView imgChapterCover, btnBack;
    private Button btnChooseImage, btnUpload;

    // Firebase
    private FirebaseFirestore db;
    private FirebaseStorage storage;

    private String storyId;
    private Uri imageUri;

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                    imageUri = result.getData().getData();
                    imgChapterCover.setImageURI(imageUri);
                    imgChapterCover.setVisibility(android.view.View.VISIBLE);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.post_chapter_physical);

        edtChapterTitle = findViewById(R.id.edt_chapter_title_post_chapter_physical);
        edtPrice = findViewById(R.id.edt_price_post_chapter_physical);
        edtStock = findViewById(R.id.edt_stock_post_chapter_physical);
        imgChapterCover = findViewById(R.id.img_chapter_cover_post_chapter_physical);
        btnChooseImage = findViewById(R.id.btn_choose_image_post_chapter_physical);
        btnUpload = findViewById(R.id.btn_upload_chapter_post_chapter_physical);
        btnBack = findViewById(R.id.btn_back_post_chapter_physical);

        storyId = getIntent().getStringExtra(EXTRA_STORY_ID);
        if (storyId == null) {
            Toast.makeText(this, "Lỗi: Không có ID truyện", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();

        btnBack.setOnClickListener(v -> finish());
        btnChooseImage.setOnClickListener(v -> openImagePicker());
        btnUpload.setOnClickListener(v -> uploadVolume());
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    private void uploadVolume() {
        String chapterTitle = edtChapterTitle.getText().toString().trim();
        String priceStr = edtPrice.getText().toString().trim();
        String stockStr = edtStock.getText().toString().trim();

        if (chapterTitle.isEmpty() || priceStr.isEmpty() || stockStr.isEmpty() || imageUri == null) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin và chọn ảnh bìa", Toast.LENGTH_SHORT).show();
            return;
        }

        btnUpload.setEnabled(false);
        Toast.makeText(this, "Đang tải lên...", Toast.LENGTH_LONG).show();

        StorageReference storageRef = storage.getReference()
                .child("stories").child(storyId)
                .child("physicalChapters").child(UUID.randomUUID().toString());

        storageRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> storageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    saveVolumeToFirestore(chapterTitle, priceStr, stockStr, uri.toString());
                }))
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi tải ảnh: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    btnUpload.setEnabled(true);
                });
    }

    private void saveVolumeToFirestore(String name, String priceStr, String stockStr, String imageUrl) {
        CollectionReference chaptersRef = db.collection("stories").document(storyId).collection("physicalChapters");

        chaptersRef.get().addOnSuccessListener(queryDocumentSnapshots -> {
            long newChapterNumber = queryDocumentSnapshots.size() + 1;

            Map<String, Object> chapterData = new HashMap<>();
            chapterData.put("title", name);
            chapterData.put("price", Double.parseDouble(priceStr));
            chapterData.put("stock", Long.parseLong(stockStr));
            chapterData.put("imageUrl", imageUrl);
            chapterData.put("chapterNumber", newChapterNumber);
            chapterData.put("createdAt", FieldValue.serverTimestamp());

            chaptersRef.add(chapterData).addOnSuccessListener(documentReference -> {
                Toast.makeText(this, "Đăng tập mới thành công!", Toast.LENGTH_SHORT).show();
                finish();
            }).addOnFailureListener(e -> {
                Toast.makeText(this, "Lỗi lưu thông tin: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                btnUpload.setEnabled(true);
            });
        });
    }
}
