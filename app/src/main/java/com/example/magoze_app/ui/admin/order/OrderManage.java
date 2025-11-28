package com.example.magoze_app.ui.admin.order;

import android.os.Bundle;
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
import com.example.magoze_app.adapter.OrderAdminAdapter;
import com.example.magoze_app.model.Order;
import com.example.magoze_app.utils.EmailSender;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class OrderManage extends AppCompatActivity implements OrderAdminAdapter.OnOrderConfirmListener {

    private Toolbar toolbar;
    private TabLayout tabLayout;
    private RecyclerView rvPending, rvDelivering, rvDelivered;
    private TextView tvEmptyPending, tvEmptyDelivering, tvEmptyDelivered;

    private FirebaseFirestore db;
    private OrderAdminAdapter pendingAdapter, deliveringAdapter, deliveredAdapter;
    private List<Order> pendingList, deliveringList, deliveredList;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.order_manage);

        db = FirebaseFirestore.getInstance();

        initViews();
        setupToolbar();
        setupRecyclerViews();
        setupTabLayout();

        loadAllOrders(); // Tải tất cả đơn hàng một lần lúc khởi động
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tabLayout = findViewById(R.id.tab_layout_admin);

        rvPending = findViewById(R.id.rv_pending_orders);
        rvDelivering = findViewById(R.id.rv_delivering_orders);
        rvDelivered = findViewById(R.id.rv_delivered_orders);

        tvEmptyPending = findViewById(R.id.tv_empty_pending);
        tvEmptyDelivering = findViewById(R.id.tv_empty_delivering);
        tvEmptyDelivered = findViewById(R.id.tv_empty_delivered);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerViews() {
        pendingList = new ArrayList<>();
        pendingAdapter = new OrderAdminAdapter(this, pendingList, this);
        rvPending.setLayoutManager(new LinearLayoutManager(this));
        rvPending.setAdapter(pendingAdapter);

        deliveringList = new ArrayList<>();
        deliveringAdapter = new OrderAdminAdapter(this, deliveringList, this);
        rvDelivering.setLayoutManager(new LinearLayoutManager(this));
        rvDelivering.setAdapter(deliveringAdapter);

        deliveredList = new ArrayList<>();
        deliveredAdapter = new OrderAdminAdapter(this, deliveredList, this);
        rvDelivered.setLayoutManager(new LinearLayoutManager(this));
        rvDelivered.setAdapter(deliveredAdapter);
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
    }

    private void loadAllOrders() {
        db.collection("orders")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    pendingList.clear();
                    deliveringList.clear();
                    deliveredList.clear();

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
                        }
                    }
                    pendingAdapter.notifyDataSetChanged();
                    deliveringAdapter.notifyDataSetChanged();
                    deliveredAdapter.notifyDataSetChanged();

                    updateOrderListView(tabLayout.getSelectedTabPosition());
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi tải đơn hàng: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public void onConfirmClick(int position) {
        int selectedTab = tabLayout.getSelectedTabPosition();
        Order order;
        String nextStatus;
        String confirmText;

        if (selectedTab == 0) {
            order = pendingList.get(position);
            nextStatus = "delivering";
            confirmText = "Xác nhận giao hàng";
        } else if (selectedTab == 1) {
            order = deliveringList.get(position);
            nextStatus = "delivered";
            confirmText = "Xác nhận đã giao";
        } else {
            return; 
        }

        String message = "Đơn hàng #" + order.getId().substring(0, 8);

        new AlertDialog.Builder(this)
                .setTitle("Xử lý đơn hàng")
                .setMessage(message)
                .setPositiveButton(confirmText, (dialog, which) -> {
                    updateOrderStatus(order, nextStatus, position);
                })
                .setNegativeButton("Hủy đơn hàng", (dialog, which) -> {
                    // Xác nhận lại lần nữa trước khi hủy
                    new AlertDialog.Builder(this)
                            .setTitle("Cảnh báo")
                            .setMessage("Bạn có chắc chắn muốn hủy đơn hàng này không?")
                            .setPositiveButton("Đồng ý hủy", (d, w) -> updateOrderStatus(order, "cancelled", position))
                            .setNegativeButton("Quay lại", null)
                            .show();
                })
                .setNeutralButton("Đóng", null)
                .show();
    }

    private void updateOrderStatus(Order order, String newStatus, int position) {
        db.collection("orders").document(order.getId())
                .update("status", newStatus)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Đã cập nhật trạng thái: " + newStatus, Toast.LENGTH_SHORT).show();

                    // Gửi email thông báo cho khách hàng
                    sendEmailNotification(order, newStatus);

                    // Cập nhật UI List
                    int currentTab = tabLayout.getSelectedTabPosition();
                    
                    // Xóa khỏi list hiện tại
                    if (currentTab == 0 && position < pendingList.size()) {
                        pendingList.remove(position);
                    } else if (currentTab == 1 && position < deliveringList.size()) {
                        deliveringList.remove(position);
                    } else if (currentTab == 2 && position < deliveredList.size()) {
                        deliveredList.remove(position);
                    }

                    // Nếu là chuyển trạng thái tiếp theo (không phải hủy), thêm vào list mới
                    order.setStatus(newStatus);
                    if (newStatus.equals("delivering")) {
                        deliveringList.add(0, order);
                    } else if (newStatus.equals("delivered")) {
                        deliveredList.add(0, order);
                    }
                    // Nếu là "cancelled" thì chỉ xóa khỏi list hiện tại (đã làm ở trên)
                    
                    pendingAdapter.notifyDataSetChanged();
                    deliveringAdapter.notifyDataSetChanged();
                    deliveredAdapter.notifyDataSetChanged();
                    updateOrderListView(tabLayout.getSelectedTabPosition());
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi cập nhật: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void sendEmailNotification(Order order, String status) {
        if (order.getCustomerEmail() == null || order.getCustomerEmail().isEmpty()) return;

        String subject = "";
        String body = "";
        String orderIdShort = order.getId().substring(0, 8);

        if (status.equals("delivering")) {
            subject = "Đơn hàng Magoze đang được giao";
            body = "Xin chào " + order.getCustomerName() + ",\n\n" +
                   "Đơn hàng #" + orderIdShort + " của bạn đã được xác nhận và đang trên đường giao đến bạn.\n" +
                   "Vui lòng chú ý điện thoại để nhận hàng.\n\n" +
                   "Cảm ơn bạn đã mua sắm tại Magoze!";
        } else if (status.equals("delivered")) {
            subject = "Đơn hàng Magoze đã giao thành công";
            body = "Xin chào " + order.getCustomerName() + ",\n\n" +
                   "Đơn hàng #" + orderIdShort + " đã được giao thành công.\n" +
                   "Hy vọng bạn hài lòng với sản phẩm.\n\n" +
                   "Cảm ơn bạn đã mua sắm tại Magoze!";
        } else if (status.equals("cancelled")) {
            subject = "Đơn hàng Magoze đã bị hủy";
            body = "Xin chào " + order.getCustomerName() + ",\n\n" +
                   "Rất tiếc, đơn hàng #" + orderIdShort + " của bạn đã bị hủy theo yêu cầu hoặc do sự cố.\n" +
                   "Nếu bạn đã thanh toán online, tiền sẽ được hoàn lại vào ví trong thời gian sớm nhất.\n" +
                   "Vui lòng liên hệ bộ phận hỗ trợ nếu có thắc mắc.\n\n" +
                   "Trân trọng,\nMagoze App";
        }

        if (!subject.isEmpty()) {
            new EmailSender(this, order.getCustomerEmail(), subject, body).execute();
        }
    }
}
