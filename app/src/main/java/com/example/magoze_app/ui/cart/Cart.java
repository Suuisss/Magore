package com.example.magoze_app.ui.cart;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.magoze_app.MainActivity;
import com.example.magoze_app.ui.home.Home;
import com.example.magoze_app.ui.home.HomeSearch;
import com.example.magoze_app.R;
import com.example.magoze_app.ui.account.AccountUser;
import com.example.magoze_app.model.CartItem;
import com.example.magoze_app.ui.library.PersonalLibraryHistory;
import com.example.magoze_app.ui.order.Order;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Cart extends Fragment implements CartAdapter.CartAdapterListener {

    private ListView listViewCart;
    private TextView tvTotalAmount;
    private CartAdapter adapter;
    private List<CartItem> cartItems;
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.cart, container, false);

        db = FirebaseFirestore.getInstance();

        initViews(view);
        setupNavigation(view);
        loadCartItems();

        return view;
    }

    private void initViews(View view) {
        listViewCart = view.findViewById(R.id.list_view_cart);
        tvTotalAmount = view.findViewById(R.id.tv_tong_tien_cart);
        cartItems = new ArrayList<>();
        adapter = new CartAdapter(requireContext(), cartItems, this);
        listViewCart.setAdapter(adapter);
    }

    private void setupNavigation(View view) {
        ImageView btnBack = view.findViewById(R.id.btn_back_cart);
        Button btnCheckout = view.findViewById(R.id.btn_thanh_toan_cart);
        BottomNavigationView bottomNavigationView = view.findViewById(R.id.bottom_navigation_cart);

        // Nút quay lại
        btnBack.setOnClickListener(v -> navigateTo(Home.class));

        // Nút thanh toán
        btnCheckout.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Chức năng thanh toán đang được phát triển", Toast.LENGTH_SHORT).show();
        });

        // Thanh điều hướng dưới
        bottomNavigationView.setSelectedItemId(R.id.nav_profile); // Đánh dấu chọn mục Tài khoản
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> { // Sử dụng phương thức mới
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                navigateTo(MainActivity.class);
                return true;
            } else if (itemId == R.id.nav_search) {
                navigateTo(HomeSearch.class);
                return true;
            } else if (itemId == R.id.nav_store) {
                return true;
            } else if (itemId == R.id.nav_favorite) {
                navigateTo(PersonalLibraryHistory.class);
                return true;
            } else if (itemId == R.id.nav_profile) {
                navigateTo(AccountUser.class);
                return true;
            }
            return false;
        });
    }

    private void loadCartItems() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(requireContext(), "Vui lòng đăng nhập để xem giỏ hàng", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("carts").document(currentUser.getUid()).collection("items")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        cartItems.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            CartItem item = document.toObject(CartItem.class);
                            cartItems.add(item);
                        }
                        adapter.notifyDataSetChanged();
                        calculateTotalPrice();
                    } else {
                        Toast.makeText(requireContext(), "Lỗi khi tải giỏ hàng.", Toast.LENGTH_SHORT).show();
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
        tvTotalAmount.setText(String.format(Locale.GERMANY, "%,.0fđ", totalAmount));
    }

    private void navigateTo(Class<?> activityClass) {
        if (isAdded()) {
            startActivity(new Intent(requireActivity(), activityClass));
        }
    }
    @Override
    public void onQuantityChanged() {
        calculateTotalPrice();
    }

    @Override
    public void onSelectionChanged() {
        calculateTotalPrice();
    }
}
