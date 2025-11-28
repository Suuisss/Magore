package com.example.magoze_app.adapter;

import android.content.Context;
import android.os.Build;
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

public class MangaListAdapter extends RecyclerView.Adapter<MangaListAdapter.MangaViewHolder> {

    private Context context;
    private List<Map<String, Object>> mangaList;
    private OnMangaClickListener listener;

    public MangaListAdapter(Context context, List<Map<String, Object>> mangaList, OnMangaClickListener listener) {
        this.context = context;
        this.mangaList = mangaList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MangaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_manga_list, parent, false);
        return new MangaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MangaViewHolder holder, int position) {
        Map<String, Object> manga = mangaList.get(position);

        String title = (String) manga.get("name");
        String author = (String) manga.get("author");
        String coverUrl = (String) manga.get("coverUrl");
        
        //Hiển thị cho trường "genres" là mảng
        String genresText = "Đang cập nhật";
        Object genresObj = manga.get("genres");
        if (genresObj instanceof List) {
            List<String> genresList = (List<String>) genresObj;
            if (!genresList.isEmpty()) {
                // Nối các phần tử trong list thành một chuỗi, ngăn cách bởi ", "
                genresText = String.join(", ", genresList);
            }
        }

        long views = 0;
        if (manga.get("views") instanceof Number) {
            views = ((Number) manga.get("views")).longValue();
        }

        // Binding dữ liệu lên View
        holder.tvTitle.setText(title != null ? title : "Chưa có tên");
        holder.tvAuthor.setText(author != null ? "Tác giả: " + author : "Tác giả: Đang cập nhật");
        holder.tvGenre.setText("Thể loại: " + genresText);
        holder.tvViews.setText("Lượt xem: " + views);

        // Load ảnh bìa
        if (coverUrl != null && !coverUrl.isEmpty()) {
            Glide.with(context)
                    .load(coverUrl)
                    .placeholder(R.drawable.mangore)
                    .error(R.drawable.ic_profile) // Ảnh lỗi nếu load hỏng
                    .into(holder.ivCover);
        } else {
            holder.ivCover.setImageResource(R.drawable.mangore);
        }

        // Sự kiện click
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMangaClick(manga);
            }
        });
    }

    @Override
    public int getItemCount() {
        return mangaList != null ? mangaList.size() : 0;
    }

    public static class MangaViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCover;
        TextView tvTitle, tvAuthor, tvGenre, tvViews;

        public MangaViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCover = itemView.findViewById(R.id.iv_manga_cover);
            tvTitle = itemView.findViewById(R.id.tv_manga_title);
            tvAuthor = itemView.findViewById(R.id.tv_manga_author);
            tvGenre = itemView.findViewById(R.id.tv_manga_genre);
            tvViews = itemView.findViewById(R.id.tv_manga_views);
        }
    }
}
