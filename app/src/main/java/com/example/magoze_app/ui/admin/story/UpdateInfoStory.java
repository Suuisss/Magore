package com.example.magoze_app.ui.admin.story;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

// import com.bumptech.glide.Glide;
import com.example.magoze_app.R;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

// SỬA ĐỔI: Chuyển thành AppCompatActivity
public class UpdateInfoStory extends AppCompatActivity {

    // Views
    private EditText edtTenTruyen, edtTacGia, edtTheLoai, edtGioiThieu, edtGiaBan, edtSoLuong, edtNgayPhatHanh;
    private ImageView imgCover, btnBack;
    private Button btnDangTai, btnUploadImage;

    // Firebase
    private FirebaseFirestore db;
    private FirebaseStorage storage;

    private String storyId;
    private Uri newImageUri;
    private String existingImageUrl;
    private ArrayList<String> selectedGenreIds = new ArrayList<>();
    private final Calendar myCalendar = Calendar.getInstance();

    // Launcher để chọn ảnh
    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                    newImageUri = result.getData().getData();
                    imgCover.setImageURI(newImageUri);
                }
            });

    // Launcher để chọn thể loại
    private final ActivityResultLauncher<Intent> chooseGenreLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    selectedGenreIds = result.getData().getStringArrayListExtra(ChooseGenre.EXTRA_SELECTED_GENRE_IDS);
                    if (selectedGenreIds != null) {
                        edtTheLoai.setText("Đã chọn " + selectedGenreIds.size() + " thể loại");
                    }
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.update_info_story);

        storyId = getIntent().getStringExtra("STORY_ID");

        initViews();
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();

        setupListeners();

        if (storyId != null) {
            loadExistingStoryData();
        } else {
            Toast.makeText(this, "Lỗi: Không tìm thấy truyện để sửa", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        edtTenTruyen = findViewById(R.id.edt_ten_truyen_update_info_story);
        edtTacGia = findViewById(R.id.edt_tac_gia_update_info_story);
        edtTheLoai = findViewById(R.id.edt_the_loai_update_info_story);
        edtGioiThieu = findViewById(R.id.edt_gioi_thieu_update_info_story);
        edtGiaBan = findViewById(R.id.edt_gia_ban_update_info_story);
        edtSoLuong = findViewById(R.id.edt_so_luong_update_info_story);
        edtNgayPhatHanh = findViewById(R.id.edt_ngay_phat_hanh_update_info_story);
        imgCover = findViewById(R.id.img_cover_update_info_story);
        btnBack = findViewById(R.id.btn_back_update_info_story);
        btnUploadImage = findViewById(R.id.btn_upload_update_info_story);
        btnDangTai = findViewById(R.id.btn_dang_tai_update_info_story);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish()); // SỬA ĐỔI: Dùng finish() để quay lại
        btnUploadImage.setOnClickListener(v -> openImagePicker());
        edtTheLoai.setOnClickListener(v -> openChooseGenreActivity());
        edtNgayPhatHanh.setOnClickListener(v -> showDatePickerDialog());
        btnDangTai.setOnClickListener(v -> updateStory());
    }

    private void loadExistingStoryData() {
        db.collection("stories").document(storyId).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                edtTenTruyen.setText(doc.getString("name"));
                edtTacGia.setText(doc.getString("author"));
                edtGioiThieu.setText(doc.getString("description"));
                edtGiaBan.setText(String.valueOf(doc.getDouble("price")));
                edtSoLuong.setText(String.valueOf(doc.getLong("quantity")));

                Date releaseDate = doc.getDate("releaseDate");
                if (releaseDate != null) {
                    myCalendar.setTime(releaseDate);
                    updateLabel();
                }

                existingImageUrl = doc.getString("coverUrl");
                selectedGenreIds = (ArrayList<String>) doc.get("genreIds");

                if (selectedGenreIds != null) {
                    edtTheLoai.setText("Đã chọn " + selectedGenreIds.size() + " thể loại");
                }

                if (existingImageUrl != null) {
                    // Glide.with(this).load(existingImageUrl).into(imgCover);
                }
            }
        });
    }

    private void showDatePickerDialog() {
        new DatePickerDialog(this, (view, year, month, day) -> {
            myCalendar.set(Calendar.YEAR, year);
            myCalendar.set(Calendar.MONTH, month);
            myCalendar.set(Calendar.DAY_OF_MONTH, day);
            updateLabel();
        }, myCalendar.get(Calendar.YEAR), myCalendar.get(Calendar.MONTH), myCalendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateLabel() {
        String myFormat = "dd/MM/yyyy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, java.util.Locale.US);
        edtNgayPhatHanh.setText(sdf.format(myCalendar.getTime()));
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    // SỬA ĐỔI: Phương thức để mở Activity chọn thể loại
    private void openChooseGenreActivity() {
        Intent intent = new Intent(this, ChooseGenre.class);
        intent.putStringArrayListExtra(ChooseGenre.EXTRA_PRE_SELECTED_IDS, selectedGenreIds);
        chooseGenreLauncher.launch(intent);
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
                .addOnSuccessListener(taskSnapshot -> storageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    saveStoryChanges(uri.toString());
                }))
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi tải ảnh mới: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void saveStoryChanges(String imageUrl) {
        String storyName = edtTenTruyen.getText().toString().trim();
        String author = edtTacGia.getText().toString().trim();
        String description = edtGioiThieu.getText().toString().trim();
        String price = edtGiaBan.getText().toString().trim();
        String quantity = edtSoLuong.getText().toString().trim();

        if (storyName.isEmpty() || author.isEmpty() || description.isEmpty() || price.isEmpty() || quantity.isEmpty() || imageUrl == null || selectedGenreIds.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> storyData = new HashMap<>();
        storyData.put("name", storyName);
        storyData.put("author", author);
        storyData.put("description", description);
        storyData.put("coverUrl", imageUrl);
        storyData.put("genreIds", selectedGenreIds);
        storyData.put("price", Double.parseDouble(price));
        storyData.put("quantity", Long.parseLong(quantity));
        storyData.put("releaseDate", myCalendar.getTime());

        db.collection("stories").document(storyId).update(storyData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Cập nhật truyện thành công!", Toast.LENGTH_SHORT).show();
                    finish(); // SỬA ĐỔI: Dùng finish() để quay lại StoryAfterPost
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi cập nhật: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
