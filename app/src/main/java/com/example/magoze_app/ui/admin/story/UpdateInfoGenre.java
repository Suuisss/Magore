package com.example.magoze_app.ui.admin.story;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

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
import java.util.Locale;

public class UpdateInfoGenre extends AppCompatActivity {

    public static final String EXTRA_STORY_ID = "STORY_ID";

    private EditText edtSearch;
    private Flow flowGenres;
    private Button btnSave;
    private ImageView btnBack;
    private ConstraintLayout genreContainer;

    private FirebaseFirestore db;
    private String storyId;

    private List<Genre> allGenres = new ArrayList<>();
    private List<String> selectedGenreIds = new ArrayList<>();
    private List<Chip> currentChipViews = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.update_info_genre);

        storyId = getIntent().getStringExtra(EXTRA_STORY_ID);
        if (storyId == null) {
            Toast.makeText(this, "Lỗi: Không có ID truyện", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        db = FirebaseFirestore.getInstance();

        loadAllGenres();
        setupListeners();
    }

    private void initViews() {
        edtSearch = findViewById(R.id.edt_search_update_info_genre);
        flowGenres = findViewById(R.id.flow_genres_update_info_genre);
        btnSave = findViewById(R.id.btn_save_update_info_genre);
        btnBack = findViewById(R.id.btn_back_update_info_genre);
        genreContainer = findViewById(R.id.layout_update_info_genre);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> saveChanges());

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterGenres(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void loadAllGenres() {
        db.collection("genres").get().addOnSuccessListener(queryDocumentSnapshots -> {
            allGenres.clear();
            for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                Genre genre = doc.toObject(Genre.class);
                genre.setId(doc.getId());
                allGenres.add(genre);
            }
            loadCurrentStoryGenres();
        });
    }

    private void loadCurrentStoryGenres() {
        db.collection("stories").document(storyId).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                List<String> genres = (List<String>) doc.get("genres");
                if (genres != null) {
                    selectedGenreIds.clear();
                    selectedGenreIds.addAll(genres);
                    updateGenreFlow(selectedGenreIds);
                }
            }
        });
    }

    private void updateGenreFlow(List<String> genreIdsToShow) {
        for (Chip chip : currentChipViews) {
            genreContainer.removeView(chip);
        }
        currentChipViews.clear();

        int[] chipIds = new int[genreIdsToShow.size()];
        for (int i = 0; i < genreIdsToShow.size(); i++) {
            String id = genreIdsToShow.get(i);
            String name = findGenreNameById(id);
            if (name != null) {
                Chip chip = createChip(name, id);
                chip.setId(View.generateViewId());
                genreContainer.addView(chip);
                chipIds[i] = chip.getId();
                currentChipViews.add(chip);
            }
        }
        flowGenres.setReferencedIds(chipIds);
    }

    private String findGenreNameById(String id) {
        for (Genre g : allGenres) {
            if (g.getId().equals(id)) return g.getName();
        }
        return null;
    }

    private Chip createChip(String name, String id) {
        Chip chip = new Chip(this);
        chip.setText(name);
        chip.setCloseIconVisible(true);
        chip.setOnCloseIconClickListener(v -> {
            selectedGenreIds.remove(id);
            updateGenreFlow(selectedGenreIds);
        });
        return chip;
    }

    private void filterGenres(String query) {
        query = query.toLowerCase(Locale.ROOT);
        List<String> filteredIds = new ArrayList<>();
        for (Genre g : allGenres) {
            if (g.getName().toLowerCase(Locale.ROOT).contains(query)) {
                filteredIds.add(g.getId());
            }
        }

        List<String> combined = new ArrayList<>(selectedGenreIds);
        for (String id : filteredIds) {
            if (!combined.contains(id)) combined.add(id);
        }

        updateGenreFlow(combined);
    }

    private void saveChanges() {
        btnSave.setEnabled(false);
        db.collection("stories").document(storyId)
                .update("genres", selectedGenreIds)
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
