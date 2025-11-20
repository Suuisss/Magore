package com.example.magoze_app.ui.admin.manage;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;

import java.util.List;
import java.util.Map;

public class AdminStoryAdapter extends BaseAdapter {

    private Context context;
    private List<Map<String, Object>> storyList;
    private LayoutInflater layoutInflater;

    public AdminStoryAdapter(Context context, List<Map<String, Object>> storyList) {
        this.context = context;
        this.storyList = storyList;
        this.layoutInflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return storyList.size();
    }

    @Override
    public Object getItem(int position) {
        return storyList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = layoutInflater.inflate(R.layout.item_admin_story, parent, false);
            holder = new ViewHolder();
            holder.ivCover = convertView.findViewById(R.id.iv_story_cover);
            holder.tvIndex = convertView.findViewById(R.id.tv_story_index);
            holder.tvName = convertView.findViewById(R.id.tv_story_name);
            holder.tvAuthor = convertView.findViewById(R.id.tv_story_author);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Map<String, Object> story = storyList.get(position);

        // Hiển thị số thứ tự (bắt đầu từ 1)
        holder.tvIndex.setText(String.valueOf(position + 1));

        String name = (String) story.get("name");
        String author = (String) story.get("author");
        String imageUrl = (String) story.get("image_url");

        holder.tvName.setText(name != null ? name : "Chưa có tên");
        holder.tvAuthor.setText(author != null ? author : "Chưa có tác giả");

        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(context).load(imageUrl).placeholder(R.drawable.mangore).into(holder.ivCover);
        } else {
            holder.ivCover.setImageResource(R.drawable.mangore);
        }

        return convertView;
    }

    static class ViewHolder {
        ImageView ivCover;
        TextView tvIndex, tvName, tvAuthor;
    }
}
