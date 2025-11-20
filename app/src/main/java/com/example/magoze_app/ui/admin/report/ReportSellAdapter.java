package com.example.magoze_app.ui.admin.report;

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
import java.util.Locale;
import java.util.Map;

public class ReportSellAdapter extends RecyclerView.Adapter<ReportSellAdapter.ViewHolder> {

    private Context context;
    private List<Map<String, Object>> storyList;

    public ReportSellAdapter(Context context, List<Map<String, Object>> storyList) {
        this.context = context;
        this.storyList = storyList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_report_sell_rank, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Map<String, Object> story = storyList.get(position);

        // Số thứ tự bắt đầu từ 4
        holder.tvRankNumber.setText(String.valueOf(position + 4));

        String name = (String) story.get("name");
        String author = (String) story.get("author");
        String imageUrl = (String) story.get("image_url");
        
        long viewCount = 0;
        if (story.containsKey("view_count")) {
            Object viewCountObj = story.get("view_count");
            if (viewCountObj instanceof Long) {
                viewCount = (Long) viewCountObj;
            }
        }

        holder.tvStoryName.setText(name != null ? name : "Chưa có tên");
        holder.tvStoryAuthor.setText(author != null ? author : "Chưa có tác giả");
        holder.tvSellCount.setText(String.format(Locale.getDefault(), "Lượt xem: %d", viewCount));

        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(context).load(imageUrl).placeholder(R.drawable.mangore).into(holder.ivStoryCover);
        } else {
            holder.ivStoryCover.setImageResource(R.drawable.mangore);
        }
    }

    @Override
    public int getItemCount() {
        return storyList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRankNumber;
        ImageView ivStoryCover;
        TextView tvStoryName, tvStoryAuthor, tvSellCount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRankNumber = itemView.findViewById(R.id.tv_rank_number);
            ivStoryCover = itemView.findViewById(R.id.iv_story_cover);
            tvStoryName = itemView.findViewById(R.id.tv_story_name);
            tvStoryAuthor = itemView.findViewById(R.id.tv_story_author);
            tvSellCount = itemView.findViewById(R.id.tv_sell_count);
        }
    }
}
