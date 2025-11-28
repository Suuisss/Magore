package com.example.magoze_app.ui.order;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.magoze_app.R;

public class Payment extends AppCompatActivity {

    public static final String EXTRA_PAYMENT_METHOD = "payment_method";

    private Toolbar toolbar;
    private RadioGroup rgPaymentMethods;
    private Button btnConfirm;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.payment);

        toolbar = findViewById(R.id.toolbar_payment);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        rgPaymentMethods = findViewById(R.id.rg_payment_methods);
        btnConfirm = findViewById(R.id.btn_confirm_payment);

        btnConfirm.setOnClickListener(v -> {
            int selectedId = rgPaymentMethods.getCheckedRadioButtonId();

            // Sửa ở đây: Kiểm tra xem người dùng đã chọn chưa
            if (selectedId == -1) {
                Toast.makeText(this, "Vui lòng chọn một phương thức thanh toán", Toast.LENGTH_SHORT).show();
                return; // Dừng lại nếu chưa chọn
            }

            RadioButton selectedRadioButton = findViewById(selectedId);
            String paymentMethod = selectedRadioButton.getText().toString();

            Intent resultIntent = new Intent();
            resultIntent.putExtra(EXTRA_PAYMENT_METHOD, paymentMethod);
            setResult(RESULT_OK, resultIntent);
            finish();
        });
    }
}
