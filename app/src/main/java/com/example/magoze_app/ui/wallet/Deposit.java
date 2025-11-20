package com.example.magoze_app.ui.wallet;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;

public class Deposit extends AppCompatActivity {

    private EditText edtAccountName, edtAccountNumber, edtAmount;
    private Button btnNext, btnBack;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.deposit);

        edtAccountName = findViewById(R.id.edt_account_name_deposit);
        edtAccountNumber = findViewById(R.id.edt_account_number_deposit);
        edtAmount = findViewById(R.id.edt_amount_deposit);
        btnNext = findViewById(R.id.btn_next_deposit);
        btnBack = findViewById(R.id.btn_back_deposit);

        // Back button
        btnBack.setOnClickListener(v -> finish());

        // Next button → mở InfoDeposit Activity và truyền dữ liệu
        btnNext.setOnClickListener(v -> {
            String accountName = edtAccountName.getText().toString().trim();
            String accountNumber = edtAccountNumber.getText().toString().trim();
            String amount = edtAmount.getText().toString().trim();

            if (TextUtils.isEmpty(accountName) || TextUtils.isEmpty(accountNumber) || TextUtils.isEmpty(amount)) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(this, InfoDeposit.class);
            intent.putExtra("ACCOUNT_NAME", accountName);
            intent.putExtra("ACCOUNT_NUMBER", accountNumber);
            intent.putExtra("AMOUNT", amount);
            startActivity(intent);
        });
    }
}
