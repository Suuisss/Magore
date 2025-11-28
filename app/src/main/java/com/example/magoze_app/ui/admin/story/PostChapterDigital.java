package com.example.magoze_app.ui.admin.story;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.example.magoze_app.R;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PostChapterDigital extends AppCompatActivity {

    public static final String EXTRA_STORY_ID = "story_id";
    private static final int PICK_COVER_IMAGE_REQUEST = 1;
    private static final int PICK_CONTENT_IMAGES_REQUEST = 2;

    private ImageView btnBack, ivCover;
    private EditText edtChapterNumber, edtChapterTitle, edtChapterPrice;
    private Button btnChooseImages, btnUpload;
    private GridView gridImages;

    private String storyId;
    private Uri coverImageUri;
    private List<Uri> contentImageUris;
    private List<String> uploadedContentUrls;
    
    private FirebaseFirestore db;
    private ProgressDialog progressDialog;
    private int uploadCount = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.post_chapter_digital);

        db = FirebaseFirestore.getInstance();
        
        try {
            Map config = new HashMap();
            config.put("cloud_name", "dnooll9f9"); 
            config.put("api_key", "142193593743132");       
            config.put("api_secret", "F2paapJuk6x2MU7oe7FDUPgh4zQ"); 
            MediaManager.init(this, config);
        } catch (Exception e) {
            // Đã init rồi
        }
        
        storyId = getIntent().getStringExtra(EXTRA_STORY_ID);
        if (storyId == null) {
            Toast.makeText(this, "Lỗi: Không tìm thấy ID truyện", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back_post_chapter_digital);
        ivCover = findViewById(R.id.iv_cover_post_chapter_digital);
        edtChapterNumber = findViewById(R.id.edt_chapter_number_post_chapter_digital);
        edtChapterTitle = findViewById(R.id.edt_chapter_title_post_chapter_digital);
        edtChapterPrice = findViewById(R.id.edt_chapter_price_post_chapter_digital);
        btnChooseImages = findViewById(R.id.btn_choose_images_post_chapter_digital);
        gridImages = findViewById(R.id.grid_images_post_chapter_digital);
        btnUpload = findViewById(R.id.btn_upload_chapter_post_chapter_digital);

        contentImageUris = new ArrayList<>();
        uploadedContentUrls = new ArrayList<>();
        
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Đang xử lý...");
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        ivCover.setOnClickListener(v -> openImageChooser(PICK_COVER_IMAGE_REQUEST, false));
        btnChooseImages.setOnClickListener(v -> openImageChooser(PICK_CONTENT_IMAGES_REQUEST, true));
        btnUpload.setOnClickListener(v -> validateAndUpload());
    }

    private void openImageChooser(int requestCode, boolean allowMultiple) {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, allowMultiple);
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Chọn ảnh"), requestCode);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null) return;

        if (requestCode == PICK_COVER_IMAGE_REQUEST) {
            if (data.getData() != null) {
                coverImageUri = data.getData();
                Glide.with(this).load(coverImageUri).into(ivCover);
            }
        } else if (requestCode == PICK_CONTENT_IMAGES_REQUEST) {
            if (data.getClipData() != null) {
                int count = data.getClipData().getItemCount();
                for (int i = 0; i < count; i++) {
                    contentImageUris.add(data.getClipData().getItemAt(i).getUri());
                }
            } else if (data.getData() != null) {
                contentImageUris.add(data.getData());
            }
            updateGridView();
        }
    }

    private void updateGridView() {
        gridImages.setAdapter(new BaseAdapter() {
            @Override public int getCount() { return contentImageUris.size(); }
            @Override public Object getItem(int p) { return contentImageUris.get(p); }
            @Override public long getItemId(int p) { return p; }

            @Override
            public View getView(int p, View convertView, ViewGroup parent) {
                ImageView imageView = (convertView instanceof ImageView) ? (ImageView) convertView : new ImageView(PostChapterDigital.this);
                imageView.setLayoutParams(new GridView.LayoutParams(250, 400));
                imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                Glide.with(PostChapterDigital.this).load(contentImageUris.get(p)).into(imageView);
                return imageView;
            }
        });
    }

    private void validateAndUpload() {
        if (edtChapterNumber.getText().toString().isEmpty() || 
            edtChapterTitle.getText().toString().isEmpty() || 
            edtChapterPrice.getText().toString().isEmpty() || 
            contentImageUris.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ và chọn ảnh nội dung", Toast.LENGTH_SHORT).show();
            return;
        }

        progressDialog.setMessage("Đang upload ảnh bìa...");
        progressDialog.show();
        
        // Bắt đầu chuỗi upload: ảnh bìa -> ảnh nội dung -> lưu data
        uploadCoverImage();
    }

    private void uploadCoverImage() {
        // Nếu không chọn ảnh bìa, dùng ảnh đầu tiên của nội dung
        if (coverImageUri == null) {
            coverImageUri = contentImageUris.get(0);
        }

        MediaManager.get().upload(coverImageUri)
            .callback(new UploadCallback() {
                @Override
                public void onSuccess(String requestId, Map resultData) {
                    String coverUrl = (String) resultData.get("secure_url");
                    uploadContentImages(coverUrl);
                }
                @Override
                public void onError(String requestId, ErrorInfo error) {
                    progressDialog.dismiss();
                    Toast.makeText(PostChapterDigital.this, "Lỗi upload ảnh bìa", Toast.LENGTH_SHORT).show();
                }
                @Override public void onStart(String s) { }
                @Override public void onProgress(String s, long l, long l1) { }
                @Override public void onReschedule(String s, ErrorInfo errorInfo) { }
            })
            .dispatch();
    }

    private void uploadContentImages(String coverUrl) {
        progressDialog.setMessage("Đang upload ảnh nội dung (0/" + contentImageUris.size() + ")");
        uploadedContentUrls.clear();
        uploadCount = 0;
        
        for (Uri uri : contentImageUris) {
            MediaManager.get().upload(uri)
                .callback(new UploadCallback() {
                    @Override
                    public void onSuccess(String requestId, Map resultData) {
                        uploadedContentUrls.add((String) resultData.get("secure_url"));
                        checkUploadStatus(coverUrl);
                    }
                    @Override
                    public void onError(String requestId, ErrorInfo error) {
                        progressDialog.dismiss();
                        Toast.makeText(PostChapterDigital.this, "Lỗi upload ảnh nội dung", Toast.LENGTH_SHORT).show();
                    }
                    @Override public void onStart(String s) { }
                    @Override public void onProgress(String s, long l, long l1) { }
                    @Override public void onReschedule(String s, ErrorInfo errorInfo) { }
                })
                .dispatch();
        }
    }
    
    private synchronized void checkUploadStatus(String coverUrl) {
        uploadCount++;
        progressDialog.setMessage("Đang upload ảnh nội dung (" + uploadCount + "/" + contentImageUris.size() + ")");
        if (uploadCount == contentImageUris.size()) {
            saveChapterToFirestore(coverUrl);
        }
    }

    private void saveChapterToFirestore(String coverUrl) {
        progressDialog.setMessage("Đang lưu thông tin...");
        
        String chapterNumStr = edtChapterNumber.getText().toString();
        double chapterNum = Double.parseDouble(chapterNumStr);
        String title = edtChapterTitle.getText().toString();
        long cost = Long.parseLong(edtChapterPrice.getText().toString());

        Map<String, Object> chapterData = new HashMap<>();
        chapterData.put("chapterNumber", chapterNum);
        chapterData.put("title", title);
        chapterData.put("cost", cost);
        chapterData.put("coverUrl", coverUrl);
        chapterData.put("img", uploadedContentUrls);
        chapterData.put("createdAt", FieldValue.serverTimestamp());

        db.collection("story").document(storyId)
            .collection("Chapters")
            .add(chapterData)
            .addOnSuccessListener(docRef -> {
                String newChapterId = docRef.getId();

                db.collection("story").document(storyId).get()
                    .addOnSuccessListener(storySnapshot -> {
                        String storyName = "Một truyện";
                        if (storySnapshot.exists() && storySnapshot.contains("name")) {
                            storyName = storySnapshot.getString("name");
                        }
                        createNotificationForNewChapter(storyName, chapterNumStr, title, coverUrl, newChapterId);
                    })
                    .addOnFailureListener(e -> {
                        createNotificationForNewChapter("Một truyện", chapterNumStr, title, coverUrl, newChapterId);
                    });

                progressDialog.dismiss();
                Toast.makeText(PostChapterDigital.this, "Đăng chương thành công!", Toast.LENGTH_SHORT).show();
                finish();
            })
            .addOnFailureListener(e -> {
                progressDialog.dismiss();
                Toast.makeText(PostChapterDigital.this, "Lỗi lưu dữ liệu: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
    }

    private void createNotificationForNewChapter(String storyName, String chapterNumber, String chapterTitle, String chapterCoverUrl, String chapterId) {
        Map<String, Object> notificationData = new HashMap<>();
        notificationData.put("title", "Chương Mới!");
        notificationData.put("message", storyName + " vừa có chương mới: Chương " + chapterNumber);
        notificationData.put("storyId", storyId);
        notificationData.put("chapterId", chapterId);
        notificationData.put("coverUrl", chapterCoverUrl);
        notificationData.put("type", "NEW_CHAPTER");
        notificationData.put("timestamp", FieldValue.serverTimestamp());

        db.collection("notifications")
                .add(notificationData)
                .addOnSuccessListener(aVoid -> Log.d("PostChapterDigital", "Notification created for new chapter in story: " + storyId))
                .addOnFailureListener(e -> Log.w("PostChapterDigital", "Failed to create notification for new chapter in story: " + storyId, e));
    }
}
