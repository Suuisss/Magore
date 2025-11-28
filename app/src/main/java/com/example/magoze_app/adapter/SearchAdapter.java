package com.example.magoze_app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;

import java.util.List;
import java.util.Map;

public class SearchAdapter extends RecyclerView.Adapter<SearchAdapter.SearchViewHolder> {

    private Context context;
    private List<Map<String, Object>> storyList;

    public SearchAdapter(Context context, List<Map<String, Object>> storyList) {
        this.context = context;
        this.storyList = storyList;
    }

    @NonNull
    @Override
    public SearchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // SỬA ĐỔI: Sử dụng item_story.xml thay vì item_search_story.xml
        View view = LayoutInflater.from(context).inflate(R.layout.item_story, parent, false);
        return new SearchViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SearchViewHolder holder, int position) {
        Map<String, Object> story = storyList.get(position);
        
        String name = (String) story.get("name");
        String author = (String) story.get("author");
        String imageUrl = (String) story.get("image_url");

        holder.tvName.setText(name != null ? name : "Không tên");
        holder.tvAuthor.setText(author != null ? author : "Không rõ tác giả");

        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(context).load(imageUrl).placeholder(R.drawable.mangore).into(holder.ivCover);
        } else {
            holder.ivCover.setImageResource(R.drawable.mangore);
        }
        
        holder.itemView.setOnClickListener(v -> {
            // Xử lý mở chi tiết truyện nếu cần
        });
    }

    @Override
    public int getItemCount() {
        return storyList.size();
    }

    public void updateList(List<Map<String, Object>> newList) {
        this.storyList = newList;
        notifyDataSetChanged();
    }

    public static class SearchViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCover;
        TextView tvName, tvAuthor;

        public SearchViewHolder(@NonNull View itemView) {
            super(itemView);
            // SỬA ĐỔI: Ánh xạ theo ID mới trong item_story.xml
            ivCover = itemView.findViewById(R.id.img_item_story);
            tvName = itemView.findViewById(R.id.tv_ten_item_cart);
            tvAuthor = itemView.findViewById(R.id.tv_gia_item_cart);
        }
    }
}
