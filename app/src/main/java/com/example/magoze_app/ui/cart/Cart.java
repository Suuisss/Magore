package com.example.magoze_app.ui.cart;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.adapter.CartAdapter;
import com.example.magoze_app.databinding.CartBinding;
import com.example.magoze_app.model.CartItem;
import com.example.magoze_app.ui.account.AccountUser;
import com.example.magoze_app.ui.home.Home;
import com.example.magoze_app.ui.home.HomeSearch;
import com.example.magoze_app.ui.library.PersonalLibraryHistory;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Cart extends AppCompatActivity implements CartAdapter.CartAdapterListener {

    private CartBinding binding;
    private CartAdapter adapter;
    private List<CartItem> cartItems;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = CartBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();
        cartItems = new ArrayList<>();
        adapter = new CartAdapter(this, cartItems, this);
        binding.listViewCart.setAdapter(adapter);

        setupNavigation();
        loadCartItems();
    }

    private void setupNavigation() {
        // Nút quay lại
        binding.btnBackCart.setOnClickListener(v -> finish());

        // Nút thanh toán
        binding.btnThanhToanCart.setOnClickListener(v ->
                Toast.makeText(this, "Chức năng thanh toán đang được phát triển", Toast.LENGTH_SHORT).show()
        );

        // BottomNavigation
        binding.bottomNavigationCart.setSelectedItemId(R.id.nav_profile);
        binding.bottomNavigationCart.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                navigateTo(Home.class);
            } else if (itemId == R.id.nav_search) {
                navigateTo(HomeSearch.class);
            } else if (itemId == R.id.nav_store) {
                // Store tab hiện tại
            } else if (itemId == R.id.nav_favorite) {
                navigateTo(PersonalLibraryHistory.class);
            } else if (itemId == R.id.nav_profile) {
                navigateTo(AccountUser.class);
            }
            return true;
        });
    }

    private void loadCartItems() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để xem giỏ hàng", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("carts")
                .document(currentUser.getUid())
                .collection("items")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        cartItems.clear();
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            CartItem item = doc.toObject(CartItem.class);
                            cartItems.add(item);
                        }
                        adapter.notifyDataSetChanged();
                        calculateTotalPrice();
                    } else {
                        Toast.makeText(this, "Lỗi khi tải giỏ hàng.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void calculateTotalPrice() {
        double totalAmount = 0;
        for (CartItem item : cartItems) {
            if (item.isSelected()) {
                totalAmount += item.getPrice() * item.getQuantity();
            }
        }
        binding.tvTongTienCart.setText(String.format(Locale.GERMANY, "%,.0fđ", totalAmount));
    }

    private void navigateTo(Class<?> activityClass) {
        startActivity(new Intent(this, activityClass));
    }

    @Override
    public void onQuantityChanged() {
        calculateTotalPrice();
    }

    @Override
    public void onSelectionChanged() {
        calculateTotalPrice();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null; // tránh memory leak
    }
}
