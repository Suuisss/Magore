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

public class RevenueAdapter extends RecyclerView.Adapter<RevenueAdapter.ViewHolder> {

    private Context context;
    private List<Map<String, Object>> revenueList;

    public RevenueAdapter(Context context, List<Map<String, Object>> revenueList) {
        this.context = context;
        this.revenueList = revenueList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_revenue_time, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Map<String, Object> item = revenueList.get(position);
        String time = (String) item.get("time");
        String amount = (String) item.get("amount");

        holder.tvTime.setText(time);
        holder.tvAmount.setText(amount);
    }

    @Override
    public int getItemCount() {
        return revenueList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTime, tvAmount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tv_time_revenue);
            tvAmount = itemView.findViewById(R.id.tv_amount_revenue);
        }
    }
}
