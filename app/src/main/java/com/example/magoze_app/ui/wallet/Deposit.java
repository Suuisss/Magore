package com.example.magoze_app.ui.wallet;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.MainActivity; // Import MainActivity
import com.example.magoze_app.R;

public class Deposit extends AppCompatActivity {

    private EditText edtAccountName, edtAccountNumber, edtAmount;
    private Button btnNext;
    private ImageView btnBack;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.deposit);

        initViews();
        setupListeners();
    }

    private void initViews() {
        edtAccountName = findViewById(R.id.edt_account_name_deposit);
        edtAccountNumber = findViewById(R.id.edt_account_number_deposit);
        edtAmount = findViewById(R.id.edt_amount_deposit);
        btnNext = findViewById(R.id.btn_next_deposit);
        btnBack = findViewById(R.id.btn_back_deposit);
    }

    private void setupListeners() {
        // SỬA ĐỔI: Khi nhấn quay lại, chuyển về màn hình chính (nơi chứa Wallet)
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(Deposit.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            // Bạn có thể thêm một extra để báo cho MainActivity cần hiển thị Wallet Fragment
            // intent.putExtra("NAVIGATE_TO", "WALLET"); 
            startActivity(intent);
            finish(); // Đóng màn hình Deposit
        });

        // Khi nhấn "Tiếp", chuyển đến trang InfoDeposit và truyền dữ liệu
        btnNext.setOnClickListener(v -> {
            String accountName = edtAccountName.getText().toString().trim();
            String accountNumber = edtAccountNumber.getText().toString().trim();
            String amount = edtAmount.getText().toString().trim();

            // Kiểm tra thông tin đầu vào
            if (TextUtils.isEmpty(accountName) || TextUtils.isEmpty(accountNumber) || TextUtils.isEmpty(amount)) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            // Tạo Intent để chuyển đến InfoDeposit
            Intent intent = new Intent(Deposit.this, InfoDeposit.class);

            // Đính kèm dữ liệu vào Intent
            intent.putExtra("ACCOUNT_NAME", accountName);
            intent.putExtra("ACCOUNT_NUMBER", accountNumber);
            intent.putExtra("AMOUNT", amount);

            startActivity(intent);
        });
    }
}
