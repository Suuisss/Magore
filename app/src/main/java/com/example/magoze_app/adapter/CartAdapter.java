package com.example.magoze_app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;
import com.example.magoze_app.model.CartItem;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    public interface OnCartItemChangeListener {
        void onQuantityChange();
        void onItemSelectionChange();
    }

    private Context context;
    private List<CartItem> cartItems;
    private OnCartItemChangeListener listener;

    public CartAdapter(Context context, List<CartItem> cartItems) {
        this.context = context;
        this.cartItems = cartItems;
    }

    public void setListener(OnCartItemChangeListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = cartItems.get(position);

        holder.tvName.setText(item.getName() != null ? item.getName() : "N/A");
        holder.tvPrice.setText(String.format("%,.0fđ", item.getPrice()));
        holder.tvQuantity.setText(String.valueOf(item.getQuantity()));
        holder.checkBox.setChecked(item.isSelected());

        if (item.getCoverUrl() != null && !item.getCoverUrl().isEmpty()) {
            Glide.with(context).load(item.getCoverUrl()).placeholder(R.drawable.story).into(holder.imageView);
        } else {
            holder.imageView.setImageResource(R.drawable.story);
        }

        holder.btnMinus.setOnClickListener(v -> {
            if (item.getQuantity() > 1) {
                item.setQuantity(item.getQuantity() - 1);
                holder.tvQuantity.setText(String.valueOf(item.getQuantity()));
                if (listener != null) listener.onQuantityChange();
            }
        });

        holder.btnPlus.setOnClickListener(v -> {
            item.setQuantity(item.getQuantity() + 1);
            holder.tvQuantity.setText(String.valueOf(item.getQuantity()));
            if (listener != null) listener.onQuantityChange();
        });

        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (item.isSelected() != isChecked) {
                item.setSelected(isChecked);
                if (listener != null) listener.onItemSelectionChange();
            }
        });
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView tvName, tvPrice, tvQuantity;
        ImageButton btnMinus, btnPlus;
        CheckBox checkBox;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.img_item_cart);
            tvName = itemView.findViewById(R.id.tv_ten_item_cart);
            tvPrice = itemView.findViewById(R.id.tv_gia_item_cart);
            tvQuantity = itemView.findViewById(R.id.tv_so_luong_item_cart);
            btnMinus = itemView.findViewById(R.id.btn_tru);
            btnPlus = itemView.findViewById(R.id.btn_cong);
            checkBox = itemView.findViewById(R.id.cb_item_cart);
        }
    }
}
