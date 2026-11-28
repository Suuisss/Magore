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

/**
 * Màn hình Quản lý Đơn hàng (Admin)
 * CHỨC NĂNG: Xem, xác nhận, hủy đơn hàng của toàn hệ thống.
 * CÁCH HOẠT ĐỘNG: Dùng TabLayout chia 3 trạng thái (Chờ, Đang giao, Đã giao). Khi bấm xác nhận sẽ cập nhật Firebase và gửi Email.
 */
public class OrderManage extends AppCompatActivity implements OrderAdminAdapter.OnOrderConfirmListener {

    // Thành phần giao diện
    private Toolbar toolbar; // Thanh tiêu đề
    private TabLayout tabLayout; // Thanh chuyển đổi giữa các Tab
    private RecyclerView rvPending, rvDelivering, rvDelivered; // 3 danh sách cho 3 tab
    private TextView tvEmptyPending, tvEmptyDelivering, tvEmptyDelivered; // Thông báo khi danh sách rỗng

    // Dữ liệu và Firebase
    private FirebaseFirestore db; // Cơ sở dữ liệu
    private OrderAdminAdapter pendingAdapter, deliveringAdapter, deliveredAdapter; // 3 Adapter để hiển thị 3 danh sách
    private List<Order> pendingList, deliveringList, deliveredList; // 3 mảng dữ liệu chứa đơn hàng

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.order_manage);

        db = FirebaseFirestore.getInstance();

        initViews();
        setupToolbar();
        setupRecyclerViews();
        setupTabLayout();

        // Tải toàn bộ đơn hàng ngay khi mở màn hình
        loadAllOrders(); 
    }

    // ==================== 1. KHỞI TẠO GIAO DIỆN ====================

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

    /**
     * Cài đặt 3 danh sách (RecyclerView) riêng biệt cho 3 tab
     */
    private void setupRecyclerViews() {
        // Tab 1: Chờ xử lý
        pendingList = new ArrayList<>();
        pendingAdapter = new OrderAdminAdapter(this, pendingList, this);
        rvPending.setLayoutManager(new LinearLayoutManager(this));
        rvPending.setAdapter(pendingAdapter);

        // Tab 2: Đang giao
        deliveringList = new ArrayList<>();
        deliveringAdapter = new OrderAdminAdapter(this, deliveringList, this);
        rvDelivering.setLayoutManager(new LinearLayoutManager(this));
        rvDelivering.setAdapter(deliveringAdapter);

        // Tab 3: Đã giao
        deliveredList = new ArrayList<>();
        deliveredAdapter = new OrderAdminAdapter(this, deliveredList, this);
        rvDelivered.setLayoutManager(new LinearLayoutManager(this));
        rvDelivered.setAdapter(deliveredAdapter);
    }

    /**
     * Xử lý sự kiện khi bấm chuyển Tab
     */
    private void setupTabLayout() {
        // Mặc định hiển thị tab đầu tiên
        updateOrderListView(tabLayout.getSelectedTabPosition());

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                // Ẩn hiện danh sách tương ứng với tab được chọn
                updateOrderListView(tab.getPosition());
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    /**
     * Hàm ẩn/hiện danh sách dựa trên tab đang chọn (0, 1, hoặc 2)
     */
    private void updateOrderListView(int position) {
        rvPending.setVisibility(position == 0 ? View.VISIBLE : View.GONE);
        tvEmptyPending.setVisibility(pendingList.isEmpty() && position == 0 ? View.VISIBLE : View.GONE);

        rvDelivering.setVisibility(position == 1 ? View.VISIBLE : View.GONE);
        tvEmptyDelivering.setVisibility(deliveringList.isEmpty() && position == 1 ? View.VISIBLE : View.GONE);

        rvDelivered.setVisibility(position == 2 ? View.VISIBLE : View.GONE);
        tvEmptyDelivered.setVisibility(deliveredList.isEmpty() && position == 2 ? View.VISIBLE : View.GONE);
    }

    // ==================== 2. TẢI DỮ LIỆU TỪ FIREBASE ====================

    /**
     * Tải toàn bộ đơn hàng từ Firebase và phân loại vào 3 danh sách dựa trên 'status'
     */
    private void loadAllOrders() {
        db.collection("orders")
                .orderBy("createdAt", Query.Direction.DESCENDING) // Đơn mới nhất lên đầu
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    // Xóa dữ liệu cũ để tránh trùng lặp
                    pendingList.clear();
                    deliveringList.clear();
                    deliveredList.clear();

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Order order = doc.toObject(Order.class);
                        order.setId(doc.getId());

                        // Phân loại đơn hàng dựa trên trạng thái (status)
                        switch (order.getStatus()) {
                            case "pending": // Chờ xử lý
                                pendingList.add(order);
                                break;
                            case "delivering": // Đang giao
                                deliveringList.add(order);
                                break;
                            case "delivered": // Đã giao thành công
                                deliveredList.add(order);
                                break;
                            // "cancelled" (Đã hủy) không cần hiển thị trong 3 tab này
                        }
                    }
                    // Cập nhật giao diện
                    pendingAdapter.notifyDataSetChanged();
                    deliveringAdapter.notifyDataSetChanged();
                    deliveredAdapter.notifyDataSetChanged();

                    updateOrderListView(tabLayout.getSelectedTabPosition());
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi tải đơn hàng: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    // ==================== 3. XỬ LÝ LOGIC (XÁC NHẬN/HỦY ĐƠN) ====================

    /**
     * Sự kiện khi bấm nút "Xác nhận" (hoặc nút thao tác) trên từng đơn hàng
     */
    @Override
    public void onConfirmClick(int position) {
        int selectedTab = tabLayout.getSelectedTabPosition();
        Order order;
        String nextStatus;
        String confirmText;

        // Xác định đơn hàng và trạng thái tiếp theo dựa trên tab hiện tại
        if (selectedTab == 0) { // Tab Chờ -> Chuyển sang Đang giao
            order = pendingList.get(position);
            nextStatus = "delivering";
            confirmText = "Xác nhận giao hàng";
        } else if (selectedTab == 1) { // Tab Đang giao -> Chuyển sang Đã giao
            order = deliveringList.get(position);
            nextStatus = "delivered";
            confirmText = "Xác nhận đã giao";
        } else {
            return; // Tab Đã giao thì không còn nút xác nhận
        }

        String message = "Đơn hàng #" + order.getId().substring(0, 8);

        // Hiển thị hộp thoại xác nhận
        new AlertDialog.Builder(this)
                .setTitle("Xử lý đơn hàng")
                .setMessage(message)
                .setPositiveButton(confirmText, (dialog, which) -> {
                    // Nếu đồng ý -> Cập nhật trạng thái
                    updateOrderStatus(order, nextStatus, position);
                })
                .setNegativeButton("Hủy đơn hàng", (dialog, which) -> {
                    // Nếu bấm hủy đơn -> Hiển thị cảnh báo lần nữa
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

    /**
     * Cập nhật trạng thái đơn hàng lên Firebase và gửi Email thông báo
     */
    private void updateOrderStatus(Order order, String newStatus, int position) {
        db.collection("orders").document(order.getId())
                .update("status", newStatus)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Đã cập nhật trạng thái: " + newStatus, Toast.LENGTH_SHORT).show();

                    // 1. Gửi email thông báo cho khách hàng (Chạy ngầm)
                    sendEmailNotification(order, newStatus);

                    // 2. Cập nhật giao diện (UI) ngay lập tức (Không cần tải lại từ server)
                    int currentTab = tabLayout.getSelectedTabPosition();
                    
                    // Xóa đơn khỏi danh sách hiện tại
                    if (currentTab == 0 && position < pendingList.size()) {
                        pendingList.remove(position);
                    } else if (currentTab == 1 && position < deliveringList.size()) {
                        deliveringList.remove(position);
                    } else if (currentTab == 2 && position < deliveredList.size()) {
                        deliveredList.remove(position);
                    }

                    // Nếu trạng thái mới không phải là "Hủy" -> Thêm vào danh sách mới tương ứng
                    order.setStatus(newStatus);
                    if (newStatus.equals("delivering")) {
                        deliveringList.add(0, order); // Thêm vào đầu danh sách đang giao
                    } else if (newStatus.equals("delivered")) {
                        deliveredList.add(0, order); // Thêm vào đầu danh sách đã giao
                    }
                    
                    // Cập nhật lại toàn bộ Adapter
                    pendingAdapter.notifyDataSetChanged();
                    deliveringAdapter.notifyDataSetChanged();
                    deliveredAdapter.notifyDataSetChanged();
                    updateOrderListView(tabLayout.getSelectedTabPosition());
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi cập nhật: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    /**
     * Hàm gửi Email thông báo trạng thái đơn hàng
     */
    private void sendEmailNotification(Order order, String status) {
        if (order.getCustomerEmail() == null || order.getCustomerEmail().isEmpty()) return;

        String subject = "";
        String body = "";
        String orderIdShort = order.getId().substring(0, 8); // Lấy 8 ký tự đầu của mã đơn

        // Tạo nội dung email tùy theo trạng thái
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

        // Gọi lớp EmailSender (chạy AsyncTask) để gửi đi
        if (!subject.isEmpty()) {
            new EmailSender(this, order.getCustomerEmail(), subject, body).execute();
        }
    }
}
