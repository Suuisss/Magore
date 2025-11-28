package com.example.magoze_app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.magoze_app.R;
import com.example.magoze_app.model.CartItem;
import com.example.magoze_app.model.Order;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class OrderHistoryAdapter extends RecyclerView.Adapter<OrderHistoryAdapter.ViewHolder> {

    private Context context;
    private List<Order> orderList;
    private OnReceiveButtonClickListener receiveListener;
    private OnCancelButtonClickListener cancelListener;

    public interface OnReceiveButtonClickListener {
        void onReceiveClick(Order order);
    }
    
    public interface OnCancelButtonClickListener {
        void onCancelClick(Order order);
    }

    public void setOnReceiveButtonClickListener(OnReceiveButtonClickListener listener) {
        this.receiveListener = listener;
    }
    
    public void setOnCancelButtonClickListener(OnCancelButtonClickListener listener) {
        this.cancelListener = listener;
    }

    public OrderHistoryAdapter(Context context, List<Order> orderList) {
        this.context = context;
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orderList.get(position);
        if (order == null) return;

        if (order.getId() != null) {
            holder.tvOrderCode.setText("Mã đơn: #" + order.getId().substring(0, 8).toUpperCase());
        }

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        if (order.getCreatedAt() != null) {
            holder.tvOrderDate.setText("Ngày đặt: " + sdf.format(order.getCreatedAt()));
        }

        holder.tvOrderTotal.setText(String.format(Locale.getDefault(), "Tổng tiền: %,.0fđ", order.getTotalPrice()));

        StringBuilder summary = new StringBuilder();
        if (order.getItems() != null) {
            for (CartItem item : order.getItems()) {
                if (item != null) {
                    summary.append("- ").append(item.getName()).append(" (x").append(item.getQuantity()).append(")\n");
                }
            }
        }
        holder.tvProductSummary.setText(summary.toString().trim());

        // Hiển thị các nút tương ứng mà không cần set text cho trạng thái
        holder.btnReceiveOrder.setVisibility(View.GONE);
        holder.btnCancelOrder.setVisibility(View.GONE);
        
        if(order.getStatus() != null) {
            switch (order.getStatus()) {
                case "pending":
                    holder.btnCancelOrder.setVisibility(View.VISIBLE);
                    break;
                case "delivering":
                    holder.btnReceiveOrder.setVisibility(View.VISIBLE);
                    break;
                case "delivered":
                    // Không làm gì
                    break;
                case "cancelled":
                    // Không làm gì
                    break;
            }
        }

        holder.btnReceiveOrder.setOnClickListener(v -> {
            if (receiveListener != null) {
                receiveListener.onReceiveClick(order);
            }
        });
        
        holder.btnCancelOrder.setOnClickListener(v -> {
            if (cancelListener != null) {
                cancelListener.onCancelClick(order);
            }
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderCode, tvOrderDate, tvProductSummary, tvOrderTotal;
        Button btnReceiveOrder, btnCancelOrder;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderCode = itemView.findViewById(R.id.tv_order_code);
            tvOrderDate = itemView.findViewById(R.id.tv_order_date);
            tvProductSummary = itemView.findViewById(R.id.tv_product_summary);
            tvOrderTotal = itemView.findViewById(R.id.tv_order_total);
            btnReceiveOrder = itemView.findViewById(R.id.btn_receive_order);
            btnCancelOrder = itemView.findViewById(R.id.btn_cancel_order);
            // Đã xóa tham chiếu đến tv_order_status ở đây
        }
    }
}
