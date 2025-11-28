package com.example.magoze_app.adapter;

import android.content.Context;
import android.graphics.Color;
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

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class OrderAdminAdapter extends RecyclerView.Adapter<OrderAdminAdapter.OrderViewHolder> {

    private Context context;
    private List<Order> orderList;
    private OnOrderConfirmListener listener;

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

        holder.tvOrderCode.setText("Mã đơn: #" + order.getId().substring(0, 8).toUpperCase());
        holder.tvCustomerName.setText("Người đặt: " + order.getCustomerName());
        holder.tvOrderTotal.setText("Tổng tiền: " + String.format(Locale.getDefault(), "%,.0fđ", order.getTotalPrice()));

        // Build product summary string
        StringBuilder summary = new StringBuilder();
        if (order.getItems() != null) {
            for (CartItem item : order.getItems()) {
                if(item != null) {
                   summary.append("- ").append(item.getName()).append(" (x").append(item.getQuantity()).append(")\n");
                }
            }
        }
        holder.tvProductSummary.setText(summary.toString().trim());

        // Logic hiển thị nút theo trạng thái
        switch (order.getStatus()) {
            case "pending":
                holder.btnAction.setText("Xác nhận giao");
                holder.btnAction.setBackgroundColor(ContextCompat.getColor(context, R.color.green)); // Màu xanh
                holder.btnAction.setVisibility(View.VISIBLE);
                break;
            case "delivering":
                holder.btnAction.setText("Hoàn tất");
                holder.btnAction.setBackgroundColor(ContextCompat.getColor(context, R.color.blue)); // Màu xanh dương
                holder.btnAction.setVisibility(View.VISIBLE);
                break;
            default: // "delivered" or other statuses
                holder.btnAction.setVisibility(View.GONE);
                break;
        }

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

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderCode, tvCustomerName, tvProductSummary, tvOrderTotal;
        Button btnAction;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderCode = itemView.findViewById(R.id.tv_order_code);
            tvCustomerName = itemView.findViewById(R.id.tv_customer_name);
            tvProductSummary = itemView.findViewById(R.id.tv_product_summary);
            tvOrderTotal = itemView.findViewById(R.id.tv_order_total);
            btnAction = itemView.findViewById(R.id.btn_action); // Sửa ID ở đây
        }
    }
}
