package com.example.magoze_app.ui.admin.story;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.magoze_app.R;
import com.example.magoze_app.adapter.ChapterAdapter;
import com.example.magoze_app.model.Chapter;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class PhysicalVersion extends AppCompatActivity implements ChapterAdapter.OnChapterClickListener {

    public static final String EXTRA_STORY_ID = "story_id";

    private RecyclerView rvVolumes;
    private Button btnAddChapter;
    private ImageView btnBack;

    private FirebaseFirestore db;
    private String storyId;

    private ChapterAdapter chapterAdapter;
    private List<Chapter> chapterList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.physical_version);

        rvVolumes = findViewById(R.id.rv_volumes_physical_version);
        btnAddChapter = findViewById(R.id.btn_add_chapter_physical_version);
        btnBack = findViewById(R.id.btn_back_physical_version);

        db = FirebaseFirestore.getInstance();

        // Lấy storyId từ Intent
        storyId = getIntent().getStringExtra(EXTRA_STORY_ID);
        if (storyId == null) {
            Toast.makeText(this, "Lỗi: Không có ID truyện", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupRecyclerView();
        setupListeners();

        loadPhysicalChapters();
    }

    private void setupRecyclerView() {
        chapterList = new ArrayList<>();
        chapterAdapter = new ChapterAdapter(chapterList, this);
        rvVolumes.setLayoutManager(new LinearLayoutManager(this));
        rvVolumes.setAdapter(chapterAdapter);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnAddChapter.setOnClickListener(v -> {
            Intent intent = new Intent(this, PostChapterPhysical.class);
            intent.putExtra(PostChapterPhysical.EXTRA_STORY_ID, storyId);
            startActivity(intent);
        });
    }

    private void loadPhysicalChapters() {
        db.collection("stories").document(storyId).collection("physicalChapters")
                .orderBy("chapterNumber", Query.Direction.ASCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        chapterList.clear();
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            Chapter chapter = doc.toObject(Chapter.class);
                            chapter.setId(doc.getId());
                            chapterList.add(chapter);
                        }
                        chapterAdapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(this,
                                "Lỗi khi tải chương: " + task.getException().getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onChapterClick(Chapter chapter) {
        Toast.makeText(this,
                "Mở chi tiết chương: " + chapter.getTitle(),
                Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, ChapterDetail.class);
        intent.putExtra(ChapterDetail.EXTRA_STORY_ID, storyId);
        intent.putExtra(ChapterDetail.EXTRA_CHAPTER_ID, chapter.getId());
        startActivity(intent);
    }
}
