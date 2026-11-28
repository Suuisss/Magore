package com.example.magoze_app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.magoze_app.R;
import com.example.magoze_app.model.CartItem;
import com.example.magoze_app.model.Order;

import java.util.List;
import java.util.Locale;

/**
 * Adapter cho Quản lý Đơn hàng Admin (OrderManage)
 * CHỨC NĂNG: Hiển thị danh sách đơn hàng với các trạng thái: Chờ xử lý, Đang giao, Đã giao.
 * CÁCH HOẠT ĐỘNG: Dựa vào "status" của từng đơn hàng để hiển thị màu nút bấm và nội dung phù hợp (Xác nhận/Hoàn tất).
 */
public class OrderAdminAdapter extends RecyclerView.Adapter<OrderAdminAdapter.OrderViewHolder> {

    // Biến lưu trữ
    private Context context;
    private List<Order> orderList; // Danh sách đơn hàng
    private OnOrderConfirmListener listener; // Sự kiện bấm nút xác nhận

    // Interface để Activity nhận sự kiện click
    public interface OnOrderConfirmListener {
        void onConfirmClick(int position);
    }

    public OrderAdminAdapter(Context context, List<Order> orderList, OnOrderConfirmListener listener) {
        this.context = context;
        this.orderList = orderList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order_admin, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);
        if (order == null || order.getId() == null) return;

        // 1. Hiển thị thông tin cơ bản
        holder.tvOrderCode.setText("Mã đơn: #" + order.getId().substring(0, 8).toUpperCase());
        holder.tvCustomerName.setText("Người đặt: " + order.getCustomerName());
        holder.tvOrderTotal.setText("Tổng tiền: " + String.format(Locale.getDefault(), "%,.0fđ", order.getTotalPrice()));

        // 2. Xây dựng chuỗi tóm tắt danh sách sản phẩm (Ví dụ: - Conan tập 1 (x2) )
        StringBuilder summary = new StringBuilder();
        if (order.getItems() != null) {
            for (CartItem item : order.getItems()) {
                if(item != null) {
                   summary.append("- ").append(item.getName()).append(" (x").append(item.getQuantity()).append(")\n");
                }
            }
        }
        holder.tvProductSummary.setText(summary.toString().trim());

        // 3. Xử lý hiển thị nút bấm (Button Action) dựa trên trạng thái đơn
        switch (order.getStatus()) {
            case "pending": // Đơn chờ xử lý
                holder.btnAction.setText("Xác nhận giao");
                holder.btnAction.setBackgroundColor(ContextCompat.getColor(context, R.color.green)); // Màu xanh lá
                holder.btnAction.setVisibility(View.VISIBLE);
                break;
            case "delivering": // Đơn đang giao
                holder.btnAction.setText("Hoàn tất");
                holder.btnAction.setBackgroundColor(ContextCompat.getColor(context, R.color.blue)); // Màu xanh dương
                holder.btnAction.setVisibility(View.VISIBLE);
                break;
            default: // Đã giao thành công hoặc Hủy (Không hiện nút nữa)
                holder.btnAction.setVisibility(View.GONE);
                break;
        }

        // 4. Bắt sự kiện bấm nút
        holder.btnAction.setOnClickListener(v -> {
            if (listener != null) {
                listener.onConfirmClick(holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    // ViewHolder
    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderCode, tvCustomerName, tvProductSummary, tvOrderTotal;
        Button btnAction;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderCode = itemView.findViewById(R.id.tv_order_code);
            tvCustomerName = itemView.findViewById(R.id.tv_customer_name);
            tvProductSummary = itemView.findViewById(R.id.tv_product_summary);
            tvOrderTotal = itemView.findViewById(R.id.tv_order_total);
            btnAction = itemView.findViewById(R.id.btn_action); 
        }
    }
}
