package com.example.magoze_app.ui.admin.story;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.helper.widget.Flow;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.example.magoze_app.R;
import com.example.magoze_app.model.Genre;
import com.google.android.material.chip.Chip;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PostNewStory extends AppCompatActivity {

    // Views
    private EditText etName, etAuthor, etIntro;
    private ImageView ivCover, ivBack;
    private Button btnSubmit;
    private TextView tvEditGenres;
    private Flow flowGenres;
    private ConstraintLayout genreContainer;

    // Firebase
    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private FirebaseAuth mAuth;

    private Uri imageUri;
    private ArrayList<String> selectedGenreIds = new ArrayList<>();
    private List<Genre> allGenres = new ArrayList<>();
    private List<Chip> currentChipViews = new ArrayList<>();

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                    imageUri = result.getData().getData();
                    ivCover.setImageURI(imageUri);
                }
            });

    private final ActivityResultLauncher<Intent> chooseGenreLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    selectedGenreIds = result.getData().getStringArrayListExtra(ChooseGenre.EXTRA_SELECTED_GENRE_IDS);
                    updateGenreFlow();
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.post_new_story);

        initViews();
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
        mAuth = FirebaseAuth.getInstance();

        loadAllGenres();
        setupListeners();
    }

    private void initViews() {
        etName = findViewById(R.id.et_name_post_new_story);
        etAuthor = findViewById(R.id.et_author_post_new_story);
        etIntro = findViewById(R.id.et_intro_post_new_story);
        ivCover = findViewById(R.id.iv_cover_post_new_story);
        ivBack = findViewById(R.id.iv_back_post_new_story);
        btnSubmit = findViewById(R.id.btn_submit_post_new_story);
        tvEditGenres = findViewById(R.id.tv_edit_genres);
        flowGenres = findViewById(R.id.flow_genres_post_new_story);
        genreContainer = findViewById(R.id.genre_container);
    }

    private void setupListeners() {
        ivBack.setOnClickListener(v -> finish());
        ivCover.setOnClickListener(v -> openImagePicker());
        tvEditGenres.setOnClickListener(v -> openChooseGenreActivity());
        btnSubmit.setOnClickListener(v -> uploadStory());
    }

    private void loadAllGenres() {
        db.collection("genres").get().addOnSuccessListener(queryDocumentSnapshots -> {
            for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                Genre genre = document.toObject(Genre.class);
                genre.setId(document.getId());
                allGenres.add(genre);
            }
        });
    }

    private void updateGenreFlow() {
        for (Chip chip : currentChipViews) {
            genreContainer.removeView(chip);
        }
        currentChipViews.clear();

        int[] newChipIds = new int[selectedGenreIds.size()];
        for (int i = 0; i < selectedGenreIds.size(); i++) {
            String genreId = selectedGenreIds.get(i);
            String genreName = findGenreNameById(genreId);
            if (genreName != null) {
                Chip chip = new Chip(this);
                chip.setText(genreName);
                chip.setCloseIconVisible(true);
                chip.setOnCloseIconClickListener(v -> {
                    selectedGenreIds.remove(genreId);
                    updateGenreFlow();
                });
                chip.setId(View.generateViewId());
                genreContainer.addView(chip);
                newChipIds[i] = chip.getId();
                currentChipViews.add(chip);
            }
        }
        flowGenres.setReferencedIds(newChipIds);
    }

    private String findGenreNameById(String genreId) {
        for (Genre genre : allGenres) {
            if (genre.getId().equals(genreId)) {
                return genre.getName();
            }
        }
        return null;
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

    private void uploadStory() {
        String name = etName.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String intro = etIntro.getText().toString().trim();

        if (name.isEmpty() || author.isEmpty() || intro.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        if (imageUri == null) {
            Toast.makeText(this, "Vui lòng chọn ảnh bìa", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSubmit.setEnabled(false);
        Toast.makeText(this, "Đang đăng truyện...", Toast.LENGTH_SHORT).show();

        // 1. Upload ảnh lên Storage
        String fileName = UUID.randomUUID().toString();
        StorageReference storageRef = storage.getReference().child("story_covers/" + fileName);

        storageRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> {
                    // 2. Lấy URL ảnh
                    storageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                        String imageUrl = uri.toString();
                        // 3. Lưu vào Firestore
                        saveStoryToFirestore(name, author, intro, imageUrl);
                    });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi khi tải ảnh: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    btnSubmit.setEnabled(true);
                });
    }

    private void saveStoryToFirestore(String name, String author, String description, String imageUrl) {
        Map<String, Object> story = new HashMap<>();
        story.put("name", name);
        story.put("author", author);
        story.put("description", description);
        story.put("image_url", imageUrl);
        story.put("genre_ids", selectedGenreIds);
        story.put("created_at", FieldValue.serverTimestamp());
        story.put("view_count", 0);
        story.put("rating", 0.0);
        
        // QUAN TRỌNG: Đánh dấu truyện này hiển thị trên Banner
        story.put("show_in_banner", true); 

        db.collection("stories").add(story)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Đăng truyện thành công!", Toast.LENGTH_SHORT).show();
                    finish(); // Đóng activity sau khi thành công
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi khi lưu dữ liệu: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    btnSubmit.setEnabled(true);
                });
    }
}
