package com.example.magoze_app.ui.admin.story;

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
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UpdateInfoStory extends AppCompatActivity {

    public static final String EXTRA_STORY_ID = "STORY_ID";

    private EditText edtTenTruyen, edtTacGia, edtTheLoai, edtGioiThieu;
    private ImageView imgCover, btnBack;
    private Button btnDangTai, btnUploadImage;

    private FirebaseFirestore db;
    private FirebaseStorage storage;

    private String storyId;
    private Uri newImageUri;
    private String existingImageUrl;

    // Danh sách thể loại để chọn
    private final String[] allGenres = {"Action", "Adventure", "Comedy", "Drama", "Ecchi", "Fantasy", "Gender Bender", "Harem", "Historical", "Horror", "Isekai", "Magic", "Martial Arts", "Mecha", "Mystery", "Psychological", "Romance", "School Life", "Sci-Fi", "Seinen", "Shoujo", "Shounen", "Slice of Life", "Sports", "Supernatural", "Thriller"};

    private final ArrayList<String> selectedGenres = new ArrayList<>();

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    newImageUri = result.getData().getData();
                    imgCover.setImageURI(newImageUri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.update_info_story);

        storyId = getIntent().getStringExtra(EXTRA_STORY_ID);
        if (storyId == null) {
            Toast.makeText(this, "Lỗi: Không có ID truyện", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();

        setupListeners();
        loadExistingStoryData();
    }

    private void initViews() {
        edtTenTruyen = findViewById(R.id.edt_ten_truyen_update_info_story);
        edtTacGia = findViewById(R.id.edt_tac_gia_update_info_story);
        edtTheLoai = findViewById(R.id.edt_the_loai_update_info_story);
        edtGioiThieu = findViewById(R.id.edt_gioi_thieu_update_info_story);
        imgCover = findViewById(R.id.img_cover_update_info_story);
        btnBack = findViewById(R.id.btn_back_update_info_story);
        btnUploadImage = findViewById(R.id.btn_upload_update_info_story);
        btnDangTai = findViewById(R.id.btn_dang_tai_update_info_story);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnUploadImage.setOnClickListener(v -> openImagePicker());
        btnDangTai.setOnClickListener(v -> updateStory());

        // Mở dialog chọn thể loại khi nhấn vào EditText
        edtTheLoai.setOnClickListener(v -> showGenresDialog());
    }

    private void loadExistingStoryData() {
        db.collection("story").document(storyId).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                edtTenTruyen.setText(doc.getString("name"));
                edtTacGia.setText(doc.getString("author"));
                edtGioiThieu.setText(doc.getString("intro"));

                existingImageUrl = doc.getString("coverUrl");
                if (existingImageUrl != null) {
                    Glide.with(this).load(existingImageUrl).into(imgCover);
                }

                Object genresObj = doc.get("genres");
                if (genresObj instanceof List) {
                    List<String> genresList = (List<String>) genresObj;
                    if (genresList != null && !genresList.isEmpty()) {
                        selectedGenres.clear();
                        selectedGenres.addAll(genresList);
                        edtTheLoai.setText(String.join(", ", genresList));
                    }
                }
            }
        }).addOnFailureListener(e -> Toast.makeText(this, "Lỗi tải dữ liệu: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    private void showGenresDialog() {
        boolean[] checkedItems = new boolean[allGenres.length];
        // Đánh dấu các thể loại đã được chọn từ trước
        for (int i = 0; i < allGenres.length; i++) {
            if (selectedGenres.contains(allGenres[i])) {
                checkedItems[i] = true;
            }
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Chọn thể loại")
                .setMultiChoiceItems(allGenres, checkedItems, (dialog, which, isChecked) -> {
                    String selectedGenre = allGenres[which];
                    if (isChecked) {
                        if (!selectedGenres.contains(selectedGenre)) {
                            selectedGenres.add(selectedGenre);
                        }
                    } else {
                        selectedGenres.remove(selectedGenre);
                    }
                })
                .setPositiveButton("OK", (dialog, which) -> {
                    edtTheLoai.setText(String.join(", ", selectedGenres));
                })
                .setNegativeButton("Hủy", null);

        builder.create().show();
    }

    private void updateStory() {
        if (newImageUri != null) {
            uploadNewImageAndUpdate();
        } else {
            saveStoryChanges(existingImageUrl);
        }
    }

    private void uploadNewImageAndUpdate() {
        StorageReference storageRef = storage.getReference().child("stories/" + storyId + "/cover.jpg");
        storageRef.putFile(newImageUri)
                .addOnSuccessListener(taskSnapshot -> storageRef.getDownloadUrl()
                        .addOnSuccessListener(uri -> saveStoryChanges(uri.toString())))
                .addOnFailureListener(e -> Toast.makeText(this, "Lỗi tải ảnh mới: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void saveStoryChanges(String imageUrl) {
        String name = edtTenTruyen.getText().toString().trim();
        String author = edtTacGia.getText().toString().trim();
        String intro = edtGioiThieu.getText().toString().trim();
        
        if (name.isEmpty() || author.isEmpty() || intro.isEmpty() || imageUrl == null) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> storyData = new HashMap<>();
        storyData.put("name", name);
        storyData.put("author", author);
        storyData.put("intro", intro);
        storyData.put("coverUrl", imageUrl);
        storyData.put("genres", selectedGenres); // Lưu lại danh sách thể loại đã chọn

        db.collection("story").document(storyId)
                .update(storyData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Cập nhật truyện thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Lỗi cập nhật: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
