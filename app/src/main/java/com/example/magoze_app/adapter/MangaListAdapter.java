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

/**
 * Adapter cho màn hình Tìm kiếm (HomeSearch)
 * CHỨC NĂNG: Hiển thị danh sách kết quả tìm kiếm dạng dọc (Vertical List).
 * CÁCH HOẠT ĐỘNG: Nhận danh sách đã lọc từ HomeSearch.java và hiển thị đầy đủ thông tin (Tên, Tác giả, Thể loại, Views).
 */
public class MangaListAdapter extends RecyclerView.Adapter<MangaListAdapter.MangaViewHolder> {

    // Biến lưu trữ
    private Context context;
    private List<Map<String, Object>> mangaList; // Danh sách kết quả tìm kiếm
    private OnMangaClickListener listener; // Sự kiện click

    // Interface callback
    public MangaListAdapter(Context context, List<Map<String, Object>> mangaList, OnMangaClickListener listener) {
        this.context = context;
        this.mangaList = mangaList;
        this.listener = listener;
    }

    // Tạo ViewHolder từ layout item_manga_list.xml
    @NonNull
    @Override
    public MangaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_manga_list, parent, false);
        return new MangaViewHolder(view);
    }

    // Gán dữ liệu vào View
    @Override
    public void onBindViewHolder(@NonNull MangaViewHolder holder, int position) {
        Map<String, Object> manga = mangaList.get(position);

        // 1. Lấy dữ liệu từ Map
        String title = (String) manga.get("name");
        String author = (String) manga.get("author");
        String coverUrl = (String) manga.get("coverUrl");
        
        // 2. Xử lý hiển thị "Thể loại" (Có thể là Mảng List<String> hoặc Chuỗi String)
        String genresText = "Đang cập nhật";
        Object genresObj = manga.get("genres");
        if (genresObj instanceof List) {
            List<String> genresList = (List<String>) genresObj;
            if (!genresList.isEmpty()) {
                // Hàm String.join() nối các phần tử bằng dấu phẩy (chỉ chạy trên Android 8.0+)
                // Nếu chạy máy cũ hơn cần dùng StringBuilder, nhưng ở đây ta giả định Android mới
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    genresText = String.join(", ", genresList);
                } else {
                    genresText = genresList.toString().replace("[", "").replace("]", "");
                }
            }
        }

        // 3. Xử lý hiển thị "Lượt xem" (views)
        long views = 0;
        if (manga.get("views") instanceof Number) {
            views = ((Number) manga.get("views")).longValue();
        }

        // 4. Gán text lên màn hình
        holder.tvTitle.setText(title != null ? title : "Chưa có tên");
        holder.tvAuthor.setText(author != null ? "Tác giả: " + author : "Tác giả: Đang cập nhật");
        holder.tvGenre.setText("Thể loại: " + genresText);
        holder.tvViews.setText("Lượt xem: " + views);

        // 5. Load ảnh bìa
        if (coverUrl != null && !coverUrl.isEmpty()) {
            Glide.with(context)
                    .load(coverUrl)
                    .placeholder(R.drawable.mangore)
                    .error(R.drawable.ic_profile) 
                    .into(holder.ivCover);
        } else {
            holder.ivCover.setImageResource(R.drawable.mangore);
        }

        // 6. Sự kiện click vào item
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

    // ViewHolder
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
