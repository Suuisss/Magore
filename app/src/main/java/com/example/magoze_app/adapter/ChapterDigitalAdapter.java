package com.example.magoze_app.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ChapterDigitalAdapter extends RecyclerView.Adapter<ChapterDigitalAdapter.ViewHolder> {

    private Context context;
    private List<Map<String, Object>> chapterList;
    private Set<String> purchasedChapterIds;
    private List<Map<String, Object>> selectedItems = new ArrayList<>(); // Danh sách các mục được chọn
    private OnChapterClickListener itemClickListener;
    private OnBuyButtonClickListener buyButtonClickListener;
    private boolean isAdmin;

    // Interfaces
    public interface OnChapterClickListener {
        void onChapterClick(Map<String, Object> chapter);
    }

    public interface OnBuyButtonClickListener {
        void onBuyButtonClick(Map<String, Object> chapter);
    }

    public ChapterDigitalAdapter(Context context, List<Map<String, Object>> chapterList, Set<String> purchasedChapterIds, OnChapterClickListener listener, boolean isAdmin) {
        this.context = context;
        this.chapterList = chapterList;
        this.purchasedChapterIds = purchasedChapterIds;
        this.itemClickListener = listener;
        this.isAdmin = isAdmin;
    }

    public void setOnBuyButtonClickListener(OnBuyButtonClickListener listener) {
        this.buyButtonClickListener = listener;
    }

    public void setPurchasedChapterIds(Set<String> purchasedChapterIds) {
        this.purchasedChapterIds = purchasedChapterIds;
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
        View view = LayoutInflater.from(context).inflate(R.layout.item_story_chapter_digi, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Map<String, Object> chapter = chapterList.get(position);

        String chapterId = (String) chapter.get("id");
        String title = (String) chapter.get("title");
        long cost = (chapter.get("cost") instanceof Number) ? ((Number) chapter.get("cost")).longValue() : 0;

        holder.tvTitle.setText(title != null ? title : "Chapter " + (position + 1));

        boolean isPurchased = purchasedChapterIds.contains(chapterId);

        if (cost == 0 || isPurchased) {
            holder.btnBuy.setText("Đọc");
        } else {
            holder.btnBuy.setText(String.format("%,dđ", cost));
        }

        String coverUrl = (String) chapter.get("coverUrl");
        if (coverUrl != null && !coverUrl.isEmpty()) {
            Glide.with(context).load(coverUrl).placeholder(R.drawable.story).into(holder.ivCover);
        } else {
            holder.ivCover.setImageResource(R.drawable.story);
        }

        // Thêm lại logic ẩn nút cho admin
        holder.btnBuy.setVisibility(isAdmin ? View.GONE : View.VISIBLE);

        // Xử lý click để chọn/bỏ chọn
        holder.itemView.setOnClickListener(v -> {
            if (isAdmin) {
                if (selectedItems.contains(chapter)) {
                    selectedItems.remove(chapter);
                    holder.itemView.setBackgroundColor(Color.TRANSPARENT);
                } else {
                    selectedItems.add(chapter);
                    holder.itemView.setBackgroundColor(Color.LTGRAY);
                }
            } else if (itemClickListener != null) {
                // Nếu không phải admin, giữ lại hành vi click để đọc
                itemClickListener.onChapterClick(chapter);
            }
        });

        // Cập nhật màu nền khi tái sử dụng view
        if (selectedItems.contains(chapter)) {
            holder.itemView.setBackgroundColor(Color.LTGRAY);
        } else {
            holder.itemView.setBackgroundColor(Color.TRANSPARENT);
        }

        holder.btnBuy.setOnClickListener(v -> {
            if (cost == 0 || isPurchased) {
                if (itemClickListener != null) {
                    itemClickListener.onChapterClick(chapter);
                }
            } else {
                if (buyButtonClickListener != null) {
                    buyButtonClickListener.onBuyButtonClick(chapter);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return chapterList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCover;
        TextView tvTitle;
        Button btnBuy;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCover = itemView.findViewById(R.id.iv_chapter_cover);
            tvTitle = itemView.findViewById(R.id.tv_chapter_title);
            btnBuy = itemView.findViewById(R.id.btn_buy);
        }
    }
}
