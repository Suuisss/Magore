package com.example.magoze_app.ui.wallet;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordDepositDialog extends AppCompatActivity {

    public static final String EXTRA_RESULT_SUCCESS = "EXTRA_RESULT_SUCCESS";

    private EditText[] pinFields;
    private Button btnConfirm;
    private TextView tvTimeRemaining;

    private FirebaseFirestore db;
    private CountDownTimer countDownTimer;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_password_deposit_wallet); // dùng layout cũ

        db = FirebaseFirestore.getInstance();

        pinFields = new EditText[]{
                findViewById(R.id.et_pin1_dialog_password_deposit_wallet),
                findViewById(R.id.et_pin2_dialog_password_deposit_wallet),
                findViewById(R.id.et_pin3_dialog_password_deposit_wallet),
                findViewById(R.id.et_pin4_dialog_password_deposit_wallet),
                findViewById(R.id.et_pin5_dialog_password_deposit_wallet),
                findViewById(R.id.et_pin6_dialog_password_deposit_wallet)
        };
        btnConfirm = findViewById(R.id.btn_confirm_dialog_password_deposit_wallet);
        tvTimeRemaining = findViewById(R.id.tv_time_remaining_dialog_password_deposit_wallet);

        setupPinAutoFocus();
        setupConfirmButton();
        startCountdown();
    }

    private void setupPinAutoFocus() {
        for (int i = 0; i < pinFields.length - 1; i++) {
            final int index = i;
            pinFields[i].addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (s.length() == 1) pinFields[index + 1].requestFocus();
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        }
    }

    private void setupConfirmButton() {
        btnConfirm.setOnClickListener(v -> {
            StringBuilder pin = new StringBuilder();
            for (EditText field : pinFields) pin.append(field.getText().toString());

            if (pin.length() == pinFields.length) {
                verifyWalletPassword(pin.toString());
            } else {
                Toast.makeText(this, "Vui lòng nhập đủ 6 số.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void startCountdown() {
        countDownTimer = new CountDownTimer(30000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                tvTimeRemaining.setText(String.format("Thời gian còn lại: 00:%02d", millisUntilFinished / 1000));
            }
            @Override
            public void onFinish() {
                Toast.makeText(PasswordDepositDialog.this, "Hết thời gian xác nhận.", Toast.LENGTH_SHORT).show();
                setResult(RESULT_CANCELED);
                finish();
            }
        }.start();
    }

    private void verifyWalletPassword(String inputPassword) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Không thể xác thực người dùng", Toast.LENGTH_SHORT).show();
            setResult(RESULT_CANCELED);
            finish();
            return;
        }

        db.collection("users").document(user.getUid()).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists() && doc.contains("walletPassword")) {
                        String hashed = doc.getString("walletPassword");
                        if (hashed != null && BCrypt.checkpw(inputPassword, hashed)) {
                            setResult(RESULT_OK);
                            finish();
                        } else {
                            Toast.makeText(this, "Mật khẩu ví không chính xác", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "Không tìm thấy thông tin ví", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
    }
}
