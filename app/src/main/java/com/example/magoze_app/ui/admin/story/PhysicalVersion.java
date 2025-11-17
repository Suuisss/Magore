package com.example.magoze_app.ui.admin.story;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.magoze_app.R;
import com.example.magoze_app.model.Chapter;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class PhysicalVersion extends Fragment {

    private static final String ARG_STORY_ID = "story_id";

    private RecyclerView rvVolumes;
    private Button btnAddChapter;
    private ImageView btnBack;

    private FirebaseFirestore db;
    private String storyId;

    private ChapterAdapter chapterAdapter;
    private List<Chapter> chapterList;

    public static PhysicalVersion newInstance(String storyId) {
        PhysicalVersion fragment = new PhysicalVersion();
        Bundle args = new Bundle();
        args.putString(ARG_STORY_ID, storyId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            storyId = getArguments().getString(ARG_STORY_ID);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.physical_version, container, false);

        rvVolumes = view.findViewById(R.id.rv_volumes_physical_version);
        btnAddChapter = view.findViewById(R.id.btn_add_chapter_physical_version);
        btnBack = view.findViewById(R.id.btn_back_physical_version);

        db = FirebaseFirestore.getInstance();

        setupRecyclerView();
        setupListeners(); // Gọi hàm thiết lập sự kiện

        if (storyId != null) {
            loadPhysicalChapters();
        } else {
            Toast.makeText(getContext(), "Lỗi: Không có ID truyện", Toast.LENGTH_SHORT).show();
        }

        return view;
    }

    private void setupRecyclerView() {
        chapterList = new ArrayList<>();
        chapterAdapter = new ChapterAdapter(chapterList);
        rvVolumes.setLayoutManager(new LinearLayoutManager(getContext()));
        rvVolumes.setAdapter(chapterAdapter);
    }

    // Tách riêng logic cài đặt sự kiện cho rõ ràng
    private void setupListeners() {
        // Khi nhấn quay lại, quay về Fragment trước đó (StoryAfterPost)
        btnBack.setOnClickListener(v -> {
            if (isAdded()) {
                getParentFragmentManager().popBackStack();
            }
        });

        // Khi nhấn thêm chương, chuyển đến Activity PostChapterPhysical
        btnAddChapter.setOnClickListener(v -> {
            if (isAdded()) {
                Intent intent = new Intent(getActivity(), PostChapterPhysical.class);
                intent.putExtra("STORY_ID", storyId);
                startActivity(intent);
            }
        });
    }

    private void loadPhysicalChapters() {
        db.collection("stories").document(storyId).collection("physicalChapters")
                .orderBy("chapterNumber", Query.Direction.ASCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        chapterList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Chapter chapter = document.toObject(Chapter.class);
                            chapter.setId(document.getId());
                            chapterList.add(chapter);
                        }
                        chapterAdapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(getContext(), "Lỗi khi tải chương: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
