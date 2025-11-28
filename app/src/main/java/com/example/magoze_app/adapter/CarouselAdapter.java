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

public class CarouselAdapter extends RecyclerView.Adapter<CarouselAdapter.CarouselViewHolder> {

    private Context context;
    private List<Map<String, Object>> storyList;

    public CarouselAdapter(Context context, List<Map<String, Object>> storyList) {
        this.context = context;
        this.storyList = storyList;
    }

    @NonNull
    @Override
    public CarouselViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.carousel_item, parent, false);
        return new CarouselViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CarouselViewHolder holder, int position) {
        // Lấy vị trí thực trong list (vì itemCount là vô hạn)
        int realPosition = position % storyList.size();
        Map<String, Object> story = storyList.get(realPosition);
        String imageUrl = null;
        
        // Check for imageUrl (Banner) first, then image_url (legacy Story)
        if (story.containsKey("imageUrl")) {
            imageUrl = (String) story.get("imageUrl");
        } else if (story.containsKey("image_url")) {
            imageUrl = (String) story.get("image_url");
        }

        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(context).load(imageUrl).into(holder.ivCover);
        }
    }

    @Override
    public int getItemCount() {
        // Trả về một số rất lớn để tạo cảm giác vô tận
        return storyList != null && storyList.size() > 0 ? Integer.MAX_VALUE : 0;
    }

    public static class CarouselViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCover;

        public CarouselViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCover = itemView.findViewById(R.id.iv_cover_carousel);
        }
    }
}
