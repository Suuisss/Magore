package com.example.magoze_app.ui.admin.story;

import android.app.ProgressDialog;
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
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.example.magoze_app.R;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class UpdateChapterPhysical extends AppCompatActivity {

    public static final String EXTRA_STORY_ID = "STORY_ID";
    public static final String EXTRA_VOLUME_ID = "VOLUME_ID";

    private EditText edtVolumeNumber, edtVolumeTitle, edtVolumePrice, edtVolumeStock;
    private ImageView ivCover, btnBack;
    private Button btnUpdateVolume;

    private FirebaseFirestore db;
    private String storyId, volumeId;
    private Uri newImageUri;
    private String existingImageUrl;
    private ProgressDialog progressDialog;

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                    newImageUri = result.getData().getData();
                    ivCover.setImageURI(newImageUri);
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.update_chapter_physical);

        db = FirebaseFirestore.getInstance();

        storyId = getIntent().getStringExtra(EXTRA_STORY_ID);
        volumeId = getIntent().getStringExtra(EXTRA_VOLUME_ID);

        if (storyId == null || volumeId == null) {
            Toast.makeText(this, "Lỗi: Không có ID truyện hoặc tập", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupListeners();
        loadVolumeData();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back_update_chapter_physical);
        ivCover = findViewById(R.id.iv_cover_update_chapter_physical);
        edtVolumeNumber = findViewById(R.id.edt_volume_number_update_chapter_physical);
        edtVolumeTitle = findViewById(R.id.edt_volume_title_update_chapter_physical);
        edtVolumePrice = findViewById(R.id.edt_volume_price_update_chapter_physical);
        edtVolumeStock = findViewById(R.id.edt_volume_stock_update_chapter_physical);
        btnUpdateVolume = findViewById(R.id.btn_update_volume_update_chapter_physical);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Đang cập nhật...");
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        ivCover.setOnClickListener(v -> openImagePicker());
        btnUpdateVolume.setOnClickListener(v -> {
            if (newImageUri != null) {
                uploadCoverAndUpdate();
            } else {
                updateVolume(existingImageUrl);
            }
        });
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    private void loadVolumeData() {
        db.collection("story").document(storyId).collection("Volumes").document(volumeId).get()
            .addOnSuccessListener(doc -> {
                if (doc.exists()) {
                    edtVolumeNumber.setText(String.valueOf(doc.getLong("volumeNumber")));
                    edtVolumeTitle.setText(doc.getString("title"));
                    edtVolumePrice.setText(String.valueOf(doc.getDouble("price")));
                    edtVolumeStock.setText(String.valueOf(doc.getLong("stock")));
                    existingImageUrl = doc.getString("coverUrl");
                    if (existingImageUrl != null) {
                        Glide.with(this).load(existingImageUrl).into(ivCover);
                    }
                }
            });
    }

    private void uploadCoverAndUpdate() {
        progressDialog.show();
        MediaManager.get().upload(newImageUri).callback(new UploadCallback() {
            @Override
            public void onSuccess(String requestId, Map resultData) {
                String newCoverUrl = (String) resultData.get("secure_url");
                updateVolume(newCoverUrl);
            }

            @Override
            public void onError(String requestId, ErrorInfo error) {
                progressDialog.dismiss();
                Toast.makeText(UpdateChapterPhysical.this, "Lỗi tải ảnh lên: " + error.getDescription(), Toast.LENGTH_SHORT).show();
            }

            @Override public void onStart(String requestId) { }
            @Override public void onProgress(String requestId, long bytes, long totalBytes) { }
            @Override public void onReschedule(String requestId, ErrorInfo error) { }
        }).dispatch();
    }

    private void updateVolume(String coverUrl) {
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

        db.collection("story").document(storyId).collection("Volumes").document(volumeId)
                .update(volumeData)
                .addOnSuccessListener(aVoid -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
