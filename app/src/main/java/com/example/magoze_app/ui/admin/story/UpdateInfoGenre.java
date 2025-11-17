package com.example.magoze_app.ui.admin.story;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.helper.widget.Flow;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.example.magoze_app.R;
import com.example.magoze_app.model.Genre;
import com.google.android.material.chip.Chip;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class UpdateInfoGenre extends AppCompatActivity {

    private EditText edtSearch;
    private Flow flowGenres;
    private Button btnSave;
    private ImageView btnBack;
    private ConstraintLayout parentLayout;

    private FirebaseFirestore db;
    private String storyId;
    private ArrayList<String> selectedGenreIds = new ArrayList<>();
    private List<Genre> allGenres = new ArrayList<>();
    private List<Chip> currentChipViews = new ArrayList<>(); // Thêm danh sách để theo dõi các Chip

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.update_info_genre);

        storyId = getIntent().getStringExtra("STORY_ID");
        if (storyId == null) {
            Toast.makeText(this, "Lỗi: Không có ID truyện", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        db = FirebaseFirestore.getInstance();

        // Tải tất cả thể loại trước, sau đó mới tải thể loại của truyện
        loadAllGenres();

        setupListeners();
    }

    private void initViews() {
        edtSearch = findViewById(R.id.edt_search_update_info_genre);
        flowGenres = findViewById(R.id.flow_genres_update_info_genre);
        btnSave = findViewById(R.id.btn_save_update_info_genre);
        btnBack = findViewById(R.id.btn_back_update_info_genre);
        parentLayout = findViewById(R.id.layout_update_info_genre);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveChanges());

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                 // Có thể thêm logic để hiển thị kết quả tìm kiếm ở đây
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadAllGenres() {
        db.collection("genres").get().addOnSuccessListener(queryDocumentSnapshots -> {
            for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                Genre genre = document.toObject(Genre.class);
                genre.setId(document.getId());
                allGenres.add(genre);
            }
            // Sau khi có danh sách tất cả thể loại, mới tải thể loại của truyện
            loadCurrentStoryGenres();
        });
    }

    private void loadCurrentStoryGenres() {
        db.collection("stories").document(storyId).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                List<String> genreIds = (List<String>) documentSnapshot.get("genreIds");
                if (genreIds != null) {
                    selectedGenreIds.addAll(genreIds);
                    updateGenreFlow();
                }
            }
        });
    }

    // SỬA LỖI: Viết lại hoàn toàn phương thức này
    private void updateGenreFlow() {
        // 1. Xóa các Chip cũ khỏi layout cha
        for (Chip chip : currentChipViews) {
            parentLayout.removeView(chip);
        }
        currentChipViews.clear();

        // 2. Tạo một mảng để giữ ID của các Chip mới
        int[] newChipIds = new int[selectedGenreIds.size()];

        // 3. Tạo các Chip mới, thêm vào layout và thu thập ID của chúng
        for (int i = 0; i < selectedGenreIds.size(); i++) {
            String genreId = selectedGenreIds.get(i);
            String genreName = findGenreNameById(genreId);

            if (genreName != null) {
                Chip chip = createGenreChip(genreName, genreId);
                chip.setId(View.generateViewId()); // Tạo ID tự động
                parentLayout.addView(chip); // Thêm Chip vào layout cha (ConstraintLayout)
                newChipIds[i] = chip.getId(); // Lưu lại ID
                currentChipViews.add(chip); // Theo dõi Chip để xóa sau
            }
        }

        // 4. Ra lệnh cho Flow sắp xếp các Chip dựa trên ID của chúng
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

    private Chip createGenreChip(String name, final String id) {
        Chip chip = new Chip(this);
        chip.setText(name);
        chip.setCloseIconVisible(true);
        chip.setOnCloseIconClickListener(v -> {
            selectedGenreIds.remove(id);
            updateGenreFlow(); // Gọi lại để cập nhật giao diện
        });
        return chip;
    }

    private void saveChanges() {
        btnSave.setEnabled(false);
        db.collection("stories").document(storyId)
                .update("genreIds", selectedGenreIds)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Cập nhật thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    btnSave.setEnabled(true);
                });
    }
}
