package com.example.magoze_app.ui.wallet;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.model.Transaction;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

// SỬA ĐỔI: Chuyển từ Fragment sang AppCompatActivity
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
        setContentView(R.layout.history_wallet); // SỬA ĐỔI: Dùng setContentView

        listHistory = findViewById(R.id.list_history_wallet);
        btnBack = findViewById(R.id.btn_back_history_wallet);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // SỬA ĐỔI: Dùng finish() để quay lại màn hình trước đó (Wallet)
        btnBack.setOnClickListener(v -> finish());

        setupListView();
        checkUserRoleAndLoadHistory();
    }

    private void setupListView() {
        transactionList = new ArrayList<>();
        adapter = new TransactionAdapter(this, transactionList); // SỬA ĐỔI: Dùng 'this' cho context
        listHistory.setAdapter(adapter);
    }

    private void checkUserRoleAndLoadHistory() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("users").document(currentUser.getUid()).get().addOnSuccessListener(documentSnapshot -> {
            Boolean isAdmin = documentSnapshot.getBoolean("isAdmin");
            if (isAdmin != null && isAdmin) {
                loadAllHistory();
            } else {
                loadUserHistory(currentUser.getUid());
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Lỗi khi kiểm tra vai trò người dùng", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadAllHistory() {
        db.collection("transactions")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        transactionList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Transaction transaction = document.toObject(Transaction.class);
                            transactionList.add(transaction);
                        }
                        adapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(this, "Lỗi tải lịch sử: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadUserHistory(String userId) {
        db.collection("users").document(userId).collection("transactions")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        transactionList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Transaction transaction = document.toObject(Transaction.class);
                            transactionList.add(transaction);
                        }
                        adapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(this, "Lỗi tải lịch sử: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
