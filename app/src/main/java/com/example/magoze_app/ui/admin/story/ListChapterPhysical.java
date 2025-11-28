package com.example.magoze_app.ui.admin.story;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.magoze_app.R;
import com.example.magoze_app.adapter.ChapterPhysicalAdapter;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ListChapterPhysical extends AppCompatActivity {

    public static final String EXTRA_STORY_ID = "STORY_ID";

    private RecyclerView rvVolumes;
    private Button btnAddVolume, btnDeleteVolume;
    private LinearLayout buttonLayout;
    private Toolbar toolbar;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String storyId, storyName;
    private boolean isAdmin = false;

    private ChapterPhysicalAdapter volumeAdapter;
    private List<Map<String, Object>> volumeList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.list_chapter_physical);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        rvVolumes = findViewById(R.id.rv_volumes);
        btnAddVolume = findViewById(R.id.btn_add_volume);
        btnDeleteVolume = findViewById(R.id.btn_delete_volume);
        buttonLayout = findViewById(R.id.button_layout);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        storyId = getIntent().getStringExtra(EXTRA_STORY_ID);
        storyName = getIntent().getStringExtra("STORY_NAME"); // Nhận storyName
        if (storyId == null) {
            Toast.makeText(this, "Lỗi: Không có ID truyện", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        checkAdminStatus();
        setupRecyclerView();
        setupListeners();
        loadVolumes();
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
        volumeList = new ArrayList<>();
        volumeAdapter = new ChapterPhysicalAdapter(this, volumeList, isAdmin);

        volumeAdapter.setOnBuyButtonClickListener(this::addToCart);

        rvVolumes.setLayoutManager(new LinearLayoutManager(this));
        rvVolumes.setAdapter(volumeAdapter);
    }

    private void setupListeners() {
        btnAddVolume.setOnClickListener(v -> {
            if (isAdmin) {
                Intent intent = new Intent(ListChapterPhysical.this, PostChapterPhysical.class);
                intent.putExtra(PostChapterPhysical.EXTRA_STORY_ID, storyId);
                startActivity(intent);
            }
        });

        btnDeleteVolume.setOnClickListener(v -> {
            if (isAdmin) {
                deleteSelectedVolumes();
            }
        });
    }

    private void loadVolumes() {
        db.collection("story").document(storyId)
                .collection("Volumes")
                .orderBy("volumeNumber", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Lỗi tải tập: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (value != null) {
                        volumeList.clear();
                        for (QueryDocumentSnapshot doc : value) {
                            Map<String, Object> data = doc.getData();
                            data.put("id", doc.getId());
                            volumeList.add(data);
                        }
                        volumeAdapter.notifyDataSetChanged();
                    }
                });
    }

    private void deleteSelectedVolumes() {
        List<Map<String, Object>> selectedItems = volumeAdapter.getSelectedItems();
        if (selectedItems.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn tập để xóa", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc chắn muốn xóa " + selectedItems.size() + " tập đã chọn không?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    WriteBatch batch = db.batch();
                    List<Task<QuerySnapshot>> notificationDeleteTasks = new ArrayList<>();

                    for (Map<String, Object> item : selectedItems) {
                        String volumeId = (String) item.get("id");
                        if (volumeId != null) {
                            // Delete the volume document
                            batch.delete(db.collection("story").document(storyId).collection("Volumes").document(volumeId));

                            // Create a task to find and delete related notifications
                            Task<QuerySnapshot> deleteTask = db.collection("notifications")
                                    .whereEqualTo("volumeId", volumeId)
                                    .get();
                            notificationDeleteTasks.add(deleteTask);
                        }
                    }

                    // When all notification search tasks are complete, delete them
                    Tasks.whenAllSuccess(notificationDeleteTasks).addOnSuccessListener(results -> {
                        for (Object result : results) {
                            QuerySnapshot snapshot = (QuerySnapshot) result;
                            for (QueryDocumentSnapshot doc : snapshot) {
                                batch.delete(doc.getReference());
                            }
                        }
                        
                        // Commit all deletions (volumes and notifications)
                        batch.commit().addOnCompleteListener(commitTask -> {
                            if (commitTask.isSuccessful()) {
                                Toast.makeText(ListChapterPhysical.this, "Đã xóa thành công", Toast.LENGTH_SHORT).show();
                                volumeAdapter.clearSelection();
                            } else {
                                Toast.makeText(ListChapterPhysical.this, "Lỗi khi xóa: " + commitTask.getException().getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });

                    }).addOnFailureListener(e -> {
                         Toast.makeText(ListChapterPhysical.this, "Lỗi tìm thông báo: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
                })
                .setNegativeButton("Hủy", null)
                .show();
    }


    private void addToCart(Map<String, Object> volume) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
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

                String uid = user.getUid();
                String volumeId = (String) volume.get("id");
                DocumentReference cartItemRef = db.collection("users").document(uid).collection("cart").document(volumeId);

                 db.runTransaction(transaction -> {
                    DocumentSnapshot snapshot = transaction.get(cartItemRef);

                    if (snapshot.exists()) {
                        // Item exists, increment quantity
                        long newQuantity = snapshot.getLong("quantity") + quantity;
                        transaction.update(cartItemRef, "quantity", newQuantity);
                    } else {
                        // Item does not exist, create new item
                        String displayName = (storyName != null ? storyName : "Truyện") + " - Tập " + volume.get("volumeNumber");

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
}
