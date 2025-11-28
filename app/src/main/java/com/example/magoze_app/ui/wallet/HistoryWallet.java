package com.example.magoze_app.ui.wallet;

import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.adapter.TransactionAdapter;
import com.example.magoze_app.model.Transaction;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class HistoryWallet extends AppCompatActivity {

    private ListView listHistory;
    private ImageView btnBack;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private TransactionAdapter adapter;
    private List<Transaction> transactionList;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.history_wallet);

        listHistory = findViewById(R.id.list_history_wallet);
        btnBack = findViewById(R.id.btn_back_history_wallet);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        btnBack.setOnClickListener(v -> finish());

        setupListView();
        loadAllTransactions();
    }

    private void setupListView() {
        transactionList = new ArrayList<>();
        adapter = new TransactionAdapter(this, transactionList);
        listHistory.setAdapter(adapter);
    }

    private void loadAllTransactions() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null || currentUser.getEmail() == null) {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show();
            return;
        }
        String userEmail = currentUser.getEmail();

        // 1. Task để lấy lịch sử giao dịch từ wallet
        Task<QuerySnapshot> walletHistoryTask = db.collection("users").document(userEmail)
                .collection("wallet").document("main")
                .collection("transactionHistory")
                .get();

        // 2. Task để lấy lịch sử mua chương từ library
        Task<QuerySnapshot> purchaseHistoryTask = db.collection("users").document(userEmail)
                .collection("library")
                .whereEqualTo("type", "digital_purchase")
                .get();

        // Gộp 2 task lại
        Tasks.whenAllSuccess(walletHistoryTask, purchaseHistoryTask).addOnSuccessListener(results -> {
            transactionList.clear();

            // Xử lý kết quả từ walletHistoryTask
            QuerySnapshot walletSnaps = (QuerySnapshot) results.get(0);
            for (QueryDocumentSnapshot doc : walletSnaps) {
                try {
                    Transaction tx = new Transaction();
                    tx.setType(doc.getString("type"));
                    tx.setDetail(doc.getString("detail"));
                    if (doc.get("amount") instanceof Number) {
                        tx.setAmount(((Number) doc.get("amount")).doubleValue());
                    }
                    if (doc.get("timestamp") instanceof Timestamp) {
                        tx.setTimestamp(((Timestamp) doc.get("timestamp")).toDate());
                    } else {
                        tx.setTimestamp(new java.util.Date());
                    }
                    transactionList.add(tx);
                } catch (Exception e) {
                    Log.e("HistoryWallet", "Error parsing wallet transaction " + doc.getId(), e);
                }
            }

            // Xử lý kết quả từ purchaseHistoryTask
            QuerySnapshot purchaseSnaps = (QuerySnapshot) results.get(1);
            for (QueryDocumentSnapshot doc : purchaseSnaps) {
                try {
                    Transaction tx = new Transaction();
                    tx.setType("purchase"); // Đặt type là 'purchase'
                    // Bạn có thể lấy tên chương nếu cần, nhưng ở đây ta dùng detail chung
                    tx.setDetail("Mua chương truyện"); 

                    if (doc.get("price") instanceof Number) {
                         // Giá mua là số âm để hiển thị là một khoản trừ
                        tx.setAmount(-((Number) doc.get("price")).doubleValue());
                    }
                    if (doc.get("addedAt") instanceof Timestamp) {
                        tx.setTimestamp(((Timestamp) doc.get("addedAt")).toDate());
                    } else {
                        tx.setTimestamp(new java.util.Date());
                    }
                    transactionList.add(tx);
                } catch (Exception e) {
                    Log.e("HistoryWallet", "Error parsing purchase transaction " + doc.getId(), e);
                }
            }

            // Sắp xếp lại toàn bộ danh sách theo thời gian mới nhất
            Collections.sort(transactionList, (t1, t2) -> t2.getTimestamp().compareTo(t1.getTimestamp()));

            if (transactionList.isEmpty()) {
                Toast.makeText(this, "Chưa có giao dịch nào.", Toast.LENGTH_SHORT).show();
            }

            adapter.notifyDataSetChanged();

        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Lỗi tải lịch sử: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
}
