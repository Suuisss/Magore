package com.example.magoze_app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;
import com.example.magoze_app.model.CartItem;

import java.util.List;

public class OrderItemAdapter extends ArrayAdapter<CartItem> {

    public OrderItemAdapter(@NonNull Context context, @NonNull List<CartItem> objects) {
        super(context, 0, objects);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_cart, parent, false);
        }

        // Hide unnecessary views
        convertView.findViewById(R.id.cb_item_cart).setVisibility(View.GONE);
        convertView.findViewById(R.id.btn_tru).setVisibility(View.GONE);
        convertView.findViewById(R.id.btn_cong).setVisibility(View.GONE);

        CartItem item = getItem(position);

        ImageView imageView = convertView.findViewById(R.id.img_item_cart);
        TextView tvName = convertView.findViewById(R.id.tv_ten_item_cart);
        TextView tvPrice = convertView.findViewById(R.id.tv_gia_item_cart);
        TextView tvQuantity = convertView.findViewById(R.id.tv_so_luong_item_cart);

        if (item != null) {
            tvName.setText(item.getName());
            tvPrice.setText(String.format("%,.0fđ", item.getPrice()));
            tvQuantity.setText("x" + item.getQuantity());

            if (item.getCoverUrl() != null && !item.getCoverUrl().isEmpty()) {
                Glide.with(getContext()).load(item.getCoverUrl()).into(imageView);
            }
        }

        return convertView;
    }
}
