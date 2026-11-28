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

/**
 * Adapter cho danh sách truyện (Story) trên Trang Chủ
 * CHỨC NĂNG: Hiển thị các item truyện dạng ngang (Horizontal) trong các mục "Truyện Mới", "Đề Cử".
 * CÁCH HOẠT ĐỘNG: Nhận List dữ liệu, tạo ViewHolder từ layout item_story_home, và gán dữ liệu (Tên, Ảnh) vào View.
 */
public class StoryAdapter extends RecyclerView.Adapter<StoryAdapter.StoryViewHolder> {

    // Biến lưu trữ
    private Context context; // Ngữ cảnh (dùng để load ảnh, inflate layout)
    private List<Map<String, Object>> storyList; // Danh sách dữ liệu truyện
    private OnStoryClickListener listener; // Interface để xử lý sự kiện click

    // Interface callback: Truyền dữ liệu ra ngoài khi người dùng bấm vào truyện
    public interface OnStoryClickListener {
        void onStoryClick(Map<String, Object> storyData);
    }

    // Constructor: Nhận dữ liệu đầu vào
    public StoryAdapter(Context context, List<Map<String, Object>> storyList, OnStoryClickListener listener) {
        this.context = context;
        this.storyList = storyList;
        this.listener = listener;
    }

    // Bước 1: Tạo ViewHolder (Khung chứa cho 1 item)
    @NonNull
    @Override
    public StoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Load layout item_story_home.xml
        View view = LayoutInflater.from(context).inflate(R.layout.item_story_home, parent, false);
        return new StoryViewHolder(view);
    }

    // Bước 2: Gán dữ liệu vào ViewHolder tại vị trí cụ thể
    @Override
    public void onBindViewHolder(@NonNull StoryViewHolder holder, int position) {
        Map<String, Object> story = storyList.get(position);
        
        // 1. Lấy Tên truyện: Kiểm tra nhiều trường hợp tên (name/title)
        String title = null;
        if (story.containsKey("name")) {
            title = (String) story.get("name");
        } else if (story.containsKey("title")) {
            title = (String) story.get("title");
        }
        
        // 2. Lấy Ảnh bìa: Kiểm tra nhiều trường hợp key (coverUrl/cover_image...)
        String coverUrl = null;
        if (story.containsKey("coverUrl")) {
            coverUrl = (String) story.get("coverUrl");
        } else if (story.containsKey("cover_image")) {
            coverUrl = (String) story.get("cover_image");
        } else if (story.containsKey("image_url")) {
            coverUrl = (String) story.get("image_url");
        }

        // 3. Hiển thị lên View
        holder.tvTitle.setText(title != null ? title : "Chưa có tên");

        if (coverUrl != null && !coverUrl.isEmpty()) {
            Glide.with(context)
                    .load(coverUrl)
                    .placeholder(R.drawable.mangore) // Ảnh hiển thị trong lúc chờ tải
                    .error(R.drawable.mangore) // Ảnh hiển thị nếu link lỗi
                    .into(holder.ivCover);
        } else {
            holder.ivCover.setImageResource(R.drawable.mangore);
        }

        // 4. Bắt sự kiện Click vào item
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onStoryClick(story); // Gửi dữ liệu truyện ra ngoài Activity
            }
        });
    }

    // Trả về tổng số lượng item
    @Override
    public int getItemCount() {
        return storyList.size();
    }

    // ViewHolder: Class nắm giữ các thành phần giao diện của 1 item
    public static class StoryViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCover;
        TextView tvTitle;

        public StoryViewHolder(@NonNull View itemView) {
            super(itemView);
            // Ánh xạ View từ layout item_story_home
            ivCover = itemView.findViewById(R.id.iv_story_cover);
            tvTitle = itemView.findViewById(R.id.tv_story_title);
        }
    }
}
