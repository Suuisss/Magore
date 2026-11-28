package com.example.magoze_app.adapter;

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

/**
 * Adapter cho Báo cáo Tăng trưởng (Growth Report)
 * CHỨC NĂNG: Hiển thị danh sách các truyện bán chạy nhất (Top Growth) trong ListView.
 * CÁCH HOẠT ĐỘNG: Sử dụng BaseAdapter (do hiển thị trên ListView truyền thống) thay vì RecyclerView.
 */
public class ReportGrowthAdapter extends BaseAdapter {

    private Context context;
    private List<Map<String, Object>> growthList; // Danh sách dữ liệu tăng trưởng
    private LayoutInflater layoutInflater;

    public ReportGrowthAdapter(Context context, List<Map<String, Object>> growthList) {
        this.context = context;
        this.growthList = growthList;
        this.layoutInflater = LayoutInflater.from(context);
    }

    // Trả về số lượng phần tử
    @Override
    public int getCount() {
        return growthList.size();
    }

    // Lấy phần tử tại vị trí position
    @Override
    public Object getItem(int position) {
        return growthList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    // Tạo View cho từng dòng trong ListView
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        // Kỹ thuật tái sử dụng View (ConvertView) để tối ưu hiệu năng
        if (convertView == null) {
            convertView = layoutInflater.inflate(R.layout.item_report_growth, parent, false);
            holder = new ViewHolder();
            // Ánh xạ View
            holder.ivCover = convertView.findViewById(R.id.iv_report_cover);
            holder.tvName = convertView.findViewById(R.id.tv_report_name);
            holder.tvGrowth = convertView.findViewById(R.id.tv_report_growth);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        // Lấy dữ liệu tại vị trí hiện tại
        Map<String, Object> item = growthList.get(position);

        String name = (String) item.get("name");
        String imageUrl = (String) item.get("image_url");
        Object growthObj = item.get("growth"); // Số lượng bán/tăng trưởng
        String growth = growthObj != null ? String.valueOf(growthObj) : "0";

        // Gán dữ liệu lên View
        holder.tvName.setText(name != null ? name : "Không tên");
        holder.tvGrowth.setText("+" + growth); // Ví dụ: +50

        // Load ảnh bìa
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(context).load(imageUrl).placeholder(R.drawable.mangore).into(holder.ivCover);
        } else {
            holder.ivCover.setImageResource(R.drawable.mangore);
        }

        return convertView;
    }

    // ViewHolder pattern cho ListView
    static class ViewHolder {
        ImageView ivCover;
        TextView tvName, tvGrowth;
    }
}
