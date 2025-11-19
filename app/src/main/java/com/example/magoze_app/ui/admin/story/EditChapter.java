package com.example.magoze_app.ui.admin.story;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class EditChapter extends AppCompatActivity {  // Giữ nguyên tên file

    public static final String EXTRA_STORY_ID = "story_id";
    public static final String EXTRA_CHAPTER_ID = "chapter_id";

    private EditText edtChapterTitle;
    private LinearLayout layoutPages;
    private Button btnAddPage;
    private Button btnSave;
    private ImageView btnBack;

    private FirebaseFirestore db;
    private String storyId;
    private String chapterId;

    private List<String> pageUrls = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.edit_chapter);

        edtChapterTitle = findViewById(R.id.edt_chapter_title);
        layoutPages = findViewById(R.id.layout_pages_edit_chapter);
        btnAddPage = findViewById(R.id.btn_add_page);
        btnSave = findViewById(R.id.btn_save_chapter);
        btnBack = findViewById(R.id.btn_back_edit_chapter);

        db = FirebaseFirestore.getInstance();

        // Lấy dữ liệu từ Intent
        storyId = getIntent().getStringExtra(EXTRA_STORY_ID);
        chapterId = getIntent().getStringExtra(EXTRA_CHAPTER_ID);

        if (storyId == null || chapterId == null) {
            Toast.makeText(this, "Lỗi: Không có ID truyện hoặc chương", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnBack.setOnClickListener(v -> finish());
        btnAddPage.setOnClickListener(v -> addPageDialog());
        btnSave.setOnClickListener(v -> saveChapter());

        loadChapter();
    }

    private void loadChapter() {
        DocumentReference chapterRef = db.collection("stories")
                .document(storyId)
                .collection("chapters")
                .document(chapterId);

        chapterRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                String title = documentSnapshot.getString("title");
                edtChapterTitle.setText(title);

                // Load các trang
                chapterRef.collection("pages")
                        .orderBy("pageNumber")
                        .get()
                        .addOnSuccessListener(querySnapshot -> {
                            layoutPages.removeAllViews();
                            pageUrls.clear();
                            for (QueryDocumentSnapshot doc : querySnapshot) {
                                String imageUrl = doc.getString("imageUrl");
                                if (!TextUtils.isEmpty(imageUrl)) {
                                    addPageView(imageUrl);
                                }
                            }
                        });
            }
        });
    }

    private void addPageView(String imageUrl) {
        pageUrls.add(imageUrl);

        LinearLayout pageLayout = new LinearLayout(this);
        pageLayout.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        layoutParams.setMargins(0, 8, 0, 8);
        pageLayout.setLayoutParams(layoutParams);

        ImageView imageView = new ImageView(this);
        LinearLayout.LayoutParams imgParams = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        imageView.setLayoutParams(imgParams);
        imageView.setAdjustViewBounds(true);
        Glide.with(this).load(imageUrl).into(imageView);

        ImageView btnRemove = new ImageView(this);
        btnRemove.setImageResource(R.drawable.ic_cancel);
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        btnParams.setMargins(8,0,0,0);
        btnRemove.setLayoutParams(btnParams);

        btnRemove.setOnClickListener(v -> {
            layoutPages.removeView(pageLayout);
            pageUrls.remove(imageUrl);
        });

        pageLayout.addView(imageView);
        pageLayout.addView(btnRemove);

        layoutPages.addView(pageLayout);
    }

    private void addPageDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Thêm trang");
        EditText input = new EditText(this);
        input.setHint("Nhập URL ảnh");
        builder.setView(input);
        builder.setPositiveButton("Thêm", (dialog, which) -> {
            String url = input.getText().toString().trim();
            if (!TextUtils.isEmpty(url)) {
                addPageView(url);
            } else {
                Toast.makeText(this, "URL không được để trống", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void saveChapter() {
        String newTitle = edtChapterTitle.getText().toString().trim();
        if (TextUtils.isEmpty(newTitle)) {
            Toast.makeText(this, "Tên chương không được để trống", Toast.LENGTH_SHORT).show();
            return;
        }

        DocumentReference chapterRef = db.collection("stories")
                .document(storyId)
                .collection("chapters")
                .document(chapterId);

        chapterRef.update("title", newTitle)
                .addOnSuccessListener(aVoid -> {
                    chapterRef.collection("pages").get()
                            .addOnSuccessListener(querySnapshot -> {
                                for (QueryDocumentSnapshot doc : querySnapshot) {
                                    doc.getReference().delete();
                                }
                                for (int i = 0; i < pageUrls.size(); i++) {
                                    String url = pageUrls.get(i);
                                    chapterRef.collection("pages").document().set(new Page(url, i + 1));
                                }
                                Toast.makeText(this, "Lưu chương thành công", Toast.LENGTH_SHORT).show();
                                finish();
                            });
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Lưu chương thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    public static class Page {
        private String imageUrl;
        private int pageNumber;

        public Page() {}
        public Page(String imageUrl, int pageNumber) {
            this.imageUrl = imageUrl;
            this.pageNumber = pageNumber;
        }
        public String getImageUrl() { return imageUrl; }
        public int getPageNumber() { return pageNumber; }
    }
}
