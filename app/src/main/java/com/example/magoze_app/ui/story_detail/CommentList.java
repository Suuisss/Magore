package com.example.magoze_app.ui.story_detail;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.magoze_app.R;
import com.example.magoze_app.adapter.CommentAdapter;
import com.example.magoze_app.model.Comment;
import com.example.magoze_app.ui.account.InfoUser;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class CommentList extends AppCompatActivity {

    private RecyclerView rvComments;
    private CommentAdapter commentAdapter;
    private List<Comment> commentList;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private ImageButton fabAddReview;
    private String storyId;
    private Toolbar toolbar;

    private TextView tvAverageRating;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.cmt_list);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        initViews();
        setupRecyclerView();

        storyId = getIntent().getStringExtra("STORY_ID");

        if (storyId != null && !storyId.isEmpty()) {
            loadComments(storyId);
        } else {
            Log.e("CommentList", "No STORY_ID found in intent");
            updateRatingUI(0.0f);
        }

        if (fabAddReview != null) {
            fabAddReview.setOnClickListener(v -> checkUserInfoAndProceed());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Tải lại comment khi quay lại để cập nhật nếu có bình luận mới
        if (storyId != null && !storyId.isEmpty()) {
            loadComments(storyId);
        }
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        rvComments = findViewById(R.id.rv_reviews);
        fabAddReview = findViewById(R.id.fab_add_review);
        tvAverageRating = findViewById(R.id.tv_average_rating);
    }

    private void setupRecyclerView() {
        rvComments.setLayoutManager(new LinearLayoutManager(this));
        commentList = new ArrayList<>();
        commentAdapter = new CommentAdapter(this, commentList);
        rvComments.setAdapter(commentAdapter);
    }

    // Bỏ check, chỉ kiểm tra đăng nhập và chuyển trang
    private void checkUserInfoAndProceed() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để bình luận.", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(CommentList.this, WriteComment.class);
        intent.putExtra("STORY_ID", storyId);
        startActivity(intent);
    }

    private void loadComments(String storyId) {
        db.collection("story").document(storyId).collection("cmt")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get() // Thay bằng get() để không tự động cập nhật khi đang xem
                .addOnSuccessListener(value -> {
                    if (value != null) {
                        commentList.clear();
                        float totalRating = 0;
                        for (QueryDocumentSnapshot doc : value) {
                            try {
                                Comment comment = doc.toObject(Comment.class);
                                commentList.add(comment);
                                totalRating += comment.getRating();
                            } catch (Exception e) {
                                Log.e("CommentList", "Error parsing comment: " + doc.getId(), e);
                            }
                        }
                        commentAdapter.notifyDataSetChanged();

                        float averageRating = 0;
                        if (!commentList.isEmpty()) {
                            averageRating = totalRating / commentList.size();
                        }
                        updateRatingUI(averageRating);
                    }
                })
                .addOnFailureListener(error -> {
                     Log.e("CommentList", "Error loading comments", error);
                });
    }

    private void updateRatingUI(float averageRating) {
        if (tvAverageRating != null) {
            tvAverageRating.setText(String.format("%.1f", averageRating));
        }
    }
}
