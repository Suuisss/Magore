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

/**
 * Adapter cho danh sách Thông báo (Notification) trên Trang Chủ
 * CHỨC NĂNG: Hiển thị danh sách thông báo ngắn gọn (Tiêu đề, Nội dung, Thời gian) tại màn hình Home.
 * CÁCH HOẠT ĐỘNG:
 * - Nhận dữ liệu từ Home.java.
 * - Sử dụng DateUtils để hiển thị thời gian dạng tương đối (Ví dụ: "vừa xong", "5 phút trước").
 */
public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    // Biến lưu trữ
    private final Context context;
    private final List<Map<String, Object>> notificationList; // Danh sách chứa dữ liệu thông báo
    private final OnItemClickListener listener; // Interface xử lý sự kiện click

    // Interface để truyền sự kiện click ra ngoài Activity
    public interface OnItemClickListener {
        void onItemClick(Map<String, Object> notification);
    }

    // Constructor
    public NotificationAdapter(Context context, List<Map<String, Object>> notificationList, OnItemClickListener listener) {
        this.context = context;
        this.notificationList = notificationList;
        this.listener = listener;
    }

    // Tạo ViewHolder từ layout item_notification.xml
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_notification, parent, false);
        return new ViewHolder(view);
    }

    // Gán dữ liệu vào View
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Map<String, Object> notification = notificationList.get(position);
        holder.bind(notification, listener);
    }

    @Override
    public int getItemCount() {
        return notificationList.size();
    }

    // ViewHolder: Nắm giữ các thành phần giao diện
    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCover;
        TextView tvTitle, tvMessage, tvTimestamp;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // Ánh xạ view
            ivCover = itemView.findViewById(R.id.iv_notification_cover);
            tvTitle = itemView.findViewById(R.id.tv_notification_title);
            tvMessage = itemView.findViewById(R.id.tv_notification_message);
            tvTimestamp = itemView.findViewById(R.id.tv_notification_timestamp);
        }

        // Hàm bind xử lý logic hiển thị
        public void bind(final Map<String, Object> notification, final OnItemClickListener listener) {
            // 1. Gán tiêu đề và nội dung
            tvTitle.setText((String) notification.get("title"));
            tvMessage.setText((String) notification.get("message"));

            // 2. Load ảnh minh họa (nếu có)
            if (notification.get("coverUrl") != null) {
                Glide.with(itemView.getContext()).load(notification.get("coverUrl")).into(ivCover);
            }

            // 3. Xử lý thời gian (Timestamp -> "x phút trước")
            Timestamp timestamp = (Timestamp) notification.get("timestamp");
            if (timestamp != null) {
                long timeInMillis = timestamp.toDate().getTime();
                // Dùng DateUtils tính khoảng thời gian tự động
                CharSequence timeAgo = DateUtils.getRelativeTimeSpanString(timeInMillis, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS);
                tvTimestamp.setText(timeAgo);
            }

            // 4. Bắt sự kiện click
            itemView.setOnClickListener(v -> listener.onItemClick(notification));
        }
    }
}
