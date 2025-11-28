package com.example.magoze_app.ui.wallet;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.utils.EmailSender;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class InfoDeposit extends AppCompatActivity {

    private TextView tvAccountName, tvAccountNumber, tvAmount, tvTransactionCode, tvTime;
    private TextInputEditText etPassword;
    private Button btnConfirm;
    private ImageView btnBack;

    private String accountName, accountNumber, amountStr;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.info_deposit);

        accountName = getIntent().getStringExtra("ACCOUNT_NAME");
        accountNumber = getIntent().getStringExtra("ACCOUNT_NUMBER");
        amountStr = getIntent().getStringExtra("AMOUNT");

        initViews();
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        displayInfo();
        setupListeners();
    }

    private void initViews() {
        tvAccountName = findViewById(R.id.tv_account_name_info_deposit);
        tvAccountNumber = findViewById(R.id.tv_account_number_info_deposit);
        tvAmount = findViewById(R.id.tv_amount_info_deposit);
        tvTransactionCode = findViewById(R.id.tv_transaction_code_info_deposit);
        tvTime = findViewById(R.id.tv_time_info_deposit);
        etPassword = findViewById(R.id.et_password_confirm_deposit);
        btnConfirm = findViewById(R.id.btn_confirm_info_deposit);
        btnBack = findViewById(R.id.btn_back_info_deposit);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Đang xử lý...");
    }

    private void displayInfo() {
        tvAccountName.setText(accountName);
        tvAccountNumber.setText(accountNumber);
        
        double amount = Double.parseDouble(amountStr);
        tvAmount.setText(String.format(Locale.GERMANY, "%,.0fđ", amount));

        tvTransactionCode.setText(UUID.randomUUID().toString().substring(0, 12).toUpperCase());
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm dd/MM/yyyy", Locale.getDefault());
        tvTime.setText(sdf.format(new Date()));
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnConfirm.setOnClickListener(v -> confirmPasswordAndDeposit());
    }

    private void confirmPasswordAndDeposit() {
        String password = etPassword.getText().toString();
        if (password.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập mật khẩu để xác nhận", Toast.LENGTH_SHORT).show();
            return;
        }

        progressDialog.show();

        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null || user.getEmail() == null) {
            progressDialog.dismiss();
            return;
        }

        AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), password);
        user.reauthenticate(credential)
                .addOnSuccessListener(aVoid -> processDeposit())
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(InfoDeposit.this, "Mật khẩu không chính xác.", Toast.LENGTH_SHORT).show();
                });
    }

    private void processDeposit() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null || user.getEmail() == null) return;

        WriteBatch batch = db.batch();

        DocumentReference walletRef = db.collection("users").document(user.getEmail()).collection("wallet").document("main");
        double depositAmount = Double.parseDouble(amountStr);
        batch.update(walletRef, "balance", FieldValue.increment(depositAmount));

        DocumentReference transactionRef = walletRef.collection("transactionHistory").document();
        Map<String, Object> transactionData = new HashMap<>();
        transactionData.put("type", "Nạp tiền");
        transactionData.put("amount", depositAmount);
        transactionData.put("timestamp", new Date());
        transactionData.put("detail", "Nạp tiền vào ví");
        batch.set(transactionRef, transactionData);

        batch.commit().addOnSuccessListener(aVoid -> {
            progressDialog.dismiss();
            Toast.makeText(this, "Nạp tiền thành công!", Toast.LENGTH_SHORT).show();
            
            // Gửi email thông báo nạp tiền
            String emailSubject = "Nạp tiền thành công vào Ví Magoze";
            String emailBody = "Chào bạn,\n\n" +
                               "Bạn vừa nạp thành công " + String.format(Locale.GERMANY, "%,.0fđ", depositAmount) + " vào ví Magoze.\n" +
                               "Thời gian: " + new SimpleDateFormat("HH:mm dd/MM/yyyy", Locale.getDefault()).format(new Date()) + "\n" +
                               "Mã giao dịch: " + tvTransactionCode.getText().toString() + "\n\n" +
                               "Cảm ơn bạn đã sử dụng dịch vụ!";
            new EmailSender(this, user.getEmail(), emailSubject, emailBody).execute();

            setResult(RESULT_OK);
            finish();
        }).addOnFailureListener(e -> {
            progressDialog.dismiss();
            Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
}
