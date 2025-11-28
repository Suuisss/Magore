package com.example.magoze_app.ui.admin.story;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.example.magoze_app.R;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class PostChapterPhysical extends AppCompatActivity {

    public static final String EXTRA_STORY_ID = "STORY_ID";

    private EditText edtVolumeNumber, edtVolumeTitle, edtVolumePrice, edtVolumeStock;
    private ImageView ivCover, btnBack;
    private Button btnUploadVolume;

    private FirebaseFirestore db;
    private String storyId;
    private Uri imageUri;
    private ProgressDialog progressDialog;

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                    imageUri = result.getData().getData();
                    ivCover.setImageURI(imageUri);
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.post_chapter_physical);

        db = FirebaseFirestore.getInstance();

        try {
            Map config = new HashMap();
            config.put("cloud_name", "dnooll9f9");
            config.put("api_key", "142193593743132");
            config.put("api_secret", "F2paapJuk6x2MU7oe7FDUPgh4zQ");
            MediaManager.init(this, config);
        } catch (Exception e) {
            // Already initialized
        }

        storyId = getIntent().getStringExtra(EXTRA_STORY_ID);
        if (storyId == null) {
            Toast.makeText(this, "Lỗi: Không có ID truyện", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back_post_chapter_physical);
        ivCover = findViewById(R.id.iv_cover_post_chapter_physical);
        edtVolumeNumber = findViewById(R.id.edt_volume_number_post_chapter_physical);
        edtVolumeTitle = findViewById(R.id.edt_volume_title_post_chapter_physical);
        edtVolumePrice = findViewById(R.id.edt_volume_price_post_chapter_physical);
        edtVolumeStock = findViewById(R.id.edt_volume_stock_post_chapter_physical);
        btnUploadVolume = findViewById(R.id.btn_upload_volume_post_chapter_physical);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Đang đăng tải tập...");
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        ivCover.setOnClickListener(v -> openImagePicker());
        btnUploadVolume.setOnClickListener(v -> {
            if (validateInput()) {
                uploadCoverAndSave();
            }
        });
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    private boolean validateInput() {
        if (imageUri == null) {
            Toast.makeText(this, "Vui lòng chọn ảnh bìa cho tập", Toast.LENGTH_SHORT).show();
            return false;
        }

        String volumeNumberStr = edtVolumeNumber.getText().toString().trim();
        String title = edtVolumeTitle.getText().toString().trim();
        String priceStr = edtVolumePrice.getText().toString().trim();
        String stockStr = edtVolumeStock.getText().toString().trim();

        if (volumeNumberStr.isEmpty() || title.isEmpty() || priceStr.isEmpty() || stockStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return false;
        }

        try {
            Integer.parseInt(volumeNumberStr);
            Double.parseDouble(priceStr);
            Integer.parseInt(stockStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Vui lòng nhập giá trị số hợp lệ cho Số tập, Giá và Kho.", Toast.LENGTH_LONG).show();
            return false;
        }

        return true;
    }

    private void uploadCoverAndSave() {
        progressDialog.show();
        MediaManager.get().upload(imageUri).callback(new UploadCallback() {
            @Override
            public void onSuccess(String requestId, Map resultData) {
                String coverUrl = (String) resultData.get("secure_url");
                saveVolume(coverUrl);
            }

            @Override
            public void onError(String requestId, ErrorInfo error) {
                progressDialog.dismiss();
                Toast.makeText(PostChapterPhysical.this, "Lỗi tải ảnh lên: " + error.getDescription(), Toast.LENGTH_SHORT).show();
            }
            
            @Override
            public void onStart(String requestId) { }

            @Override
            public void onProgress(String requestId, long bytes, long totalBytes) { }

            @Override
            public void onReschedule(String requestId, ErrorInfo error) { }
        }).dispatch();
    }

    private void saveVolume(String coverUrl) {
        String volumeNumberStr = edtVolumeNumber.getText().toString().trim();
        String title = edtVolumeTitle.getText().toString().trim();
        String priceStr = edtVolumePrice.getText().toString().trim();
        String stockStr = edtVolumeStock.getText().toString().trim();

        Map<String, Object> volumeData = new HashMap<>();
        volumeData.put("volumeNumber", Integer.parseInt(volumeNumberStr));
        volumeData.put("title", title);
        volumeData.put("price", Double.parseDouble(priceStr));
        volumeData.put("stock", Integer.parseInt(stockStr));
        volumeData.put("coverUrl", coverUrl);
        volumeData.put("createdAt", new Date());

        db.collection("story").document(storyId).collection("Volumes")
                .add(volumeData)
                .addOnSuccessListener(documentReference -> {
                    String newVolumeId = documentReference.getId(); // Get the new volume ID

                    db.collection("story").document(storyId).get()
                        .addOnSuccessListener(storySnapshot -> {
                            String storyName = "Một truyện";
                            if (storySnapshot.exists() && storySnapshot.contains("name")) {
                                storyName = storySnapshot.getString("name");
                            }
                            createNotificationForNewVolume(storyName, volumeNumberStr, title, coverUrl, newVolumeId);
                        })
                        .addOnFailureListener(e -> {
                            createNotificationForNewVolume("Một truyện", volumeNumberStr, title, coverUrl, newVolumeId);
                        });

                    progressDialog.dismiss();
                    Toast.makeText(PostChapterPhysical.this, "Đăng tập mới thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(PostChapterPhysical.this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void createNotificationForNewVolume(String storyName, String volumeNumber, String volumeTitle, String volumeCoverUrl, String volumeId) {
        Map<String, Object> notificationData = new HashMap<>();
        notificationData.put("title", "Tập Mới!");
        notificationData.put("message", storyName + " vừa có tập mới: Tập " + volumeNumber + " - " + volumeTitle);
        notificationData.put("storyId", storyId);
        notificationData.put("volumeId", volumeId); // Add volumeId
        notificationData.put("coverUrl", volumeCoverUrl);
        notificationData.put("type", "NEW_VOLUME");
        notificationData.put("timestamp", FieldValue.serverTimestamp());

        db.collection("notifications")
                .add(notificationData)
                .addOnSuccessListener(aVoid -> Log.d("PostChapterPhysical", "Notification created for new volume in story: " + storyId))
                .addOnFailureListener(e -> Log.w("PostChapterPhysical", "Failed to create notification for new volume in story: " + storyId, e));
    }
}
