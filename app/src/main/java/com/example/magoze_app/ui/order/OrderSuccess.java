package com.example.magoze_app.ui.order;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.MainActivity;
import com.example.magoze_app.R;

public class OrderSuccess extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.order_success);

        // Ánh xạ Views
        ImageView btnBack = findViewById(R.id.btn_back_order_success);
        Button btnContinueShopping = findViewById(R.id.btn_continue_shopping); // Vui lòng thêm nút này vào XML
        Button btnViewOrder = findViewById(R.id.btn_view_order);             // Vui lòng thêm nút này vào XML

        // Xử lý sự kiện click
        btnBack.setOnClickListener(v -> {
            // Quay về trang chủ
            navigateToMain();
        });

        // Giữ chỗ cho các nút bạn sẽ thêm
        if (btnContinueShopping != null) {
            btnContinueShopping.setOnClickListener(v -> {
                // Quay về trang chủ để tiếp tục mua sắm
                navigateToMain();
            });
        }
        
        if (btnViewOrder != null) {
            btnViewOrder.setOnClickListener(v -> {
                // Điều hướng đến màn hình chi tiết đơn hàng (ví dụ: OrderInDelivery)
                Intent intent = new Intent(OrderSuccess.this, OrderInDelivery.class);
                startActivity(intent);
            });
        }
    }

    private void navigateToMain() {
        Intent intent = new Intent(OrderSuccess.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        navigateToMain();
    }
}
