package com.example.magoze_app.ui.admin.story;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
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

public class ChooseGenre extends AppCompatActivity {

    public static final String EXTRA_PRE_SELECTED_IDS = "PRE_SELECTED_IDS";
    public static final String EXTRA_SELECTED_GENRE_IDS = "SELECTED_GENRE_IDS";

    private EditText edtSearch;
    private Flow flowGenres;
    private Button btnConfirm;
    private ImageView btnBack;
    private ConstraintLayout parentLayout;

    private FirebaseFirestore db;
    private List<Genre> allGenres = new ArrayList<>();
    private ArrayList<String> selectedGenreIds = new ArrayList<>();
    private List<Chip> currentChipViews = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.choose_genre);

        ArrayList<String> preSelectedIds = getIntent().getStringArrayListExtra(EXTRA_PRE_SELECTED_IDS);
        if (preSelectedIds == null) {
            preSelectedIds = new ArrayList<>();
        }
        selectedGenreIds.addAll(preSelectedIds);

        initViews();
        db = FirebaseFirestore.getInstance();

        loadGenres();
        setupListeners();
    }

    private void initViews() {
        edtSearch = findViewById(R.id.edt_search_choose_genre);
        flowGenres = findViewById(R.id.flow_genres_choose_genre);
        btnConfirm = findViewById(R.id.btn_add_choose_genre);
        btnBack = findViewById(R.id.btn_back_choose_genre);
        parentLayout = findViewById(R.id.layout_choose_genre);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnConfirm.setOnClickListener(v -> sendResultBack());
    }

    private void loadGenres() {
        db.collection("genres").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                allGenres.clear();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Genre genre = document.toObject(Genre.class);
                    genre.setId(document.getId());
                    allGenres.add(genre);
                }
                updateGenreFlow();
            } else {
                Toast.makeText(this, "Lỗi tải thể loại.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateGenreFlow() {
        for (Chip chip : currentChipViews) {
            parentLayout.removeView(chip);
        }
        currentChipViews.clear();

        int[] newChipIds = new int[selectedGenreIds.size()];
        for (int i = 0; i < selectedGenreIds.size(); i++) {
            String genreId = selectedGenreIds.get(i);
            String genreName = findGenreNameById(genreId);
            if (genreName != null) {
                Chip chip = createGenreChip(genreName, genreId);
                chip.setId(View.generateViewId());
                parentLayout.addView(chip);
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

    private Chip createGenreChip(String name, final String id) {
        Chip chip = new Chip(this);
        chip.setText(name);
        chip.setCloseIconVisible(true);
        chip.setOnCloseIconClickListener(v -> {
            selectedGenreIds.remove(id);
            updateGenreFlow();
        });
        return chip;
    }

    private void sendResultBack() {
        Intent resultIntent = new Intent();
        resultIntent.putStringArrayListExtra(EXTRA_SELECTED_GENRE_IDS, selectedGenreIds);
        setResult(Activity.RESULT_OK, resultIntent);
        finish();
    }
}
