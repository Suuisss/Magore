package com.example.magoze_app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;

import java.util.List;
import java.util.Map;

/**
 * Adapter cho Banner quảng cáo (Carousel) trên trang chủ
 * CHỨC NĂNG: Hiển thị danh sách banner ảnh chạy ngang ở đầu màn hình Home.
 * CÁCH HOẠT ĐỘNG: 
 * - Trả về số lượng item là Integer.MAX_VALUE để tạo hiệu ứng cuộn vô tận (Infinite Scroll).
 * - Sử dụng phép toán chia lấy dư (%) để map vị trí ảo về vị trí thực trong list.
 */
public class CarouselAdapter extends RecyclerView.Adapter<CarouselAdapter.CarouselViewHolder> {

    private Context context;
    private List<Map<String, Object>> storyList; // Danh sách chứa đường dẫn ảnh banner

    public CarouselAdapter(Context context, List<Map<String, Object>> storyList) {
        this.context = context;
        this.storyList = storyList;
    }

    // Tạo ViewHolder từ layout carousel_item.xml
    @NonNull
    @Override
    public CarouselViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.carousel_item, parent, false);
        return new CarouselViewHolder(view);
    }

    // Gán dữ liệu ảnh vào View
    @Override
    public void onBindViewHolder(@NonNull CarouselViewHolder holder, int position) {
        // Kỹ thuật Infinite Scroll: Lấy phần dư khi chia cho kích thước thật
        // Ví dụ: List có 5 ảnh. Vị trí 6 sẽ lấy ảnh số 1 (6 % 5 = 1)
        int realPosition = position % storyList.size();
        Map<String, Object> story = storyList.get(realPosition);
        
        String imageUrl = null;
        // Kiểm tra tên trường chứa link ảnh (imageUrl hoặc image_url)
        if (story.containsKey("imageUrl")) {
            imageUrl = (String) story.get("imageUrl");
        } else if (story.containsKey("image_url")) {
            imageUrl = (String) story.get("image_url");
        }

        // Load ảnh bằng Glide
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(context).load(imageUrl).into(holder.ivCover);
        }
    }

    // Trả về số lượng phần tử
    @Override
    public int getItemCount() {
        // Trả về số cực lớn để người dùng vuốt mãi không hết
        // (Miễn là danh sách thực có ít nhất 1 phần tử)
        return storyList != null && storyList.size() > 0 ? Integer.MAX_VALUE : 0;
    }

    // ViewHolder: Giữ thành phần giao diện
    public static class CarouselViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCover;

        public CarouselViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCover = itemView.findViewById(R.id.iv_cover_carousel);
        }
    }
}
