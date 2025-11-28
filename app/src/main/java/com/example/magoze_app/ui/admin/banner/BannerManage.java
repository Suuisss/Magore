package com.example.magoze_app.ui.admin.banner;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.example.magoze_app.R;
import com.example.magoze_app.adapter.BannerAdapter;
import com.example.magoze_app.model.Banner;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Sửa lại tên lớp cho đúng
public class BannerManage extends AppCompatActivity implements BannerAdapter.OnBannerListener {

    private static final int PICK_IMAGE_REQUEST = 1;

    private ImageView ivBack;
    private RecyclerView rvBanners;
    private FloatingActionButton fabAddBanner;

    private FirebaseFirestore db;
    private BannerAdapter adapter;
    private List<Banner> bannerList;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.banner_manage);

        db = FirebaseFirestore.getInstance();

        try {
            Map config = new HashMap();
            config.put("cloud_name", "dnooll9f9");
            config.put("api_key", "142193593743132");
            config.put("api_secret", "F2paapJuk6x2MU7oe7FDUPgh4zQ");
            MediaManager.init(this, config);
        } catch (Exception e) {
            // Đã init rồi, bỏ qua
        }

        initViews();
        setupRecyclerView();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBanners();
    }

    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        rvBanners = findViewById(R.id.rvBanners);
        fabAddBanner = findViewById(R.id.fab_add_banner);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Đang xử lý...");
        progressDialog.setCancelable(false);
    }

    private void setupRecyclerView() {
        bannerList = new ArrayList<>();
        adapter = new BannerAdapter(this, bannerList, this);
        rvBanners.setLayoutManager(new LinearLayoutManager(this));
        rvBanners.setAdapter(adapter);
    }

    private void setupListeners() {
        ivBack.setOnClickListener(v -> finish());
        fabAddBanner.setOnClickListener(v -> openFileChooser());
    }

    private void loadBanners() {
        db.collection("banners").orderBy("createdAt", Query.Direction.DESCENDING).get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    bannerList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Banner banner = document.toObject(Banner.class);
                        banner.setId(document.getId());
                        bannerList.add(banner);
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Lỗi tải banners", Toast.LENGTH_SHORT).show());
    }

    private void openFileChooser() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            uploadImageToCloudinary(imageUri);
        }
    }

    private void uploadImageToCloudinary(Uri imageUri) {
        progressDialog.setMessage("Đang tải ảnh lên...");
        progressDialog.show();

        MediaManager.get().upload(imageUri).callback(new UploadCallback() {
            @Override
            public void onSuccess(String requestId, Map resultData) {
                String imageUrl = (String) resultData.get("secure_url");
                saveBannerToFirestore(imageUrl);
            }

            @Override
            public void onError(String requestId, ErrorInfo error) {
                progressDialog.dismiss();
                Toast.makeText(BannerManage.this, "Lỗi upload ảnh: " + error.getDescription(), Toast.LENGTH_SHORT).show();
            }
            @Override public void onStart(String requestId) { }
            @Override public void onProgress(String requestId, long bytes, long totalBytes) { }
            @Override public void onReschedule(String requestId, ErrorInfo error) { }
        }).dispatch();
    }

    private void saveBannerToFirestore(String imageUrl) {
        progressDialog.setMessage("Đang lưu...");
        Map<String, Object> bannerData = new HashMap<>();
        bannerData.put("imageUrl", imageUrl);
        bannerData.put("createdAt", FieldValue.serverTimestamp());

        db.collection("banners").add(bannerData)
                .addOnSuccessListener(documentReference -> {
                    progressDialog.dismiss();
                    Toast.makeText(BannerManage.this, "Thêm banner thành công!", Toast.LENGTH_SHORT).show();
                    loadBanners(); // Tải lại danh sách
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(BannerManage.this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public void onDeleteBanner(Banner banner) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa Banner")
                .setMessage("Bạn có chắc chắn muốn xóa banner này?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    progressDialog.setMessage("Đang xóa...");
                    progressDialog.show();
                    db.collection("banners").document(banner.getId()).delete()
                            .addOnSuccessListener(aVoid -> {
                                progressDialog.dismiss();
                                Toast.makeText(this, "Đã xóa banner", Toast.LENGTH_SHORT).show();
                                loadBanners(); // Tải lại danh sách
                            })
                            .addOnFailureListener(e -> {
                                progressDialog.dismiss();
                                Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
