package com.example.magoze_app.ui.cart;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.magoze_app.R;
import com.example.magoze_app.adapter.CartAdapter;
import com.example.magoze_app.model.CartItem;
import com.example.magoze_app.ui.account.AccountUser;
import com.example.magoze_app.ui.home.Home;
import com.example.magoze_app.ui.home.HomeSearch;
import com.example.magoze_app.ui.library.PersonalLibrary;
import com.example.magoze_app.ui.order.Order;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.ismaeldivita.chipnavigation.ChipNavigationBar;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Cart extends AppCompatActivity implements CartAdapter.OnCartItemChangeListener {

    private RecyclerView recyclerView;
    private TextView tvTotalPrice, tvEmptyCartMessage;
    private Button btnCheckout;
    private Toolbar toolbar;
    private LinearLayout layoutBottom;
    private ChipNavigationBar bottomNavigationView;

    private CartAdapter adapter;
    private List<CartItem> cartItems;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.cart);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupListeners();
        setupItemTouchHelper();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCartItems();
        if (bottomNavigationView != null) {
            bottomNavigationView.setItemSelected(R.id.nav_store, true);
        }
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar_cart);
        recyclerView = findViewById(R.id.recycler_view_cart);
        tvTotalPrice = findViewById(R.id.tv_tong_tien_cart);
        btnCheckout = findViewById(R.id.btn_thanh_toan_cart);
        tvEmptyCartMessage = findViewById(R.id.tv_empty_cart_message);
        layoutBottom = findViewById(R.id.layout_bottom_cart);
        bottomNavigationView = findViewById(R.id.bottom_navigation_cart);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        // Không hiển thị nút quay lại
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
        }
        // Không cần setNavigationOnClickListener
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        cartItems = new ArrayList<>();
        adapter = new CartAdapter(this, cartItems);
        adapter.setListener(this);
        recyclerView.setAdapter(adapter);
    }

    private void setupListeners() {
        btnCheckout.setOnClickListener(v -> {
            ArrayList<CartItem> selectedItems = new ArrayList<>();
            for (CartItem item : cartItems) {
                if (item.isSelected()) {
                    selectedItems.add(item);
                }
            }

            if (selectedItems.isEmpty()) {
                Toast.makeText(this, "Vui lòng chọn ít nhất một sản phẩm để thanh toán", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(Cart.this, Order.class);
            intent.putExtra("items", (Serializable) selectedItems);
            startActivity(intent);
        });

        // Thêm lại listener cho BottomNavigationView
        bottomNavigationView.setItemSelected(R.id.nav_store, true);
        bottomNavigationView.setOnItemSelectedListener(itemId -> {
            if (itemId == R.id.nav_home) {
                navigateToActivity(Home.class);
            } else if (itemId == R.id.nav_search) {
                navigateToActivity(HomeSearch.class);
            } else if (itemId == R.id.nav_store) {
                // Đang ở đây
            } else if (itemId == R.id.nav_favorite) {
                navigateToActivity(PersonalLibrary.class);
            } else if (itemId == R.id.nav_profile) {
                navigateToActivity(AccountUser.class);
            }
        });
    }
    private void navigateToActivity(Class<?> activityClass) {
        Intent intent = new Intent(this, activityClass);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(intent);
        overridePendingTransition(0, 0);
    }

    private void setupItemTouchHelper() {
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false; 
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                CartItem selectedItem = cartItems.get(position);
                showDeleteConfirmationDialog(selectedItem, position);
            }
        }).attachToRecyclerView(recyclerView);
    }

    private void showDeleteConfirmationDialog(CartItem item, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa sản phẩm")
                .setMessage("Bạn có chắc chắn muốn xóa '" + item.getName() + "' khỏi giỏ hàng?")
                .setPositiveButton("Xóa", (dialog, which) -> deleteItemFromCart(item, position))
                .setNegativeButton("Hủy", (dialog, which) -> adapter.notifyItemChanged(position)) 
                .setOnCancelListener(dialog -> adapter.notifyItemChanged(position)) 
                .show();
    }

    private void deleteItemFromCart(CartItem item, int position) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null || currentUser.getEmail() == null || item.getVolumeId() == null) return;

        db.collection("users").document(currentUser.getEmail()).collection("cart").document(item.getVolumeId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Đã xóa sản phẩm", Toast.LENGTH_SHORT).show();
                    loadCartItems();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    adapter.notifyItemChanged(position); 
                });
    }

    private void loadCartItems() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null || currentUser.getEmail() == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để xem giỏ hàng", Toast.LENGTH_SHORT).show();
            updateCartVisibility();
            return;
        }

        db.collection("users").document(currentUser.getEmail()).collection("cart")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    cartItems.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        try {
                            CartItem item = new CartItem();
                            item.setVolumeId(doc.getId());
                            item.setStoryId(doc.getString("storyId"));
                            item.setName(doc.getString("name"));
                            item.setCoverUrl(doc.getString("coverUrl"));
                            
                            if (doc.get("price") instanceof Number) {
                                item.setPrice(((Number) doc.get("price")).doubleValue());
                            }
                            if (doc.get("quantity") instanceof Number) {
                                item.setQuantity(((Number) doc.get("quantity")).intValue());
                            }
                            
                            cartItems.add(item);

                        } catch (Exception e) {
                            Log.e("CartActivity", "Error parsing cart item: " + doc.getId(), e);
                        }
                    }
                    adapter.notifyDataSetChanged();
                    updateCartVisibility();
                    calculateTotalPrice();
                })
                .addOnFailureListener(e -> {
                    Log.e("CartActivity", "Error loading cart items", e);
                    updateCartVisibility();
                });
    }

    private void updateCartVisibility() {
        if (cartItems.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            tvEmptyCartMessage.setVisibility(View.VISIBLE);
            layoutBottom.setVisibility(View.GONE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            tvEmptyCartMessage.setVisibility(View.GONE);
            layoutBottom.setVisibility(View.VISIBLE);
        }
    }

    private void calculateTotalPrice() {
        double totalPrice = 0;
        for (CartItem item : cartItems) {
            if (item.isSelected()) {
                totalPrice += item.getPrice() * item.getQuantity();
            }
        }
        tvTotalPrice.setText(String.format("%,.0fđ", totalPrice));
    }

    @Override
    public void onQuantityChange() {
        calculateTotalPrice();
    }

    @Override
    public void onItemSelectionChange() {
        calculateTotalPrice();
    }
}
