package com.example.magoze_app.ui.admin.story;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;
import android.view.ViewGroup;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;
import com.google.android.material.chip.Chip;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldPath;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.android.material.chip.ChipGroup;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StoryAfterPost extends AppCompatActivity {

    public static final String EXTRA_STORY_ID = "STORY_ID";

    private ImageView btnBack, btnEdit, imgCover;
    private TextView tvTitle, tvStoryTitle, tvAuthor, tvSold, tvRemaining, tvReleaseDate;
    private ChipGroup genreContainer;
    private Button btnEbook, btnPhysical;
    private List<Chip> currentGenreChips = new ArrayList<>();

    private FirebaseFirestore db;
    private String storyId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.story_after_post);

        db = FirebaseFirestore.getInstance();

        btnBack = findViewById(R.id.btn_back_story_after_post);
        btnEdit = findViewById(R.id.btn_edit_story_after_post);
        imgCover = findViewById(R.id.img_cover_story_after_post);
        tvTitle = findViewById(R.id.tv_title_story_after_post);
        tvStoryTitle = findViewById(R.id.tv_story_title_story_after_post);
        tvAuthor = findViewById(R.id.tv_author_story_after_post);
        genreContainer = findViewById(R.id.genre_container);
        tvSold = findViewById(R.id.tv_sold_story_after_post);
        tvRemaining = findViewById(R.id.tv_remaining_story_after_post);
        tvReleaseDate = findViewById(R.id.tv_release_date_story_after_post);
        btnEbook = findViewById(R.id.btn_ebook_story_after_post);
        btnPhysical = findViewById(R.id.btn_physical_story_after_post);

        storyId = getIntent().getStringExtra(EXTRA_STORY_ID);
        if (storyId == null) {
            Toast.makeText(this, "Lỗi: Không tìm thấy truyện", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupListeners();
        loadStoryDetails();
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, UpdateInfoStory.class);
            intent.putExtra(UpdateInfoStory.EXTRA_STORY_ID, storyId);
            startActivity(intent);
        });

        btnEbook.setOnClickListener(v -> {
            Intent intent = new Intent(this, DigitalVersion.class);
            intent.putExtra(DigitalVersion.EXTRA_STORY_ID, storyId);
            startActivity(intent);
        });

        btnPhysical.setOnClickListener(v -> {
            Intent intent = new Intent(this, PhysicalVersion.class);
            intent.putExtra(PhysicalVersion.EXTRA_STORY_ID, storyId);
            startActivity(intent);
        });
    }

    private void loadStoryDetails() {
        db.collection("stories").document(storyId).get().addOnSuccessListener(doc -> {
            if (doc == null || !doc.exists()) return;

            tvTitle.setText(doc.getString("title"));
            tvStoryTitle.setText(doc.getString("title"));
            tvAuthor.setText(doc.getString("author"));

            String coverUrl = doc.getString("coverUrl");
            if (coverUrl != null) {
                Glide.with(this).load(coverUrl).into(imgCover);
            }

            Date createdAt = doc.getDate("createdAt");
            if (createdAt != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                tvReleaseDate.setText(sdf.format(createdAt));
            }

            List<String> genreIds = (List<String>) doc.get("genres");
            if (genreIds != null && !genreIds.isEmpty()) {
                loadAndDisplayGenres(genreIds);
            }
        });
    }

    private void loadAndDisplayGenres(List<String> genreIds) {
        db.collection("genres").whereIn(FieldPath.documentId(), genreIds).get().addOnSuccessListener(querySnapshot -> {
            // Xóa chip cũ
            for (Chip chip : currentGenreChips) {
                genreContainer.removeView(chip);
            }
            currentGenreChips.clear();

            for (DocumentSnapshot genreDoc : querySnapshot.getDocuments()) {
                Chip chip = new Chip(this);
                chip.setText(genreDoc.getString("name"));
                chip.setClickable(false);
                genreContainer.addView(chip);
                currentGenreChips.add(chip);
            }
        });
    }
}
