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

public class LibraryStoryAdapter extends RecyclerView.Adapter<LibraryStoryAdapter.ViewHolder> {

    private Context context;
    private List<Map<String, Object>> storyList;
    private OnStoryClickListener listener;

    public interface OnStoryClickListener {
        void onStoryClick(String storyId);
    }

    public LibraryStoryAdapter(Context context, List<Map<String, Object>> storyList, OnStoryClickListener listener) {
        this.context = context;
        this.storyList = storyList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_library_story, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Map<String, Object> story = storyList.get(position);
        if (story == null) return;

        String name = (String) story.get("name");
        String coverUrl = (String) story.get("coverUrl");
        String storyId = (String) story.get("id");

        holder.tvStoryName.setText(name);

        if (coverUrl != null && !coverUrl.isEmpty()) {
            Glide.with(context).load(coverUrl).placeholder(R.drawable.story).into(holder.ivStoryCover);
        } else {
            holder.ivStoryCover.setImageResource(R.drawable.story);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null && storyId != null) {
                listener.onStoryClick(storyId);
            }
        });
    }

    @Override
    public int getItemCount() {
        return storyList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivStoryCover;
        TextView tvStoryName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivStoryCover = itemView.findViewById(R.id.iv_story_cover);
            tvStoryName = itemView.findViewById(R.id.tv_story_name);
        }
    }
}
