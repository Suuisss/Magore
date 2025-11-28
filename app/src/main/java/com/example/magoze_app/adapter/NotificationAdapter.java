package com.example.magoze_app.adapter;

import android.content.Context;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;
import com.google.firebase.Timestamp;

import java.util.List;
import java.util.Map;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    private final Context context;
    private final List<Map<String, Object>> notificationList;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Map<String, Object> notification);
    }

    public NotificationAdapter(Context context, List<Map<String, Object>> notificationList, OnItemClickListener listener) {
        this.context = context;
        this.notificationList = notificationList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_notification, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Map<String, Object> notification = notificationList.get(position);
        holder.bind(notification, listener);
    }

    @Override
    public int getItemCount() {
        return notificationList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCover;
        TextView tvTitle, tvMessage, tvTimestamp;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCover = itemView.findViewById(R.id.iv_notification_cover);
            tvTitle = itemView.findViewById(R.id.tv_notification_title);
            tvMessage = itemView.findViewById(R.id.tv_notification_message);
            tvTimestamp = itemView.findViewById(R.id.tv_notification_timestamp);
        }

        public void bind(final Map<String, Object> notification, final OnItemClickListener listener) {
            tvTitle.setText((String) notification.get("title"));
            tvMessage.setText((String) notification.get("message"));

            if (notification.get("coverUrl") != null) {
                Glide.with(itemView.getContext()).load(notification.get("coverUrl")).into(ivCover);
            }

            Timestamp timestamp = (Timestamp) notification.get("timestamp");
            if (timestamp != null) {
                long timeInMillis = timestamp.toDate().getTime();
                CharSequence timeAgo = DateUtils.getRelativeTimeSpanString(timeInMillis, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS);
                tvTimestamp.setText(timeAgo);
            }

            itemView.setOnClickListener(v -> listener.onItemClick(notification));
        }
    }
}
