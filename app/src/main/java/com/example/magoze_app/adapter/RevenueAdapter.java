package com.example.magoze_app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.magoze_app.R;

import java.util.List;
import java.util.Map;

/**
 * Adapter cho Báo cáo Doanh thu Tổng hợp (Revenue Report)
 * CHỨC NĂNG: Hiển thị danh sách doanh thu theo từng mốc thời gian (Tháng/Năm).
 * CÁCH HOẠT ĐỘNG: Nhận danh sách Map chứa {time, amount} từ AnaReportTotalDetail và hiển thị lên layout item_revenue_time.
 */
public class RevenueAdapter extends RecyclerView.Adapter<RevenueAdapter.ViewHolder> {

    private Context context;
    private List<Map<String, Object>> revenueList; // Danh sách dữ liệu doanh thu

    public RevenueAdapter(Context context, List<Map<String, Object>> revenueList) {
        this.context = context;
        this.revenueList = revenueList;
    }

    // Tạo ViewHolder
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_revenue_time, parent, false);
        return new ViewHolder(view);
    }

    // Gán dữ liệu vào View
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Map<String, Object> item = revenueList.get(position);
        
        // Lấy dữ liệu từ Map
        String time = (String) item.get("time"); // Ví dụ: "Tháng 11/2024"
        String amount = (String) item.get("amount"); // Ví dụ: "1,500,000 VND"

        // Hiển thị lên Textview
        holder.tvTime.setText(time);
        holder.tvAmount.setText(amount);
    }

    @Override
    public int getItemCount() {
        return revenueList.size();
    }

    // ViewHolder
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTime, tvAmount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tv_time_revenue);
            tvAmount = itemView.findViewById(R.id.tv_amount_revenue);
        }
    }
}
