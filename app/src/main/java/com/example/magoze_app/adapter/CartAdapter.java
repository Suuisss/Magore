package com.example.magoze_app.adapter;

import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.example.magoze_app.databinding.ItemCartBinding;
import com.example.magoze_app.model.CartItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.List;

public class CartAdapter extends ArrayAdapter<CartItem> {

    private final Context context;
    private final List<CartItem> cartItems;
    private final CartAdapterListener listener;
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public interface CartAdapterListener {
        void onQuantityChanged();
        void onSelectionChanged();
    }

    public CartAdapter(@NonNull Context context, @NonNull List<CartItem> cartItems, CartAdapterListener listener) {
        super(context, 0, cartItems);
        this.context = context;
        this.cartItems = cartItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public android.view.View getView(int position, @Nullable android.view.View convertView, @NonNull android.view.ViewGroup parent) {
        ItemCartBinding binding;
        if (convertView == null) {
            binding = ItemCartBinding.inflate(android.view.LayoutInflater.from(context), parent, false);
            convertView = binding.getRoot();
            convertView.setTag(binding);
        } else {
            binding = (ItemCartBinding) convertView.getTag();
        }

        CartItem currentItem = cartItems.get(position);

        // Hiển thị dữ liệu
        binding.tvTenItemCart.setText(currentItem.getName());
        binding.tvGiaItemCart.setText(String.format("%,.0fđ", currentItem.getPrice()));
        binding.tvSoLuongItemCart.setText(String.valueOf(currentItem.getQuantity()));

        // Tránh trigger listener khi setChecked
        binding.cbItemCart.setOnCheckedChangeListener(null);
        binding.cbItemCart.setChecked(currentItem.isSelected());

        // Load ảnh
        if (currentItem.getImageUrl() != null && !currentItem.getImageUrl().isEmpty()) {
            Glide.with(context)
                    .load(currentItem.getImageUrl())
                    .centerCrop()
                    .into(binding.imgItemCart);
        } else {
            binding.imgItemCart.setImageResource(android.R.color.darker_gray);
        }

        // Click tăng số lượng
        binding.btnCong.setOnClickListener(v -> {
            int quantity = currentItem.getQuantity() + 1;
            currentItem.setQuantity(quantity);
            binding.tvSoLuongItemCart.setText(String.valueOf(quantity));
            if (listener != null) listener.onQuantityChanged();
            updateFirestore(currentItem);
        });

        // Click giảm số lượng
        binding.btnTru.setOnClickListener(v -> {
            int quantity = currentItem.getQuantity();
            if (quantity > 1) {
                quantity--;
                currentItem.setQuantity(quantity);
                binding.tvSoLuongItemCart.setText(String.valueOf(quantity));
                if (listener != null) listener.onQuantityChanged();
                updateFirestore(currentItem);
            }
        });

        // Checkbox chọn/bỏ chọn
        binding.cbItemCart.setOnCheckedChangeListener((buttonView, isChecked) -> {
            currentItem.setSelected(isChecked);
            if (listener != null) listener.onSelectionChanged();
            updateFirestore(currentItem);
        });

        return convertView;
    }

    /**
     * Cập nhật thông tin cartItem lên Firestore
     */
    private void updateFirestore(CartItem item) {
        String userId = FirebaseAuth.getInstance().getCurrentUser() != null ?
                FirebaseAuth.getInstance().getCurrentUser().getUid() : null;

        if (userId == null || item.getId() == null) return;

        db.collection("carts")
                .document(userId)
                .collection("items")
                .document(item.getId())
                .set(new CartItem(item.getId(), item.getName(), item.getPrice(),
                        item.getImageUrl(), item.getQuantity(), item.isSelected()), SetOptions.merge())
                .addOnFailureListener(e ->
                        Toast.makeText(context, "Cập nhật thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}
