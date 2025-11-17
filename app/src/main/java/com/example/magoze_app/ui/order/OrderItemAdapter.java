package com.example.magoze_app.ui.order;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.magoze_app.R;
import com.example.magoze_app.model.CartItem;

import java.util.ArrayList;
import java.util.Locale;

public class OrderItemAdapter extends ArrayAdapter<CartItem> {

    public OrderItemAdapter(@NonNull Context context, ArrayList<CartItem> items) {
        super(context, 0, items);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_order_product, parent, false);
        }

        CartItem item = getItem(position);

        TextView tvItemName = convertView.findViewById(R.id.tv_item_name);
        TextView tvItemPrice = convertView.findViewById(R.id.tv_item_price);

        if (item != null) {
            String nameAndQuantity = String.format(Locale.getDefault(), "%s (x%d)", item.getName(), item.getQuantity());
            tvItemName.setText(nameAndQuantity);

            double totalPrice = item.getPrice() * item.getQuantity();
            tvItemPrice.setText(String.format(Locale.GERMANY, "%,.0fđ", totalPrice));
        }

        return convertView;
    }
}
