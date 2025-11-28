package com.example.magoze_app.ui.wallet;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;

public class Deposit extends AppCompatActivity {

    private EditText etAccountName, etAccountNumber, etAmount;
    private Button btnNext;
    private ImageButton btnBack;

    private final ActivityResultLauncher<Intent> infoDepositLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    finish();
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.deposit);

        initViews();
        setupListeners();
    }

    private void initViews() {
        etAccountName = findViewById(R.id.edt_account_name_deposit);
        etAccountNumber = findViewById(R.id.edt_account_number_deposit);
        etAmount = findViewById(R.id.edt_amount_deposit);
        btnNext = findViewById(R.id.btn_next_deposit);
        btnBack = findViewById(R.id.iv_back_deposit);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnNext.setOnClickListener(v -> {
            String accountName = etAccountName.getText().toString().trim();
            String accountNumber = etAccountNumber.getText().toString().trim();
            String amountStr = etAmount.getText().toString().trim();

            if (accountName.isEmpty() || accountNumber.isEmpty() || amountStr.isEmpty()) {
                Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(this, InfoDeposit.class);
            intent.putExtra("ACCOUNT_NAME", accountName);
            intent.putExtra("ACCOUNT_NUMBER", accountNumber);
            intent.putExtra("AMOUNT", amountStr);
            infoDepositLauncher.launch(intent);
        });
    }
}
