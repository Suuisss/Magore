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

public class DigitalVersion extends Fragment {

    private static final String ARG_STORY_ID = "story_id";

    private RecyclerView rvChapters;
    private Button btnAddChapter;
    private ImageView btnBack;

    private FirebaseFirestore db;
    private String storyId;

    private ChapterAdapter chapterAdapter;
    private List<Chapter> chapterList;

    public static DigitalVersion newInstance(String storyId) {
        DigitalVersion fragment = new DigitalVersion();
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
        View view = inflater.inflate(R.layout.layout_story_digital, container, false);

        rvChapters = view.findViewById(R.id.rv_chapters_digital_version);
        btnAddChapter = view.findViewById(R.id.btn_add_chapter_digital_version);
        btnBack = view.findViewById(R.id.btn_back_digital_version);

        db = FirebaseFirestore.getInstance();

        setupRecyclerView();

        // SỬA ĐỔI: Sử dụng popBackStack để quay lại màn hình trước đó một cách chính xác
        btnBack.setOnClickListener(v -> {
            if (isAdded()) {
                getParentFragmentManager().popBackStack();
            }
        });

        // Khi nhấn thêm chương, chuyển đến trang PostChapterDigital và truyền storyId
        btnAddChapter.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), PostChapterDigital.class);
            intent.putExtra("STORY_ID", storyId);
            startActivity(intent);
        });

        if (storyId != null) {
            loadChapters();
        } else {
            Toast.makeText(getContext(), "Lỗi: Không có ID truyện", Toast.LENGTH_SHORT).show();
        }

        return view;
    }

    private void setupRecyclerView() {
        chapterList = new ArrayList<>();
        chapterAdapter = new ChapterAdapter(chapterList);
        rvChapters.setLayoutManager(new LinearLayoutManager(getContext()));
        rvChapters.setAdapter(chapterAdapter);
    }

    private void loadChapters() {
        db.collection("stories").document(storyId).collection("chapters")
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
    
    // Phương thức này không còn cần thiết cho nút back nữa
    private void navigateTo(Class<?> activityClass) {
        if (isAdded()) {
            startActivity(new Intent(requireActivity(), activityClass));
        }
    }
}
