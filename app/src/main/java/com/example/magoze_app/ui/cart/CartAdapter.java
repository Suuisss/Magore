package com.example.magoze_app.ui.cart;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.magoze_app.R;
import com.example.magoze_app.model.CartItem;

import java.util.List;

public class CartAdapter extends ArrayAdapter<CartItem> {

    private final Context context;
    private final List<CartItem> cartItems;
    private final CartAdapterListener listener;

    public interface CartAdapterListener {
        void onQuantityChanged();
        void onSelectionChanged();
    }

    public CartAdapter(@NonNull Context context, @NonNull List<CartItem> cartItems, CartAdapterListener listener) {
        super(context, R.layout.item_cart, cartItems);
        this.context = context;
        this.cartItems = cartItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View listItem = convertView;
        if (listItem == null) {
            listItem = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        }

        CartItem currentItem = cartItems.get(position);

        ImageView imageView = listItem.findViewById(R.id.img_item_cart);
        TextView tvName = listItem.findViewById(R.id.tv_ten_item_cart);
        TextView tvPrice = listItem.findViewById(R.id.tv_gia_item_cart);
        TextView tvQuantity = listItem.findViewById(R.id.tv_so_luong_item_cart);
        ImageButton btnMinus = listItem.findViewById(R.id.btn_tru);
        ImageButton btnPlus = listItem.findViewById(R.id.btn_cong);
        CheckBox checkBox = listItem.findViewById(R.id.cb_item_cart);

        // Điền dữ liệu
        tvName.setText(currentItem.getName());
        tvPrice.setText(String.format("%,.0fđ", currentItem.getPrice()));
        tvQuantity.setText(String.valueOf(currentItem.getQuantity()));
        checkBox.setChecked(currentItem.isSelected());

        // TODO: Dùng thư viện Glide hoặc Picasso để tải ảnh từ URL
        // Glide.with(context).load(currentItem.getImageUrl()).into(imageView);

        // Bắt sự kiện
        btnPlus.setOnClickListener(v -> {
            int quantity = currentItem.getQuantity() + 1;
            currentItem.setQuantity(quantity);
            tvQuantity.setText(String.valueOf(quantity));
            if (listener != null) listener.onQuantityChanged();
            // TODO: Cập nhật lại số lượng trên Firestore
        });

        btnMinus.setOnClickListener(v -> {
            int quantity = currentItem.getQuantity();
            if (quantity > 1) {
                quantity--;
                currentItem.setQuantity(quantity);
                tvQuantity.setText(String.valueOf(quantity));
                if (listener != null) listener.onQuantityChanged();
                // TODO: Cập nhật lại số lượng trên Firestore
            }
        });

        checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            currentItem.setSelected(isChecked);
            if (listener != null) listener.onSelectionChanged();
        });

        return listItem;
    }
}
