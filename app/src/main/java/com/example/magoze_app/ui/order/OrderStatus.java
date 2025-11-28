package com.example.magoze_app.ui.order;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.magoze_app.R;
import com.example.magoze_app.adapter.OrderHistoryAdapter;
import com.example.magoze_app.model.Order;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderStatus extends AppCompatActivity implements OrderHistoryAdapter.OnReceiveButtonClickListener, OrderHistoryAdapter.OnCancelButtonClickListener {

    private Toolbar toolbar;
    private TabLayout tabLayout;
    private RecyclerView rvPending, rvDelivering, rvDelivered, rvCancelled;
    private TextView tvEmptyPending, tvEmptyDelivering, tvEmptyDelivered, tvEmptyCancelled;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private OrderHistoryAdapter pendingAdapter, deliveringAdapter, deliveredAdapter, cancelledAdapter;
    private List<Order> pendingList, deliveringList, deliveredList, cancelledList;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.order_status);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        initViews();
        setupToolbar();
        setupRecyclerViews();
        setupTabLayout();

        loadAllOrders(); 
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tabLayout = findViewById(R.id.tab_layout);

        rvPending = findViewById(R.id.rv_pending_orders);
        rvDelivering = findViewById(R.id.rv_delivering_orders);
        rvDelivered = findViewById(R.id.rv_delivered_orders);
        rvCancelled = findViewById(R.id.rv_cancelled_orders);

        tvEmptyPending = findViewById(R.id.tv_empty_pending);
        tvEmptyDelivering = findViewById(R.id.tv_empty_delivering);
        tvEmptyDelivered = findViewById(R.id.tv_empty_delivered);
        tvEmptyCancelled = findViewById(R.id.tv_empty_cancelled);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerViews() {
        pendingList = new ArrayList<>();
        pendingAdapter = new OrderHistoryAdapter(this, pendingList);
        pendingAdapter.setOnCancelButtonClickListener(this);
        rvPending.setLayoutManager(new LinearLayoutManager(this));
        rvPending.setAdapter(pendingAdapter);

        deliveringList = new ArrayList<>();
        deliveringAdapter = new OrderHistoryAdapter(this, deliveringList);
        deliveringAdapter.setOnReceiveButtonClickListener(this);
        rvDelivering.setLayoutManager(new LinearLayoutManager(this));
        rvDelivering.setAdapter(deliveringAdapter);

        deliveredList = new ArrayList<>();
        deliveredAdapter = new OrderHistoryAdapter(this, deliveredList);
        rvDelivered.setLayoutManager(new LinearLayoutManager(this));
        rvDelivered.setAdapter(deliveredAdapter);
        
        cancelledList = new ArrayList<>();
        cancelledAdapter = new OrderHistoryAdapter(this, cancelledList);
        rvCancelled.setLayoutManager(new LinearLayoutManager(this));
        rvCancelled.setAdapter(cancelledAdapter);
    }

    private void setupTabLayout() {
        updateOrderListView(tabLayout.getSelectedTabPosition());

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                updateOrderListView(tab.getPosition());
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void updateOrderListView(int position) {
        rvPending.setVisibility(position == 0 ? View.VISIBLE : View.GONE);
        tvEmptyPending.setVisibility(pendingList.isEmpty() && position == 0 ? View.VISIBLE : View.GONE);

        rvDelivering.setVisibility(position == 1 ? View.VISIBLE : View.GONE);
        tvEmptyDelivering.setVisibility(deliveringList.isEmpty() && position == 1 ? View.VISIBLE : View.GONE);

        rvDelivered.setVisibility(position == 2 ? View.VISIBLE : View.GONE);
        tvEmptyDelivered.setVisibility(deliveredList.isEmpty() && position == 2 ? View.VISIBLE : View.GONE);
        
        rvCancelled.setVisibility(position == 3 ? View.VISIBLE : View.GONE);
        tvEmptyCancelled.setVisibility(cancelledList.isEmpty() && position == 3 ? View.VISIBLE : View.GONE);
    }

    private void loadAllOrders() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null || currentUser.getEmail() == null) {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("orders")
                .whereEqualTo("customerEmail", currentUser.getEmail())
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    pendingList.clear();
                    deliveringList.clear();
                    deliveredList.clear();
                    cancelledList.clear();

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Order order = doc.toObject(Order.class);
                        order.setId(doc.getId());
                        switch (order.getStatus()) {
                            case "pending":
                                pendingList.add(order);
                                break;
                            case "delivering":
                                deliveringList.add(order);
                                break;
                            case "delivered":
                                deliveredList.add(order);
                                break;
                             case "cancelled":
                                cancelledList.add(order);
                                break;
                        }
                    }
                    pendingAdapter.notifyDataSetChanged();
                    deliveringAdapter.notifyDataSetChanged();
                    deliveredAdapter.notifyDataSetChanged();
                    cancelledAdapter.notifyDataSetChanged();

                    updateOrderListView(tabLayout.getSelectedTabPosition());
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi tải đơn hàng: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }


    @Override
    public void onReceiveClick(Order order) {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận đã nhận hàng")
                .setMessage("Bạn có chắc chắn đã nhận được đơn hàng này không?")
                .setPositiveButton("Xác nhận", (dialog, which) -> {
                    updateOrderStatus(order, "delivered");
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    public void onCancelClick(Order order) {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận hủy đơn hàng")
                .setMessage("Bạn có chắc chắn muốn hủy đơn hàng này không?")
                .setPositiveButton("Xác nhận", (dialog, which) -> {
                    updateOrderStatus(order, "cancelled");
                })
                .setNegativeButton("Không", null)
                .show();
    }

    private void updateOrderStatus(Order order, String newStatus) {
        // Nếu hủy đơn hàng và thanh toán bằng ví, thực hiện hoàn tiền
        if (newStatus.equals("cancelled") && "Ví Magoze".equals(order.getPaymentMethod())) {
            refundWalletAndCancelOrder(order);
        } else {
            // Các trường hợp khác, chỉ cập nhật trạng thái
            db.collection("orders").document(order.getId())
                .update("status", newStatus)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Đã cập nhật trạng thái đơn hàng", Toast.LENGTH_SHORT).show();
                    loadAllOrders();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
        }
    }

    private void refundWalletAndCancelOrder(Order order) {
        if (order.getCustomerEmail() == null || order.getCustomerEmail().isEmpty()) {
            Toast.makeText(this, "Lỗi: Không tìm thấy email người dùng trong đơn hàng.", Toast.LENGTH_SHORT).show();
            return;
        }

        WriteBatch batch = db.batch();

        // 1. Cập nhật trạng thái đơn hàng thành "cancelled"
        DocumentReference orderRef = db.collection("orders").document(order.getId());
        batch.update(orderRef, "status", "cancelled");

        // 2. Hoàn tiền vào ví
        DocumentReference walletRef = db.collection("users").document(order.getCustomerEmail()).collection("wallet").document("main");
        batch.update(walletRef, "balance", FieldValue.increment(order.getTotalPrice()));

        // 3. Thêm giao dịch hoàn tiền vào lịch sử
        DocumentReference transactionRef = walletRef.collection("transactionHistory").document();
        Map<String, Object> transactionData = new HashMap<>();
        transactionData.put("type", "Hoàn tiền");
        transactionData.put("amount", order.getTotalPrice());
        transactionData.put("timestamp", new Date());
        transactionData.put("detail", "Hoàn tiền cho đơn hàng #" + order.getId().substring(0, 6));
        batch.set(transactionRef, transactionData);

        // Thực hiện tất cả các thao tác
        batch.commit().addOnSuccessListener(aVoid -> {
            Toast.makeText(this, "Đã hủy đơn và hoàn tiền vào ví.", Toast.LENGTH_LONG).show();
            loadAllOrders(); // Tải lại tất cả danh sách để cập nhật giao diện
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Lỗi khi hủy đơn hàng: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
}
