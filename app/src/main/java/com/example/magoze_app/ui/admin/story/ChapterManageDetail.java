package com.example.magoze_app.ui.admin.story;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.List;

public class ChapterManageDetail extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private String storyId, chapterId;

    private TextView tvChapterTitle;
    private LinearLayout layoutPages;
    private ImageView btnBack;
    private Button btnDeleteChapter, btnReuploadImages, btnSaveChapter;

    private List<Uri> newImageUris = new ArrayList<>();
    private boolean hasUnsavedChanges = false;

    private final ActivityResultLauncher<String> pickImagesLauncher = registerForActivityResult(
            new ActivityResultContracts.GetMultipleContents(), uris -> {
                if (uris != null && !uris.isEmpty()) {
                    newImageUris.clear();
                    newImageUris.addAll(uris);
                    hasUnsavedChanges = true;
                    displayLocalImages(newImageUris);
                    Toast.makeText(this, "Đã chọn " + uris.size() + " ảnh. Nhấn 'Lưu' để cập nhật.", Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chapter_manage_detail);

        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();

        storyId = getIntent().getStringExtra("STORY_ID");
        chapterId = getIntent().getStringExtra("CHAPTER_ID");

        if (storyId == null || chapterId == null) {
            Toast.makeText(this, "Không tìm thấy thông tin chương", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        loadChapterImages();
    }

    private void initViews() {
        tvChapterTitle = findViewById(R.id.tv_chapter_title);
        layoutPages = findViewById(R.id.layout_pages);
        btnBack = findViewById(R.id.btn_back_chapter);
        btnDeleteChapter = findViewById(R.id.btn_delete_chapter);
        btnReuploadImages = findViewById(R.id.btn_reupload_images);
        btnSaveChapter = findViewById(R.id.btn_save_chapter);

        btnBack.setOnClickListener(v -> onBackPressed());
        btnDeleteChapter.setOnClickListener(v -> showDeleteConfirmationDialog());

        btnReuploadImages.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Tải lên lại ảnh")
                    .setMessage("Tất cả ảnh hiện tại sẽ bị xóa sau khi bạn lưu ảnh mới. Bạn có muốn tiếp tục?")
                    .setPositiveButton("Tiếp tục", (dialog, which) -> pickImagesLauncher.launch("image/*"))
                    .setNegativeButton("Hủy", null)
                    .show();
        });

        btnSaveChapter.setOnClickListener(v -> {
            if (hasUnsavedChanges && !newImageUris.isEmpty()) {
                uploadAndSaveChanges();
            } else {
                Toast.makeText(this, "Không có thay đổi để lưu.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadChapterImages() {
        db.collection("story").document(storyId)
                .collection("Chapters").document(chapterId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (!documentSnapshot.exists()) return;
                    String title = documentSnapshot.getString("title");
                    tvChapterTitle.setText(title);

                    List<String> imageUrls = (List<String>) documentSnapshot.get("img");
                    if (imageUrls != null && !imageUrls.isEmpty()) {
                        displayRemoteImages(imageUrls);
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Lỗi tải ảnh: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void displayRemoteImages(List<String> urls) {
        layoutPages.removeAllViews();
        for (String url : urls) {
            ImageView imageView = createImageView();
            Glide.with(this).load(url).into(imageView);
            layoutPages.addView(imageView);
        }
    }

    private void displayLocalImages(List<Uri> uris) {
        layoutPages.removeAllViews();
        for (Uri uri : uris) {
            ImageView imageView = createImageView();
            Glide.with(this).load(uri).into(imageView);
            layoutPages.addView(imageView);
        }
    }

    private ImageView createImageView() {
        ImageView imageView = new ImageView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 16);
        imageView.setLayoutParams(params);
        imageView.setAdjustViewBounds(true);
        return imageView;
    }

    private void uploadAndSaveChanges() {
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Đang tải lên và lưu...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        List<Task<Uri>> uploadTasks = new ArrayList<>();
        String chapterPath = "stories/" + storyId + "/" + chapterId + "/";

        // First, delete old images in storage
        StorageReference chapterRef = storage.getReference().child(chapterPath);
        chapterRef.listAll()
            .addOnSuccessListener(listResult -> {
                for (StorageReference item : listResult.getItems()) {
                    item.delete();
                }
                // After deleting, start uploading new ones
                for (int i = 0; i < newImageUris.size(); i++) {
                    Uri uri = newImageUris.get(i);
                    StorageReference imageRef = storage.getReference().child(chapterPath + System.currentTimeMillis() + "_" + i);
                    uploadTasks.add(imageRef.putFile(uri).continueWithTask(task -> {
                        if (!task.isSuccessful()) {
                            throw task.getException();
                        }
                        return imageRef.getDownloadUrl();
                    }));
                }

                Tasks.whenAllSuccess(uploadTasks).addOnSuccessListener(downloadUrls -> {
                    List<String> imageUrlStrings = new ArrayList<>();
                    for (Object url : downloadUrls) {
                        imageUrlStrings.add(url.toString());
                    }
                    updateFirestore(imageUrlStrings, progressDialog);
                }).addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Lỗi khi tải ảnh lên: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            })
            .addOnFailureListener(e -> {
                progressDialog.dismiss();
                Toast.makeText(this, "Lỗi khi xóa ảnh cũ: " + e.getMessage(), Toast.LENGTH_LONG).show();
            });
    }

    private void updateFirestore(List<String> urls, ProgressDialog progressDialog) {
        db.collection("story").document(storyId)
                .collection("Chapters").document(chapterId)
                .update("img", urls)
                .addOnSuccessListener(aVoid -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Lưu thay đổi thành công!", Toast.LENGTH_SHORT).show();
                    hasUnsavedChanges = false;
                    newImageUris.clear();
                    loadChapterImages(); // Reload to show images from new URLs
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Lỗi lưu thay đổi trên Firestore: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc chắn muốn xóa chương này không? Hành động này không thể hoàn tác.")
                .setPositiveButton("Xóa", (dialog, which) -> deleteChapter())
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void deleteChapter() {
        db.collection("story").document(storyId)
                .collection("Chapters").document(chapterId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Đã xóa chương thành công", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi khi xóa chương: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public void onBackPressed() {
        if (hasUnsavedChanges) {
            new AlertDialog.Builder(this)
                    .setTitle("Chưa lưu thay đổi")
                    .setMessage("Bạn có muốn thoát mà không lưu không?")
                    .setPositiveButton("Thoát", (dialog, which) -> finish())
                    .setNegativeButton("Ở lại", null)
                    .show();
        } else {
            super.onBackPressed();
        }
    }
}
