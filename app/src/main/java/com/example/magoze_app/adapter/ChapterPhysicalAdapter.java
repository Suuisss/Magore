package com.example.magoze_app.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;
import com.example.magoze_app.model.Order;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ChapterPhysicalAdapter extends RecyclerView.Adapter<ChapterPhysicalAdapter.ViewHolder> {

    private Context context;
    private List<Map<String, Object>> volumeList;
    private List<Map<String, Object>> selectedItems = new ArrayList<>();
    private OnBuyButtonClickListener buyButtonClickListener;
    private boolean isAdmin;

    public interface OnBuyButtonClickListener {
        void onBuyButtonClick(Map<String, Object> volume);
    }

    public ChapterPhysicalAdapter(Context context, List<Map<String, Object>> volumeList, boolean isAdmin) {
        this.context = context;
        this.volumeList = volumeList;
        this.isAdmin = isAdmin;
    }

    public void setOnBuyButtonClickListener(OnBuyButtonClickListener listener) {
        this.buyButtonClickListener = listener;
    }

    public List<Map<String, Object>> getSelectedItems() {
        return selectedItems;
    }

    public void clearSelection() {
        selectedItems.clear();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_story_chapter_phys, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Map<String, Object> volume = volumeList.get(position);

        Object volNumObj = volume.get("volumeNumber");
        String volNumStr = volNumObj != null ? String.valueOf(volNumObj) : "?";

        Object priceObj = volume.get("price");
        long price = 0;
        if (priceObj instanceof Number) {
            price = ((Number) priceObj).longValue();
        }

        Object stockObj = volume.get("stock");
        long stock = 0;
        if (stockObj instanceof Number) {
            stock = ((Number) stockObj).longValue();
        }

        holder.tvVolumeNumber.setText("Tập " + volNumStr);
        holder.tvVolumePrice.setText(String.format("%,dđ", price));
        holder.tvVolumeStock.setText("Số lượng: " + stock);

        if (stock <= 0) {
            holder.tvVolumeStock.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
            holder.tvVolumeStock.setText("Hết hàng");
            holder.ic_add_cart.setEnabled(false);
            holder.ic_add_cart.setAlpha(0.5f);
        } else {
            holder.tvVolumeStock.setTextColor(context.getResources().getColor(R.color.black));
            holder.ic_add_cart.setEnabled(true);
            holder.ic_add_cart.setAlpha(1.0f);
        }

        String coverUrl = (String) volume.get("coverUrl");
        if (coverUrl != null && !coverUrl.isEmpty()) {
            Glide.with(context).load(coverUrl).placeholder(R.drawable.story).into(holder.ivVolumeCover);
        } else {
            holder.ivVolumeCover.setImageResource(R.drawable.story);
        }

        // Thêm lại logic ẩn nút cho admin
        holder.ic_add_cart.setVisibility(isAdmin ? View.GONE : View.VISIBLE);

        holder.ic_add_cart.setOnClickListener(v -> {
            if (buyButtonClickListener != null) {
                buyButtonClickListener.onBuyButtonClick(volume);
            }
        });

        // Xử lý click để chọn/bỏ chọn
        holder.itemView.setOnClickListener(v -> {
            if (isAdmin) {
                if (selectedItems.contains(volume)) {
                    selectedItems.remove(volume);
                    holder.itemView.setBackgroundColor(Color.TRANSPARENT);
                } else {
                    selectedItems.add(volume);
                    holder.itemView.setBackgroundColor(Color.LTGRAY);
                }
            }
        });

        // Cập nhật màu nền khi tái sử dụng view
        if (selectedItems.contains(volume)) {
            holder.itemView.setBackgroundColor(Color.LTGRAY);
        } else {
            holder.itemView.setBackgroundColor(Color.TRANSPARENT);
        }
    }

    @Override
    public int getItemCount() {
        return volumeList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivVolumeCover;
        TextView tvVolumeNumber, tvVolumePrice, tvVolumeStock;
        ImageView ic_add_cart;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivVolumeCover = itemView.findViewById(R.id.iv_volume_cover);
            tvVolumeNumber = itemView.findViewById(R.id.tv_volume_number);
            tvVolumePrice = itemView.findViewById(R.id.tv_volume_price);
            tvVolumeStock = itemView.findViewById(R.id.tv_volume_stock);
            ic_add_cart = itemView.findViewById(R.id.iv_add_cart);
        }
    }
}
