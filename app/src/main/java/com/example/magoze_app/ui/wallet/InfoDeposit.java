package com.example.magoze_app.ui.wallet;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.functions.FirebaseFunctions;

import org.mindrot.jbcrypt.BCrypt;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class InfoDeposit extends AppCompatActivity {

    private static final String TAG = "InfoDeposit";

    private TextView tvAccountName, tvAccountNumber, tvAmount, tvTransactionCode, tvTime;
    private Button btnConfirm;
    private ImageView btnBack;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private FirebaseFunctions mFunctions;

    private String amountStr;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.info_deposit);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        mFunctions = FirebaseFunctions.getInstance();

        initViews();
        getIntentDataAndDisplay();
        setupListeners();
    }

    private void initViews() {
        tvAccountName = findViewById(R.id.tv_account_name_info_deposit);
        tvAccountNumber = findViewById(R.id.tv_account_number_info_deposit);
        tvAmount = findViewById(R.id.tv_amount_info_deposit);
        tvTransactionCode = findViewById(R.id.tv_transaction_code_info_deposit);
        tvTime = findViewById(R.id.tv_time_info_deposit);
        btnConfirm = findViewById(R.id.btn_confirm_info_deposit);
        btnBack = findViewById(R.id.btn_back_info_deposit);
    }

    private void getIntentDataAndDisplay() {
        Intent intent = getIntent();
        String accountName = intent.getStringExtra("ACCOUNT_NAME");
        String accountNumber = intent.getStringExtra("ACCOUNT_NUMBER");
        amountStr = intent.getStringExtra("AMOUNT");

        tvAccountName.setText(accountName);
        tvAccountNumber.setText(accountNumber);
        double amountValue = Double.parseDouble(amountStr);
        tvAmount.setText(String.format(Locale.GERMANY, "%,.0f VNĐ", amountValue));

        // Tạo mã giao dịch và thời gian tạm thời
        String transactionCode = "MGD" + System.currentTimeMillis();
        tvTransactionCode.setText(transactionCode);

        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm dd/MM/yyyy", Locale.getDefault());
        tvTime.setText(sdf.format(new Date()));
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnConfirm.setOnClickListener(v -> showConfirmPasswordDialog());
    }

    private void showConfirmPasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_password_deposit_wallet, null);
        builder.setView(dialogView);

        final AlertDialog dialog = builder.create();

        EditText[] pinFields = {
                dialogView.findViewById(R.id.et_pin1_dialog_password_deposit_wallet),
                dialogView.findViewById(R.id.et_pin2_dialog_password_deposit_wallet),
                dialogView.findViewById(R.id.et_pin3_dialog_password_deposit_wallet),
                dialogView.findViewById(R.id.et_pin4_dialog_password_deposit_wallet),
                dialogView.findViewById(R.id.et_pin5_dialog_password_deposit_wallet),
                dialogView.findViewById(R.id.et_pin6_dialog_password_deposit_wallet)
        };
        Button btnDialogConfirm = dialogView.findViewById(R.id.btn_confirm_dialog_password_deposit_wallet);
        TextView tvTimeRemaining = dialogView.findViewById(R.id.tv_time_remaining_dialog_password_deposit_wallet);

        setupPinAutoFocus(pinFields);

        btnDialogConfirm.setOnClickListener(v -> {
            StringBuilder pin = new StringBuilder();
            for (EditText field : pinFields) {
                pin.append(field.getText().toString());
            }
            if (pin.length() == 6) {
                processDeposit(pin.toString());
                dialog.dismiss();
            } else {
                Toast.makeText(this, "Vui lòng nhập đủ 6 số.", Toast.LENGTH_SHORT).show();
            }
        });

        new CountDownTimer(30000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                tvTimeRemaining.setText(String.format("Thời gian còn lại: 00:%02d", millisUntilFinished / 1000));
            }
            @Override
            public void onFinish() {
                if (dialog.isShowing()) dialog.dismiss();
            }
        }.start();

        dialog.show();
    }

    private void setupPinAutoFocus(EditText[] pinFields) {
        for (int i = 0; i < pinFields.length; i++) {
            final int currentIndex = i;
            pinFields[currentIndex].addTextChangedListener(new TextWatcher() {
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (s.length() == 1 && currentIndex < pinFields.length - 1) {
                        pinFields[currentIndex + 1].requestFocus();
                    }
                }
                public void afterTextChanged(Editable s) {}
            });
        }
    }

    private void processDeposit(String inputPassword) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;

        DocumentReference userDocRef = db.collection("users").document(currentUser.getUid());

        userDocRef.get().addOnSuccessListener(documentSnapshot -> {
            if (!documentSnapshot.exists() || !documentSnapshot.contains("walletPassword")) {
                Toast.makeText(this, "Không tìm thấy thông tin ví.", Toast.LENGTH_SHORT).show();
                return;
            }
            String hashedPassword = documentSnapshot.getString("walletPassword");
            if (BCrypt.checkpw(inputPassword, hashedPassword)) {
                executeTransaction(userDocRef);
            } else {
                Toast.makeText(this, "Mật khẩu không đúng.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void executeTransaction(DocumentReference userDocRef) {
        double amount = Double.parseDouble(amountStr);

        db.runTransaction(transaction -> {
            // 1. Cộng tiền vào ví người dùng
            transaction.update(userDocRef, "walletBalance", FieldValue.increment(amount));

            // 2. Tạo bản ghi lịch sử giao dịch
            DocumentReference newTransactionRef = userDocRef.collection("transactions").document();
            Map<String, Object> transactionData = new HashMap<>();
            transactionData.put("type", "deposit");
            transactionData.put("description", "Nạp tiền vào ví");
            transactionData.put("amount", amount);
            transactionData.put("timestamp", FieldValue.serverTimestamp());
            transaction.set(newTransactionRef, transactionData);
            
            return null;
        }).addOnSuccessListener(aVoid -> {
            Toast.makeText(InfoDeposit.this, "Nạp tiền thành công!", Toast.LENGTH_SHORT).show();
            sendDepositConfirmationEmail(mAuth.getCurrentUser().getEmail(), amount);
            finish(); // Quay về màn hình trước đó
        }).addOnFailureListener(e -> {
            Toast.makeText(InfoDeposit.this, "Giao dịch thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void sendDepositConfirmationEmail(String userEmail, double amount) {
        Map<String, Object> data = new HashMap<>();
        data.put("email", userEmail);
        data.put("amount", amount);

        mFunctions.getHttpsCallable("sendDepositEmail")
                .call(data)
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Log.w(TAG, "Gửi email thất bại", task.getException());
                    }
                });
    }
}
