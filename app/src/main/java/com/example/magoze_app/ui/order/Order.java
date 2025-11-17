package com.example.magoze_app.ui.order;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.model.CartItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class Order extends AppCompatActivity {

    // Views
    private TextView tvUserName, tvUserPhone, tvUserAddress, tvSubtotal, tvDiscount, tvTotal;
    private ListView listViewItems;
    private EditText etDiscountCode;
    private Button btnPlaceOrder;
    private ImageView btnBack;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private ArrayList<CartItem> itemsToOrder;
    private double subtotal = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.order);

        itemsToOrder = (ArrayList<CartItem>) getIntent().getSerializableExtra("items");
        if (itemsToOrder == null || itemsToOrder.isEmpty()) {
            Toast.makeText(this, "Không có sản phẩm nào để đặt hàng", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        setupListeners();
        loadUserData();
        setupOrderItems();
        calculateTotals();
    }

    private void initViews() {
        tvUserName = findViewById(R.id.tv_ten_nguoi_dung_order);
        tvUserPhone = findViewById(R.id.tv_sdt_order);
        tvUserAddress = findViewById(R.id.tv_dia_chi_order);
        tvSubtotal = findViewById(R.id.tv_tien_goc_order);
        tvDiscount = findViewById(R.id.tv_tien_giam_order);
        tvTotal = findViewById(R.id.tv_gia_tong_tien_order);
        listViewItems = findViewById(R.id.listview_san_pham_order);
        etDiscountCode = findViewById(R.id.edt_ma_giam_gia_order);
        btnPlaceOrder = findViewById(R.id.btn_dat_hang_order);
        btnBack = findViewById(R.id.btn_back_order);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnPlaceOrder.setOnClickListener(v -> placeOrder());
    }

    private void loadUserData() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;

        db.collection("users").document(currentUser.getUid()).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                tvUserName.setText(doc.getString("fullName"));
                tvUserPhone.setText(doc.getString("phone"));
                tvUserAddress.setText(doc.getString("address"));
            }
        });
    }

    private void setupOrderItems() {
        OrderItemAdapter adapter = new OrderItemAdapter(this, itemsToOrder);
        listViewItems.setAdapter(adapter);
    }

    private void calculateTotals() {
        subtotal = 0;
        for (CartItem item : itemsToOrder) {
            subtotal += item.getPrice() * item.getQuantity();
        }
        
        double discountValue = 0; // Logic mã giảm giá sẽ được thêm ở đây

        tvSubtotal.setText(String.format(Locale.GERMANY, "%,.0fđ", subtotal));
        tvDiscount.setText(String.format(Locale.GERMANY, "-%,.0fđ", discountValue));
        tvTotal.setText(String.format(Locale.GERMANY, "%,.0fđ", subtotal - discountValue));
    }

    private void placeOrder() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để đặt hàng", Toast.LENGTH_SHORT).show();
            return;
        }

        btnPlaceOrder.setEnabled(false);

        WriteBatch batch = db.batch();
        DocumentReference orderRef = db.collection("orders").document();

        Map<String, Object> orderData = new HashMap<>();
        orderData.put("userId", currentUser.getUid());
        orderData.put("userName", tvUserName.getText().toString());
        orderData.put("userPhone", tvUserPhone.getText().toString());
        orderData.put("userAddress", tvUserAddress.getText().toString());
        orderData.put("items", itemsToOrder);
        orderData.put("totalAmount", subtotal);
        orderData.put("status", "pending");
        orderData.put("createdAt", FieldValue.serverTimestamp());
        batch.set(orderRef, orderData);

        for (CartItem item : itemsToOrder) {
            if (item.getProductId() != null) {
                DocumentReference itemInCartRef = db.collection("carts").document(currentUser.getUid()).collection("items").document(item.getProductId());
                batch.delete(itemInCartRef);
            }
        }

        batch.commit().addOnSuccessListener(aVoid -> {
            Toast.makeText(this, "Đặt hàng thành công!", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(Order.this, OrderSuccess.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Đặt hàng thất bại: " + e.getMessage(), Toast.LENGTH_LONG).show();
            btnPlaceOrder.setEnabled(true);
        });
    }
}
