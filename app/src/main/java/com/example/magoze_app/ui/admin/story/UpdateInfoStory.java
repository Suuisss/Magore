package com.example.magoze_app.ui.admin.story;

import android.app.DatePickerDialog;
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
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class UpdateInfoStory extends AppCompatActivity {

    public static final String EXTRA_STORY_ID = "STORY_ID";

    private EditText edtTenTruyen, edtTacGia, edtTheLoai, edtGioiThieu, edtGiaBan, edtSoLuong, edtNgayPhatHanh;
    private ImageView imgCover, btnBack;
    private Button btnDangTai, btnUploadImage;

    private FirebaseFirestore db;
    private FirebaseStorage storage;

    private String storyId;
    private Uri newImageUri;
    private String existingImageUrl;
    private ArrayList<String> selectedGenreIds = new ArrayList<>();
    private final Calendar myCalendar = Calendar.getInstance();

    // Launcher chọn ảnh
    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    newImageUri = result.getData().getData();
                    imgCover.setImageURI(newImageUri);
                }
            });

    // Launcher chọn thể loại
    private final ActivityResultLauncher<Intent> chooseGenreLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedGenreIds = result.getData().getStringArrayListExtra(ChooseGenre.EXTRA_SELECTED_GENRE_IDS);
                    if (selectedGenreIds != null) {
                        edtTheLoai.setText("Đã chọn " + selectedGenreIds.size() + " thể loại");
                    }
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
        edtGiaBan = findViewById(R.id.edt_gia_ban_update_info_story);
        edtSoLuong = findViewById(R.id.edt_so_luong_update_info_story);
        edtNgayPhatHanh = findViewById(R.id.edt_ngay_phat_hanh_update_info_story);
        imgCover = findViewById(R.id.img_cover_update_info_story);
        btnBack = findViewById(R.id.btn_back_update_info_story);
        btnUploadImage = findViewById(R.id.btn_upload_update_info_story);
        btnDangTai = findViewById(R.id.btn_dang_tai_update_info_story);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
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

                if (doc.getDate("releaseDate") != null) {
                    myCalendar.setTime(doc.getDate("releaseDate"));
                    updateLabel();
                }

                existingImageUrl = doc.getString("coverUrl");
                selectedGenreIds = (ArrayList<String>) doc.get("genreIds");
                if (selectedGenreIds != null) {
                    edtTheLoai.setText("Đã chọn " + selectedGenreIds.size() + " thể loại");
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
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        edtNgayPhatHanh.setText(sdf.format(myCalendar.getTime()));
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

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
                .addOnSuccessListener(taskSnapshot -> storageRef.getDownloadUrl()
                        .addOnSuccessListener(uri -> saveStoryChanges(uri.toString())))
                .addOnFailureListener(e -> Toast.makeText(this, "Lỗi tải ảnh mới: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void saveStoryChanges(String imageUrl) {
        String name = edtTenTruyen.getText().toString().trim();
        String author = edtTacGia.getText().toString().trim();
        String desc = edtGioiThieu.getText().toString().trim();
        String priceStr = edtGiaBan.getText().toString().trim();
        String qtyStr = edtSoLuong.getText().toString().trim();

        if (name.isEmpty() || author.isEmpty() || desc.isEmpty() ||
                priceStr.isEmpty() || qtyStr.isEmpty() || imageUrl == null || selectedGenreIds.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> storyData = new HashMap<>();
        storyData.put("name", name);
        storyData.put("author", author);
        storyData.put("description", desc);
        storyData.put("coverUrl", imageUrl);
        storyData.put("genreIds", selectedGenreIds);
        storyData.put("price", Double.parseDouble(priceStr));
        storyData.put("quantity", Long.parseLong(qtyStr));
        storyData.put("releaseDate", myCalendar.getTime());

        db.collection("stories").document(storyId)
                .update(storyData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Cập nhật truyện thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Lỗi cập nhật: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
