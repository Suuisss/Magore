package com.example.magoze_app.ui.story_detail;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.magoze_app.R;
import com.example.magoze_app.model.Comment;
import com.example.magoze_app.ui.account.InfoUser;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Date;

public class WriteComment extends AppCompatActivity {

    private RatingBar ratingBar;
    private EditText etReview;
    private Button btnSubmit;
    private TextView tvRatingValue;
    private Toolbar toolbar;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private String storyId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.cmt_write);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        ratingBar = findViewById(R.id.rating_bar_input);
        etReview = findViewById(R.id.et_review);
        btnSubmit = findViewById(R.id.btn_submit);
        tvRatingValue = findViewById(R.id.tv_rating_value);

        storyId = getIntent().getStringExtra("STORY_ID");

        ratingBar.setOnRatingBarChangeListener((ratingBar, rating, fromUser) -> {
            tvRatingValue.setText(String.format("%.1f", rating));
        });

        btnSubmit.setOnClickListener(v -> saveComment());
    }

    private void saveComment() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null || currentUser.getEmail() == null) {
            Toast.makeText(this, "Bạn cần đăng nhập để bình luận", Toast.LENGTH_SHORT).show();
            return;
        }

        String commentText = etReview.getText().toString().trim();
        float rating = ratingBar.getRating();

        if (commentText.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập bình luận", Toast.LENGTH_SHORT).show();
            return;
        }

        if (rating == 0) {
            Toast.makeText(this, "Vui lòng chọn ít nhất một sao", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSubmit.setEnabled(false);

        db.collection("users").document(currentUser.getEmail())
            .get()
            .addOnSuccessListener(documentSnapshot -> {
                String fullName = null;
                if (documentSnapshot.exists()) {
                    fullName = documentSnapshot.getString("fullName");
                }

                if (fullName != null && !fullName.trim().isEmpty()) {
                    // Nếu có fullName, tiến hành tạo bình luận
                    Comment comment = new Comment(fullName, commentText, new Date(), rating);
                    db.collection("story").document(storyId).collection("cmt")
                            .add(comment)
                            .addOnSuccessListener(documentReference -> {
                                Toast.makeText(this, "Bình luận đã được gửi", Toast.LENGTH_SHORT).show();
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                btnSubmit.setEnabled(true);
                            });
                } else {
                    // Nếu chưa có fullName hoặc document không tồn tại, yêu cầu người dùng cập nhật
                    btnSubmit.setEnabled(true);
                    new AlertDialog.Builder(this)
                            .setTitle("Thông tin chưa đầy đủ")
                            .setMessage("Vui lòng cập nhật họ tên của bạn trước khi bình luận.")
                            .setPositiveButton("Cập nhật ngay", (dialog, which) -> {
                                Intent infoIntent = new Intent(WriteComment.this, InfoUser.class);
                                startActivity(infoIntent);
                            })
                            .setNegativeButton("Để sau", null)
                            .show();
                }
            })
            .addOnFailureListener(e -> {
                btnSubmit.setEnabled(true);
                Toast.makeText(this, "Lỗi kiểm tra thông tin: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
    }
}
