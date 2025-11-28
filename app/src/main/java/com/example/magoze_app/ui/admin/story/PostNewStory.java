package com.example.magoze_app.ui.admin.story;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.example.magoze_app.R;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PostNewStory extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;

    private ImageView ivBack, ivCover;
    private EditText etName, etAuthor, etGenre, etIntro;
    private Button btnSubmit, btnUploadImage;

    private Uri imageUri;
    private FirebaseFirestore db;
    private ProgressDialog progressDialog;

    private final String[] allGenres = {"Action", "Adventure", "Comedy", "Drama", "Ecchi", "Fantasy", "Gender Bender", "Harem", "Historical", "Horror", "Isekai", "Magic", "Martial Arts", "Mecha", "Mystery", "Psychological", "Romance", "School Life", "Sci-Fi", "Seinen", "Shoujo", "Shounen", "Slice of Life", "Sports", "Supernatural", "Thriller"};
    private final ArrayList<String> selectedGenres = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.post_new_story);

        db = FirebaseFirestore.getInstance();

        try {
            Map config = new HashMap();
            config.put("cloud_name", "dnooll9f9");
            config.put("api_key", "142193593743132");
            config.put("api_secret", "F2paapJuk6x2MU7oe7FDUPgh4zQ");
            MediaManager.init(this, config);
        } catch (Exception e) {
            // Đã init rồi
        }

        initViews();
        setupListeners();
    }

    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        ivCover = findViewById(R.id.iv_cover);

        etName = findViewById(R.id.edt_ten_truyen);
        etAuthor = findViewById(R.id.edt_tac_gia);
        etGenre = findViewById(R.id.edt_the_loai);
        etIntro = findViewById(R.id.edt_gioi_thieu);

        btnSubmit = findViewById(R.id.btn_submit);
        btnUploadImage = findViewById(R.id.btn_upload_image);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Đang xử lý...");
        progressDialog.setCancelable(false);
    }

    private void setupListeners() {
        ivBack.setOnClickListener(v -> finish());
        btnUploadImage.setOnClickListener(v -> openFileChooser());
        etGenre.setOnClickListener(v -> showGenresDialog());

        btnSubmit.setOnClickListener(v -> {
            if (validateInput()) {
                uploadImageToCloudinary();
            }
        });
    }

    private void showGenresDialog() {
        boolean[] checkedItems = new boolean[allGenres.length];
        for (int i = 0; i < allGenres.length; i++) {
            checkedItems[i] = selectedGenres.contains(allGenres[i]);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Chọn thể loại")
                .setMultiChoiceItems(allGenres, checkedItems, (dialog, which, isChecked) -> {
                    if (isChecked) {
                        selectedGenres.add(allGenres[which]);
                    } else {
                        selectedGenres.remove(allGenres[which]);
                    }
                })
                .setPositiveButton("OK", (dialog, which) -> {
                    etGenre.setText(String.join(", ", selectedGenres));
                })
                .setNegativeButton("Hủy", null);
        builder.create().show();
    }

    private void openFileChooser() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            Glide.with(this).load(imageUri).into(ivCover);
        }
    }

    private boolean validateInput() {
        if (etName.getText().toString().trim().isEmpty()) {
            etName.setError("Tên truyện không được để trống");
            return false;
        }
        if (etAuthor.getText().toString().trim().isEmpty()) {
            etAuthor.setError("Tác giả không được để trống");
            return false;
        }
        if (selectedGenres.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn ít nhất một thể loại", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (imageUri == null) {
            Toast.makeText(this, "Vui lòng chọn ảnh bìa", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void uploadImageToCloudinary() {
        progressDialog.show();

        MediaManager.get().upload(imageUri)
                .callback(new UploadCallback() {
                    @Override
                    public void onSuccess(String requestId, Map resultData) {
                        String coverUrl = (String) resultData.get("secure_url");
                        saveStoryToFirestore(coverUrl);
                    }

                    @Override
                    public void onError(String requestId, ErrorInfo error) {
                        progressDialog.dismiss();
                        Toast.makeText(PostNewStory.this, "Lỗi upload ảnh: " + error.getDescription(), Toast.LENGTH_SHORT).show();
                    }

                    @Override public void onStart(String requestId) { }
                    @Override public void onProgress(String requestId, long bytes, long totalBytes) { }
                    @Override public void onReschedule(String requestId, ErrorInfo error) { }
                })
                .dispatch();
    }

    private void saveStoryToFirestore(String coverUrl) {
        String name = etName.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String intro = etIntro.getText().toString().trim();

        Map<String, Object> storyData = new HashMap<>();
        storyData.put("name", name);
        storyData.put("author", author);
        storyData.put("intro", intro);
        storyData.put("coverUrl", coverUrl);
        storyData.put("genres", selectedGenres);
        storyData.put("createdAt", FieldValue.serverTimestamp());
        storyData.put("views", 0);
        storyData.put("purchases", 0);

        db.collection("story")
                .add(storyData)
                .addOnSuccessListener(documentReference -> {
                    String newStoryId = documentReference.getId();
                    createInitialSubCollections(newStoryId);

                    // Create notification
                    createNotificationForNewStory(newStoryId, name, coverUrl);

                    progressDialog.dismiss();
                    Toast.makeText(PostNewStory.this, "Đăng truyện thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(PostNewStory.this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void createNotificationForNewStory(String storyId, String storyName, String coverUrl) {
        Map<String, Object> notificationData = new HashMap<>();
        notificationData.put("title", "Truyện Mới!");
        notificationData.put("message", "Một truyện mới vừa được đăng: " + storyName);
        notificationData.put("storyId", storyId);
        notificationData.put("coverUrl", coverUrl);
        notificationData.put("type", "NEW_STORY");
        notificationData.put("timestamp", FieldValue.serverTimestamp());

        db.collection("notifications")
                .add(notificationData)
                .addOnSuccessListener(aVoid -> {
                    Log.d("PostNewStory", "Notification created for new story: " + storyId);
                })
                .addOnFailureListener(e -> {
                    Log.w("PostNewStory", "Failed to create notification for story: " + storyId, e);
                });
    }


    private void createInitialSubCollections(String storyId) {
        Map<String, Object> initData = new HashMap<>();
        initData.put("createdAt", FieldValue.serverTimestamp());

        db.collection("story").document(storyId)
          .collection("Chapters").document("_init")
          .set(initData);

        db.collection("story").document(storyId)
          .collection("Volumes").document("_init")
          .set(initData);
    }
}
