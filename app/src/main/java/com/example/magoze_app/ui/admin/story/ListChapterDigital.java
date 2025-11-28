package com.example.magoze_app.ui.admin.story;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.magoze_app.R;
import com.example.magoze_app.adapter.ChapterDigitalAdapter;
import com.example.magoze_app.ui.story_detail.ChapterDetail;
import com.example.magoze_app.ui.wallet.Deposit;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ListChapterDigital extends AppCompatActivity {

    public static final String EXTRA_STORY_ID = "STORY_ID";

    private RecyclerView rvChapters;
    private Button btnAddChapter, btnDeleteChapter;
    private LinearLayout buttonLayout;
    private Toolbar toolbar;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String storyId;
    private boolean isAdmin = false;

    private ChapterDigitalAdapter chapterAdapter;
    private List<Map<String, Object>> chapterList;
    private Set<String> purchasedChapterIds = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.list_chapter_digital);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        rvChapters = findViewById(R.id.rv_chapters);
        btnAddChapter = findViewById(R.id.btn_add_chapter);
        btnDeleteChapter = findViewById(R.id.btn_delete_chapter);
        buttonLayout = findViewById(R.id.button_layout);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        storyId = getIntent().getStringExtra(EXTRA_STORY_ID);
        if (storyId == null) {
            Toast.makeText(this, "Lỗi: Không có ID truyện", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        checkAdminStatus();
        setupRecyclerView();
        setupListeners();
        loadPurchasedChaptersAndThenLoadChapters();
    }

    private void checkAdminStatus() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String adminEmail = "admin@mangore.com";
            isAdmin = adminEmail.equalsIgnoreCase(user.getEmail());
            buttonLayout.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
        } else {
            buttonLayout.setVisibility(View.GONE);
        }
    }

    private void setupRecyclerView() {
        chapterList = new ArrayList<>();
        chapterAdapter = new ChapterDigitalAdapter(this, chapterList, purchasedChapterIds, chapterData -> {
            Intent intent = new Intent(ListChapterDigital.this, ChapterDetail.class);
            intent.putExtra("STORY_ID", storyId);
            intent.putExtra("CHAPTER_ID", chapterData.get("id").toString());
            startActivity(intent);
        }, isAdmin);
        chapterAdapter.setOnBuyButtonClickListener(this::handleBuyButtonClick);

        rvChapters.setLayoutManager(new LinearLayoutManager(this));
        rvChapters.setAdapter(chapterAdapter);
    }

    private void setupListeners() {
        btnAddChapter.setOnClickListener(v -> {
            if (isAdmin) {
                Intent intent = new Intent(ListChapterDigital.this, PostChapterDigital.class);
                intent.putExtra(PostChapterDigital.EXTRA_STORY_ID, storyId);
                startActivity(intent);
            }
        });

        btnDeleteChapter.setOnClickListener(v -> {
            if (isAdmin) {
                deleteSelectedChapters();
            }
        });
    }

    private void loadPurchasedChaptersAndThenLoadChapters() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            loadChapters(); // Load chapters without purchased info
            return;
        }

        db.collection("users").document(user.getUid()).collection("purchased_chapters")
                .whereEqualTo("storyId", storyId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    purchasedChapterIds.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        purchasedChapterIds.add(document.getId());
                    }
                    loadChapters(); // Now load all chapters
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi tải danh sách đã mua", Toast.LENGTH_SHORT).show();
                    loadChapters(); // Load chapters anyway
                });
    }

    private void loadChapters() {
        db.collection("story").document(storyId)
                .collection("Chapters")
                .orderBy("chapterNumber", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Lỗi tải chương: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (value != null) {
                        chapterList.clear();
                        for (QueryDocumentSnapshot doc : value) {
                            Map<String, Object> data = doc.getData();
                            data.put("id", doc.getId());
                            chapterList.add(data);
                        }
                        chapterAdapter.notifyDataSetChanged();
                    }
                });
    }

    private void deleteSelectedChapters() {
        List<Map<String, Object>> selectedItems = chapterAdapter.getSelectedItems();
        if (selectedItems.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn chương để xóa", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc chắn muốn xóa " + selectedItems.size() + " chương đã chọn không?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    WriteBatch batch = db.batch();
                    List<Task<QuerySnapshot>> notificationDeleteTasks = new ArrayList<>();

                    for (Map<String, Object> item : selectedItems) {
                        String chapterId = (String) item.get("id");
                        if (chapterId != null) {
                            // Add chapter deletion to batch
                            batch.delete(db.collection("story").document(storyId).collection("Chapters").document(chapterId));

                            // Create task to find and delete related notifications
                            Task<QuerySnapshot> deleteTask = db.collection("notifications")
                                    .whereEqualTo("chapterId", chapterId)
                                    .get();
                            notificationDeleteTasks.add(deleteTask);
                        }
                    }

                    // When all notification searches are complete, add their deletions to the batch
                    Tasks.whenAllSuccess(notificationDeleteTasks).addOnSuccessListener(results -> {
                        for (Object result : results) {
                            QuerySnapshot snapshot = (QuerySnapshot) result;
                            for (QueryDocumentSnapshot doc : snapshot) {
                                batch.delete(doc.getReference());
                            }
                        }

                        // Now commit the batch with all deletions
                        batch.commit().addOnCompleteListener(commitTask -> {
                            if (commitTask.isSuccessful()) {
                                Toast.makeText(ListChapterDigital.this, "Đã xóa thành công", Toast.LENGTH_SHORT).show();
                                chapterAdapter.clearSelection();
                            } else {
                                Toast.makeText(ListChapterDigital.this, "Lỗi khi xóa: " + commitTask.getException().getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });

                    }).addOnFailureListener(e -> {
                        Toast.makeText(ListChapterDigital.this, "Lỗi tìm thông báo để xóa: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
                })
                .setNegativeButton("Hủy", null)
                .show();
    }


    private void handleBuyButtonClick(Map<String, Object> chapter) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để mua chương", Toast.LENGTH_SHORT).show();
            return;
        }

        long cost = 0;
        if (chapter.get("cost") instanceof Number) {
            cost = ((Number) chapter.get("cost")).longValue();
        }

        processDigitalPurchase(user.getUid(), (String) chapter.get("id"), cost);
    }

    private void processDigitalPurchase(String uid, String chapterId, long cost) {
        DocumentReference walletRef = db.collection("users").document(uid).collection("wallet").document("main");

        db.runTransaction(transaction -> {
            Double balance = transaction.get(walletRef).getDouble("balance");
            if (balance == null) balance = 0.0;

            if (balance < cost) {
                throw new FirebaseFirestoreException("Số dư không đủ", FirebaseFirestoreException.Code.ABORTED);
            }

            transaction.update(walletRef, "balance", balance - cost);

            DocumentReference purchasedRef = db.collection("users").document(uid).collection("purchased_chapters").document(chapterId);
            Map<String, Object> purchaseData = new HashMap<>();
            purchaseData.put("storyId", storyId);
            purchaseData.put("chapterId", chapterId);
            purchaseData.put("purchasedAt", new Date());
            purchaseData.put("cost", cost);
            transaction.set(purchasedRef, purchaseData);

            DocumentReference storyRef = db.collection("story").document(storyId);
            transaction.update(storyRef, "purchases", FieldValue.increment(1));

            return null;
        }).addOnSuccessListener(result -> {
            Toast.makeText(this, "Mua thành công!", Toast.LENGTH_SHORT).show();
            
            purchasedChapterIds.add(chapterId);
            chapterAdapter.notifyDataSetChanged();

        }).addOnFailureListener(e -> {
            if (e instanceof FirebaseFirestoreException && ((FirebaseFirestoreException) e).getCode() == FirebaseFirestoreException.Code.ABORTED) {
                new AlertDialog.Builder(this)
                    .setTitle("Số dư không đủ")
                    .setMessage("Bạn không đủ xu. Bạn có muốn nạp thêm không?")
                    .setPositiveButton("Nạp ngay", (dialog, which) -> {
                         Intent intent = new Intent(ListChapterDigital.this, Deposit.class);
                         startActivity(intent);
                    })
                    .setNegativeButton("Để sau", null)
                    .show();
            } else {
                Toast.makeText(this, "Lỗi thanh toán: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
