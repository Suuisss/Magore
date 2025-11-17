package com.example.magoze_app.ui.admin.story;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.helper.widget.Flow;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.example.magoze_app.R;
// import com.bumptech.glide.Glide; // Bỏ comment khi bạn thêm thư viện Glide
import com.google.android.material.chip.Chip;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldPath;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StoryAfterPost extends AppCompatActivity {

    // Views
    private ImageView btnBack, btnEdit, imgCover;
    private TextView tvTitle, tvStoryTitle, tvAuthor, tvSold, tvRemaining, tvReleaseDate;
    private EditText edtDescription;
    private Flow flowGenres;
    private Button btnEbook, btnPhysical;
    private ConstraintLayout parentLayout; // Thêm layout cha để quản lý Chip

    private FirebaseFirestore db;
    private String storyId;
    private List<Chip> currentGenreChips = new ArrayList<>(); // Danh sách để theo dõi Chip

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.story_after_post);

        storyId = getIntent().getStringExtra("STORY_ID");

        initViews();
        db = FirebaseFirestore.getInstance();

        setupListeners();

        if (storyId != null) {
            loadStoryDetails();
        } else {
            Toast.makeText(this, "Lỗi: Không tìm thấy truyện", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back_story_after_post);
        btnEdit = findViewById(R.id.btn_edit_story_after_post);
        imgCover = findViewById(R.id.img_cover_story_after_post);
        tvTitle = findViewById(R.id.tv_title_story_after_post);
        tvStoryTitle = findViewById(R.id.tv_story_title_story_after_post);
        tvAuthor = findViewById(R.id.tv_author_story_after_post);
        flowGenres = findViewById(R.id.flow_genres_story_after_post);
        tvSold = findViewById(R.id.tv_sold_story_after_post);
        tvRemaining = findViewById(R.id.tv_remaining_story_after_post);
        tvReleaseDate = findViewById(R.id.tv_release_date_story_after_post);
        edtDescription = findViewById(R.id.edt_description_story_after_post);
        btnEbook = findViewById(R.id.btn_ebook_story_after_post);
        btnPhysical = findViewById(R.id.btn_physical_story_after_post);
        parentLayout = findViewById(R.id.layout_story_after_post); // Layout gốc
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, UpdateInfoStory.class);
            intent.putExtra("STORY_ID", storyId);
            startActivity(intent);
        });
        btnEbook.setOnClickListener(v -> {
            // TODO: Chuyển DigitalVersion thành Activity nếu cần
        });
        btnPhysical.setOnClickListener(v -> {
            // TODO: Chuyển PhysicalVersion thành Activity nếu cần
        });
    }

    private void loadStoryDetails() {
        db.collection("stories").document(storyId).get().addOnSuccessListener(doc -> {
            if (!doc.exists()) return;

            tvTitle.setText(doc.getString("name"));
            tvStoryTitle.setText(doc.getString("name"));
            tvAuthor.setText(doc.getString("author"));
            edtDescription.setText(doc.getString("description"));
            edtDescription.setEnabled(false);

            // if (doc.getString("coverUrl") != null) {
            //     Glide.with(this).load(doc.getString("coverUrl")).into(imgCover);
            // }

            Date createdAt = doc.getDate("createdAt");
            if (createdAt != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                tvReleaseDate.setText(sdf.format(createdAt));
            }

            List<String> genreIds = (List<String>) doc.get("genreIds");
            if (genreIds != null && !genreIds.isEmpty()) {
                loadAndDisplayGenres(genreIds);
            }
        });
    }

    // SỬA LỖI: Viết lại logic hiển thị Chip cho Flow
    private void loadAndDisplayGenres(List<String> genreIds) {
        db.collection("genres").whereIn(FieldPath.documentId(), genreIds).get().addOnSuccessListener(querySnapshot -> {
            // 1. Xóa các Chip cũ khỏi layout cha
            for (Chip chip : currentGenreChips) {
                parentLayout.removeView(chip);
            }
            currentGenreChips.clear();

            // 2. Tạo mảng ID cho Flow
            int[] newChipIds = new int[querySnapshot.size()];
            int i = 0;

            // 3. Tạo và thêm Chip mới
            for (DocumentSnapshot genreDoc : querySnapshot.getDocuments()) {
                Chip chip = new Chip(this);
                chip.setText(genreDoc.getString("name"));
                chip.setId(View.generateViewId()); // Gán ID tự động
                parentLayout.addView(chip);
                newChipIds[i] = chip.getId();
                currentGenreChips.add(chip);
                i++;
            }

            // 4. Cập nhật Flow để sắp xếp các Chip
            flowGenres.setReferencedIds(newChipIds);
        });
    }
}
