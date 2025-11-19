package com.example.magoze_app.ui.order;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.ui.home.Home;

public class OrderSuccess extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.order_success);

        ImageView btnBack = findViewById(R.id.btn_back_order_success);
        Button btnContinueShopping = findViewById(R.id.btn_continue_shopping);
        Button btnViewOrder = findViewById(R.id.btn_view_order);

        // Back về Home
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(OrderSuccess.this, Home.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        // Tiếp tục mua sắm → về Home
        btnContinueShopping.setOnClickListener(v -> {
            Intent intent = new Intent(OrderSuccess.this, Home.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        // Xem đơn hàng → điều hướng tới OrderInDelivery Activity
        btnViewOrder.setOnClickListener(v -> {
            Intent intent = new Intent(OrderSuccess.this, OrderInDelivery.class);
            startActivity(intent);
        });
    }
}
