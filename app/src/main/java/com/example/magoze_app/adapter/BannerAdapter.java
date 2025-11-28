package com.example.magoze_app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;
import com.example.magoze_app.model.Banner;

import java.util.List;

public class BannerAdapter extends RecyclerView.Adapter<BannerAdapter.ViewHolder> {

    private Context context;
    private List<Banner> bannerList;
    private OnBannerListener listener;

    public interface OnBannerListener {
        void onDeleteBanner(Banner banner);
    }

    public BannerAdapter(Context context, List<Banner> bannerList, OnBannerListener listener) {
        this.context = context;
        this.bannerList = bannerList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_banner, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Banner banner = bannerList.get(position);
        if (banner == null || banner.getImageUrl() == null) return;

        Glide.with(context)
                .load(banner.getImageUrl())
                .placeholder(R.drawable.story)
                .into(holder.ivBanner);

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteBanner(banner);
            }
        });
    }

    @Override
    public int getItemCount() {
        return bannerList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivBanner;
        ImageButton btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivBanner = itemView.findViewById(R.id.iv_banner);
            btnDelete = itemView.findViewById(R.id.btn_delete_banner);
        }
    }
}
