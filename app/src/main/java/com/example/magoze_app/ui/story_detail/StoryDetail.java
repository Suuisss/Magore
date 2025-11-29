package com.example.magoze_app.ui.story_detail;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;
import com.example.magoze_app.adapter.ChapterDigitalAdapter;
import com.example.magoze_app.adapter.ChapterPhysicalAdapter;
import com.example.magoze_app.ui.wallet.Deposit;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class StoryDetail extends AppCompatActivity {

    private ImageView btnBack, ivStoryCover;
    private ImageButton btnFavorite, btnComment;
    private TextView tvStoryTitle, tvAuthorName, tvStoryGenre, tvSummary, tvChaptersLabel, tvSeeAll, tvViewCount, tvPurchaseCount;
    private Button btnDigitalVer, btnPhysicalVer;

    private RecyclerView rvListChapDigi, rvListChapPhys;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private boolean isAdmin = false;
    private String storyId;
    private Map<String, Object> storyData;
    private boolean isFavorited = false;

    private ChapterDigitalAdapter digitalAdapter;
    private ChapterPhysicalAdapter physicalAdapter;
    private List<Map<String, Object>> digitalChapters;
    private List<Map<String, Object>> physicalVolumes;
    private Set<String> purchasedChapterIds = new HashSet<>();

    private boolean isDigitalMode = true;

    private int colorRed = Color.parseColor("#d40006");
    private int colorWhite = Color.WHITE;
    private int colorBlack = Color.BLACK;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.story_detail);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        storyId = getIntent().getStringExtra("STORY_ID");

        initViews();
        setupListeners();
        checkAdminStatus();

        setDigitalMode();

        if (storyId == null || storyId.isEmpty()) {
            Toast.makeText(this, "Lỗi: Không tìm thấy ID truyện", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (storyId != null && !storyId.isEmpty()) {
            loadStoryData();
            loadPurchasedChaptersAndThenLoadChapters();
        }
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back);
        btnFavorite = findViewById(R.id.btn_favorite);
        ivStoryCover = findViewById(R.id.iv_story_cover);

        tvStoryTitle = findViewById(R.id.tv_story_title);
        tvViewCount = findViewById(R.id.tv_view_count);
        tvPurchaseCount = findViewById(R.id.tv_purchase_count);

        tvAuthorName = findViewById(R.id.tv_author_name);
        tvStoryGenre = findViewById(R.id.tv_story_genre);
        tvSummary = findViewById(R.id.tv_summary);
        tvChaptersLabel = findViewById(R.id.tv_chapters_label);
        tvSeeAll = findViewById(R.id.tv_see_all);
        tvSeeAll.setVisibility(View.GONE);

        btnDigitalVer = findViewById(R.id.btn_digital_ver);
        btnPhysicalVer = findViewById(R.id.btn_physical_ver);
        btnComment = findViewById(R.id.btn_comment);

        rvListChapDigi = findViewById(R.id.rv_listChapDigi);
        rvListChapPhys = findViewById(R.id.rv_listChapPhys);

        rvListChapDigi.setLayoutManager(new LinearLayoutManager(this));
        rvListChapPhys.setLayoutManager(new LinearLayoutManager(this));

        digitalChapters = new ArrayList<>();
        physicalVolumes = new ArrayList<>();

        digitalAdapter = new ChapterDigitalAdapter(this, digitalChapters, purchasedChapterIds, chapterData -> {
            // Nhấn vào dòng chỉ để đọc
            navigateToChapterDetail(chapterData);
        }, isAdmin);
        digitalAdapter.setOnBuyButtonClickListener(this::handleBuyButtonClick);

        physicalAdapter = new ChapterPhysicalAdapter(this, physicalVolumes, isAdmin);
        physicalAdapter.setOnBuyButtonClickListener(this::addToCart);

        rvListChapDigi.setAdapter(digitalAdapter);
        rvListChapPhys.setAdapter(physicalAdapter);
    }

    private void navigateToChapterDetail(Map<String, Object> chapterData) {
        addChapterToHistory(chapterData);
        Intent intent = new Intent(StoryDetail.this, ChapterDetail.class);
        intent.putExtra("STORY_ID", storyId);
        intent.putExtra("CHAPTER_ID", (String) chapterData.get("id"));
        startActivity(intent);
    }

    private void addChapterToHistory(Map<String, Object> chapterData) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null || currentUser.getEmail() == null || storyData == null) {
            return;
        }
        String userEmail = currentUser.getEmail();

        String storyName = (String) storyData.get("name");
        String coverUrl = (String) storyData.get("coverUrl");
        String chapterIdFromClick = (String) chapterData.get("id");
        String chapterTitle = (String) chapterData.get("title");

        // Mỗi chapter 1 document
        String historyDocId = storyId + "_" + chapterIdFromClick;

        DocumentReference libRef = db.collection("users")
                .document(userEmail)
                .collection("libraryRead")
                .document(historyDocId);

        Map<String, Object> historyData = new HashMap<>();
        historyData.put("storyId", storyId);
        historyData.put("storyName", storyName);
        historyData.put("coverUrl", coverUrl);
        historyData.put("lastReadChapterId", chapterIdFromClick);
        historyData.put("lastReadChapterTitle", chapterTitle);
        historyData.put("type", "history");
        historyData.put("timestamp", FieldValue.serverTimestamp());

        libRef.set(historyData, SetOptions.merge())
                .addOnFailureListener(e -> Log.w("StoryDetail", "Lỗi ghi lịch sử đọc", e));
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnDigitalVer.setOnClickListener(v -> setDigitalMode());
        btnPhysicalVer.setOnClickListener(v -> setPhysicalMode());
        btnFavorite.setOnClickListener(v -> toggleFavorite());

        btnComment.setOnClickListener(v -> {
            Intent intent = new Intent(StoryDetail.this, CommentList.class);
            intent.putExtra("STORY_ID", storyId);
            startActivity(intent);
        });
    }

    private void handleBuyButtonClick(Map<String, Object> chapter) {
        String chapterId = (String) chapter.get("id");
        if (purchasedChapterIds.contains(chapterId)) {
            // Nếu đã mua, chỉ cần điều hướng đến chi tiết chương
            navigateToChapterDetail(chapter);
        } else {
            // Nếu chưa mua, hiển thị hộp thoại xác nhận mua
            showPurchaseConfirmationDialog(chapter);
        }
    }

    private void showPurchaseConfirmationDialog(Map<String, Object> chapter) {
        Object costObj = chapter.get("cost");
        if (!(costObj instanceof Number)) {
            Toast.makeText(this, "Giá chương không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }
        double cost = ((Number) costObj).doubleValue();

        new AlertDialog.Builder(this)
                .setTitle("Xác nhận mua chương")
                .setMessage("Bạn có muốn mua '" + chapter.get("title") + "' với giá " + String.format("%,.0fđ", cost) + " không?")
                .setPositiveButton("Mua", (dialog, which) -> {
                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user != null && user.getEmail() != null) {
                        processDigitalPurchase(user.getEmail(), (String) chapter.get("id"));
                    } else {
                        Toast.makeText(this, "Vui lòng đăng nhập để mua.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }


    private void processDigitalPurchase(String userEmail, String chapterId) {
        final DocumentReference walletRef = db.collection("users").document(userEmail).collection("wallet").document("main");
        final DocumentReference chapterRef = db.collection("story").document(storyId).collection("Chapters").document(chapterId);

        db.runTransaction(transaction -> {
            DocumentSnapshot walletSnapshot = transaction.get(walletRef);
            DocumentSnapshot chapterSnapshot = transaction.get(chapterRef);

            if (!chapterSnapshot.exists()) {
                throw new FirebaseFirestoreException("Chương không tồn tại.", FirebaseFirestoreException.Code.NOT_FOUND);
            }

            Double price = chapterSnapshot.getDouble("cost");
            if (price == null) {
                 throw new FirebaseFirestoreException("Chương này không có giá hoặc đã bị lỗi.", FirebaseFirestoreException.Code.INVALID_ARGUMENT);
            }

            Double balance = walletSnapshot.getDouble("balance");
            if (balance == null) balance = 0.0;

            if (balance < price) {
                throw new FirebaseFirestoreException("Số dư không đủ", FirebaseFirestoreException.Code.ABORTED);
            }

            transaction.update(walletRef, "balance", balance - price);

            DocumentReference libraryRef = db.collection("users").document(userEmail).collection("library").document(chapterId);
            Map<String, Object> libraryData = new HashMap<>();
            libraryData.put("storyId", storyId);
            libraryData.put("type", "digital_purchase");
            libraryData.put("addedAt", new Date());
            libraryData.put("price", price);
            transaction.set(libraryRef, libraryData, SetOptions.merge());

            DocumentReference storyRef = db.collection("story").document(storyId);
            transaction.update(storyRef, "purchases", FieldValue.increment(1));

            DocumentReference revenueRef = db.collection("digital_revenue").document();
            Map<String, Object> revenueData = new HashMap<>();
            revenueData.put("storyId", storyId);
            revenueData.put("chapterId", chapterId);
            revenueData.put("price", price);
            revenueData.put("userId", userEmail);
            revenueData.put("timestamp", new Date());
            transaction.set(revenueRef, revenueData);

            return null;
        }).addOnSuccessListener(result -> {
            // 1. Thêm chapter đã mua vào set
            purchasedChapterIds.add(chapterId);

            // 2. Cập nhật adapter với danh sách mới
            digitalAdapter.setPurchasedChapterIds(purchasedChapterIds);
            digitalAdapter.notifyDataSetChanged();

            // 3. Load lại thông tin truyện (view, purchase count)
            loadStoryData();

            // 4. Tự động chuyển sang đọc chương vừa mua
            Map<String, Object> purchasedChapter = null;
            for (Map<String, Object> chap : digitalChapters) {
                if (chapterId.equals(chap.get("id"))) {
                    purchasedChapter = chap;
                    break;
                }
            }

            if (purchasedChapter != null) {
                navigateToChapterDetail(purchasedChapter);
            }

            Toast.makeText(this, "Mua thành công! Đang mở chương...", Toast.LENGTH_SHORT).show();
    }).addOnFailureListener(e -> {
            if (e instanceof FirebaseFirestoreException && ((FirebaseFirestoreException) e).getCode() == FirebaseFirestoreException.Code.ABORTED) {
                new AlertDialog.Builder(this)
                    .setTitle("Số dư không đủ")
                    .setMessage("Bạn không đủ tiền. Bạn có muốn nạp thêm không?")
                    .setPositiveButton("Nạp ngay", (dialog, which) -> {
                         Intent intent = new Intent(StoryDetail.this, Deposit.class);
                         startActivity(intent);
                    })
                    .setNegativeButton("Để sau", null)
                    .show();
            } else {
                Toast.makeText(this, "Lỗi thanh toán: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadPurchasedChaptersAndThenLoadChapters() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null || user.getEmail() == null) {
            loadRealChapterLists();
            return;
        }

        db.collection("users").document(user.getEmail()).collection("library")
                .whereEqualTo("storyId", storyId)
                .whereEqualTo("type", "digital_purchase")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    purchasedChapterIds.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        purchasedChapterIds.add(document.getId());
                    }
                    digitalAdapter.setPurchasedChapterIds(purchasedChapterIds);
                    loadRealChapterLists();
                })
                .addOnFailureListener(e -> {
                    Log.e("StoryDetail", "Error loading purchased chapters", e);
                    loadRealChapterLists();
                });
    }

    private void addToCart(Map<String, Object> volume) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null || user.getEmail() == null) {
            Toast.makeText(this, "Bạn cần đăng nhập để mua hàng", Toast.LENGTH_SHORT).show();
            return;
        }

        final EditText quantityInput = new EditText(this);
        quantityInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        quantityInput.setHint("Nhập số lượng");

        new AlertDialog.Builder(this)
                .setTitle("Thêm vào giỏ hàng")
                .setMessage("Nhập số lượng bạn muốn mua:")
                .setView(quantityInput)
                .setPositiveButton("Thêm", (dialog, which) -> {
                    String quantityStr = quantityInput.getText().toString();
                    if (quantityStr.isEmpty()) {
                        Toast.makeText(this, "Vui lòng nhập số lượng", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int quantity;
                    try {
                        quantity = Integer.parseInt(quantityStr);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Số lượng không hợp lệ", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (quantity <= 0) {
                        Toast.makeText(this, "Số lượng phải lớn hơn 0", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String userEmail = user.getEmail();
                    String volumeId = (String) volume.get("id");
                    DocumentReference cartItemRef = db.collection("users").document(userEmail).collection("cart").document(volumeId);

                    db.runTransaction(transaction -> {
                        DocumentSnapshot snapshot = transaction.get(cartItemRef);

                        if (snapshot.exists()) {
                            long newQuantity = snapshot.getLong("quantity") + quantity;
                            transaction.update(cartItemRef, "quantity", newQuantity);
                        } else {
                            String storyName = (storyData != null && storyData.get("name") != null) ? (String) storyData.get("name") : "";
                            String displayName = storyName + " - Tập " + volume.get("volumeNumber");

                            Map<String, Object> cartItem = new HashMap<>();
                            cartItem.put("storyId", storyId);
                            cartItem.put("volumeId", volumeId);
                            cartItem.put("name", displayName);
                            cartItem.put("price", volume.get("price"));
                            cartItem.put("coverUrl", volume.get("coverUrl"));
                            cartItem.put("quantity", (long) quantity);
                            cartItem.put("addedAt", new Date());

                            transaction.set(cartItemRef, cartItem);
                        }
                        return null;
                    }).addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Đã cập nhật giỏ hàng", Toast.LENGTH_SHORT).show();
                    }).addOnFailureListener(e -> {
                        Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void loadRealChapterLists() {
        db.collection("story").document(storyId)
                .collection("Chapters")
                .orderBy("chapterNumber", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    digitalChapters.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Map<String, Object> data = doc.getData();
                        data.put("id", doc.getId());
                        digitalChapters.add(data);
                    }
                    digitalAdapter.notifyDataSetChanged();
                });

        db.collection("story").document(storyId)
                .collection("Volumes")
                .orderBy("volumeNumber", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    physicalVolumes.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Map<String, Object> data = doc.getData();
                        data.put("id", doc.getId());
                        physicalVolumes.add(data);
                    }
                    physicalAdapter.notifyDataSetChanged();
                });
    }

    private void toggleFavorite() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null || user.getEmail() == null) {
            Toast.makeText(this, "Bạn cần đăng nhập để thực hiện chức năng này", Toast.LENGTH_SHORT).show();
            return;
        }
        if (storyId == null || storyData == null) {
            Toast.makeText(this, "Dữ liệu truyện chưa được tải.", Toast.LENGTH_SHORT).show();
            return;
        }

        String userEmail = user.getEmail();
        DocumentReference favoriteRef = db.collection("users").document(userEmail).collection("library").document(storyId);

        db.runTransaction(transaction -> {
            DocumentSnapshot doc = transaction.get(favoriteRef);
            Boolean isCurrentlyFavorite = doc.exists() ? doc.getBoolean("isFavorite") : false;
            isCurrentlyFavorite = isCurrentlyFavorite != null && isCurrentlyFavorite;

            if (isCurrentlyFavorite) {
                transaction.update(favoriteRef, "isFavorite", false);
                return false;
            } else {
                Map<String, Object> favoriteData = new HashMap<>();
                favoriteData.put("storyName", storyData.get("name"));
                favoriteData.put("coverUrl", storyData.get("coverUrl"));
                favoriteData.put("author", storyData.get("author"));
                favoriteData.put("isFavorite", true);
                transaction.set(favoriteRef, favoriteData, SetOptions.merge());
                return true;
            }
        }).addOnSuccessListener(isNowFavorite -> {
            isFavorited = isNowFavorite;
            updateFavoriteButton();
            if (isNowFavorite) {
                Toast.makeText(StoryDetail.this, "Đã thêm vào yêu thích", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(StoryDetail.this, "Đã xóa khỏi yêu thích", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void setDigitalMode() {
        isDigitalMode = true;
        btnDigitalVer.setBackgroundTintList(ColorStateList.valueOf(colorRed));
        btnDigitalVer.setTextColor(colorWhite);
        btnPhysicalVer.setBackgroundTintList(ColorStateList.valueOf(colorWhite));
        btnPhysicalVer.setTextColor(colorBlack);
        rvListChapDigi.setVisibility(View.VISIBLE);
        rvListChapPhys.setVisibility(View.GONE);
        tvChaptersLabel.setText("Danh sách chapter");
    }

    private void setPhysicalMode() {
        isDigitalMode = false;
        btnPhysicalVer.setBackgroundTintList(ColorStateList.valueOf(colorRed));
        btnPhysicalVer.setTextColor(colorWhite);
        btnDigitalVer.setBackgroundTintList(ColorStateList.valueOf(colorWhite));
        btnDigitalVer.setTextColor(colorBlack);
        rvListChapDigi.setVisibility(View.GONE);
        rvListChapPhys.setVisibility(View.VISIBLE);
        tvChaptersLabel.setText("Danh sách tập");
    }

    private void checkAdminStatus() {
        FirebaseUser user = mAuth.getCurrentUser();
        isAdmin = user != null && "admin@mangore.com".equalsIgnoreCase(user.getEmail());
    }

    private void checkFavoriteStatus() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null && user.getEmail() != null) {
            db.collection("users").document(user.getEmail()).collection("library").document(storyId).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult().exists()) {
                        Boolean favorited = task.getResult().getBoolean("isFavorite");
                        isFavorited = favorited != null && favorited;
                    } else {
                        isFavorited = false;
                    }
                    updateFavoriteButton();
                });
        } else {
            isFavorited = false;
            updateFavoriteButton();
        }
    }

    private void updateFavoriteButton() {
        if (isFavorited) {
            btnFavorite.setBackgroundResource(R.drawable.bg_circle_red);
            btnFavorite.setColorFilter(Color.WHITE);
        } else {
            btnFavorite.setBackgroundResource(R.drawable.bg_circle_red_border);
            btnFavorite.setColorFilter(colorRed);
        }
    }

    private void loadStoryData() {
        db.collection("story").document(storyId).get()
            .addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    storyData = documentSnapshot.getData();
                    if (storyData == null) return;

                    tvStoryTitle.setText((String) storyData.get("name"));
                    tvAuthorName.setText((String) storyData.get("author"));
                    tvSummary.setText((String) storyData.get("intro"));

                    long views = 0;
                    if (storyData.get("views") instanceof Number) {
                        views = ((Number) storyData.get("views")).longValue();
                    }
                    tvViewCount.setText(views + " lượt xem");

                    long purchases = 0;
                    if (storyData.get("purchases") instanceof Number) {
                        purchases = ((Number) storyData.get("purchases")).longValue();
                    }
                    tvPurchaseCount.setText(purchases + " lượt mua");

                    Object genresObj = storyData.get("genres");
                    if (genresObj instanceof List) {
                        tvStoryGenre.setText(String.join(", ", (List<String>) genresObj));
                    }

                    Glide.with(this).load((String) storyData.get("coverUrl")).into(ivStoryCover);
                    checkFavoriteStatus();
                }
            });
    }
}
