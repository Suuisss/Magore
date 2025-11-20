package com.example.magoze_app.ui.admin.report;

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

public class ReportGrowthAdapter extends BaseAdapter {

    private Context context;
    private List<Map<String, Object>> growthList;
    private LayoutInflater layoutInflater;

    public ReportGrowthAdapter(Context context, List<Map<String, Object>> growthList) {
        this.context = context;
        this.growthList = growthList;
        this.layoutInflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return growthList.size();
    }

    @Override
    public Object getItem(int position) {
        return growthList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = layoutInflater.inflate(R.layout.item_report_growth, parent, false);
            holder = new ViewHolder();
            holder.ivCover = convertView.findViewById(R.id.iv_report_cover);
            holder.tvName = convertView.findViewById(R.id.tv_report_name);
            holder.tvGrowth = convertView.findViewById(R.id.tv_report_growth);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Map<String, Object> item = growthList.get(position);

        String name = (String) item.get("name");
        String imageUrl = (String) item.get("image_url");
        Object growthObj = item.get("growth");
        String growth = growthObj != null ? String.valueOf(growthObj) : "0";

        holder.tvName.setText(name != null ? name : "Không tên");
        holder.tvGrowth.setText("+" + growth);

        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(context).load(imageUrl).placeholder(R.drawable.mangore).into(holder.ivCover);
        } else {
            holder.ivCover.setImageResource(R.drawable.mangore);
        }

        return convertView;
    }

    static class ViewHolder {
        ImageView ivCover;
        TextView tvName, tvGrowth;
    }
}
