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

public class StoryAdapter extends RecyclerView.Adapter<StoryAdapter.StoryViewHolder> {

    private Context context;
    private List<Map<String, Object>> storyList;
    private OnStoryClickListener listener;

    public interface OnStoryClickListener {
        void onStoryClick(Map<String, Object> storyData);
    }

    public StoryAdapter(Context context, List<Map<String, Object>> storyList, OnStoryClickListener listener) {
        this.context = context;
        this.storyList = storyList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public StoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_story_home, parent, false);
        return new StoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StoryViewHolder holder, int position) {
        Map<String, Object> story = storyList.get(position);
        
        // Tên truyện: lấy từ "name" hoặc "title"
        String title = null;
        if (story.containsKey("name")) {
            title = (String) story.get("name");
        } else if (story.containsKey("title")) {
            title = (String) story.get("title");
        }
        
        // Ảnh bìa: lấy từ "coverUrl" hoặc "cover_image" hoặc "image_url"
        String coverUrl = null;
        if (story.containsKey("coverUrl")) {
            coverUrl = (String) story.get("coverUrl");
        } else if (story.containsKey("cover_image")) {
            coverUrl = (String) story.get("cover_image");
        } else if (story.containsKey("image_url")) {
            coverUrl = (String) story.get("image_url");
        }

        holder.tvTitle.setText(title != null ? title : "Chưa có tên");

        if (coverUrl != null && !coverUrl.isEmpty()) {
            Glide.with(context)
                    .load(coverUrl)
                    .placeholder(R.drawable.mangore) // Ảnh mặc định khi tải
                    .error(R.drawable.mangore) // Ảnh hiển thị khi lỗi
                    .into(holder.ivCover);
        } else {
            holder.ivCover.setImageResource(R.drawable.mangore);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onStoryClick(story);
            }
        });
    }

    @Override
    public int getItemCount() {
        return storyList.size();
    }

    public static class StoryViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCover;
        TextView tvTitle;

        public StoryViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCover = itemView.findViewById(R.id.iv_story_cover);
            tvTitle = itemView.findViewById(R.id.tv_story_title);
        }
    }
}
