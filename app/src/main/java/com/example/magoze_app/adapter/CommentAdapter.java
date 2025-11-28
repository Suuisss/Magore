package com.example.magoze_app.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.magoze_app.R;
import com.example.magoze_app.model.Comment;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.CommentViewHolder> {

    private Context context;
    private List<Comment> commentList;

    public CommentAdapter(Context context, List<Comment> commentList) {
        this.context = context;
        this.commentList = commentList;
    }

    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_review, parent, false);
        return new CommentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, int position) {
        Comment comment = commentList.get(position);
        holder.tvUsername.setText(comment.getUsername());
        holder.tvReviewComment.setText(comment.getComment());

        if (comment.getTimestamp() != null) {
            holder.tvReviewTime.setText(getRelativeTime(comment.getTimestamp()));
        }

        // Hiển thị số sao đánh giá
        float rating = comment.getRating();
        for (int i = 0; i < holder.llUserRating.getChildCount(); i++) {
            ImageView star = (ImageView) holder.llUserRating.getChildAt(i);
            if (i < rating) {
                star.setColorFilter(ContextCompat.getColor(context, R.color.yellow));
            } else {
                star.setColorFilter(Color.LTGRAY);
            }
        }
    }

    @Override
    public int getItemCount() {
        return commentList.size();
    }

    private String getRelativeTime(Date past) {
        long now = System.currentTimeMillis();
        long seconds = TimeUnit.MILLISECONDS.toSeconds(now - past.getTime());
        long minutes = TimeUnit.MILLISECONDS.toMinutes(now - past.getTime());
        long hours = TimeUnit.MILLISECONDS.toHours(now - past.getTime());
        long days = TimeUnit.MILLISECONDS.toDays(now - past.getTime());

        if (seconds < 60) {
            return "vài giây trước";
        } else if (minutes < 60) {
            return minutes + " phút trước";
        } else if (hours < 24) {
            return hours + " giờ trước";
        } else if (days < 30) {
            return days + " ngày trước";
        } else if (days < 365) {
            long months = days / 30;
            return months + " tháng trước";
        } else {
            long years = days / 365;
            return years + " năm trước";
        }
    }

    public static class CommentViewHolder extends RecyclerView.ViewHolder {
        TextView tvUsername, tvReviewTime, tvReviewComment;
        LinearLayout llUserRating;

        public CommentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUsername = itemView.findViewById(R.id.tv_username);
            tvReviewTime = itemView.findViewById(R.id.tv_review_time);
            tvReviewComment = itemView.findViewById(R.id.tv_review_comment);
            llUserRating = itemView.findViewById(R.id.ll_user_rating);
        }
    }
}
