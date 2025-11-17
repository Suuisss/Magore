package com.example.magoze_app.ui.wallet;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.magoze_app.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import org.mindrot.jbcrypt.BCrypt; // Cần import BCrypt

public class PasswordDepositDialog extends DialogFragment {

    public static final String TAG = "PasswordDepositDialog";
    public static final String REQUEST_KEY = "password_dialog_key";
    public static final String BUNDLE_KEY_SUCCESS = "is_success";

    // SỬA ĐỔI: Dùng mảng EditText cho các ô PIN
    private EditText[] pinFields;
    private Button btnConfirm;
    private TextView tvTimeRemaining;

    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_password_deposit_wallet, container, false);

        db = FirebaseFirestore.getInstance();

        // Ánh xạ các views
        pinFields = new EditText[]{
                view.findViewById(R.id.et_pin1_dialog_password_deposit_wallet),
                view.findViewById(R.id.et_pin2_dialog_password_deposit_wallet),
                view.findViewById(R.id.et_pin3_dialog_password_deposit_wallet),
                view.findViewById(R.id.et_pin4_dialog_password_deposit_wallet),
                view.findViewById(R.id.et_pin5_dialog_password_deposit_wallet),
                view.findViewById(R.id.et_pin6_dialog_password_deposit_wallet)
        };
        btnConfirm = view.findViewById(R.id.btn_confirm_dialog_password_deposit_wallet);
        tvTimeRemaining = view.findViewById(R.id.tv_time_remaining_dialog_password_deposit_wallet);

        setupListeners();
        startCountdown();

        return view;
    }

    private void setupListeners() {
        setupPinAutoFocus();

        btnConfirm.setOnClickListener(v -> {
            StringBuilder pin = new StringBuilder();
            for (EditText field : pinFields) {
                pin.append(field.getText().toString());
            }

            if (pin.length() == 6) {
                verifyWalletPassword(pin.toString());
            } else {
                Toast.makeText(getContext(), "Vui lòng nhập đủ 6 số.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupPinAutoFocus() {
        for (int i = 0; i < pinFields.length - 1; i++) {
            final int currentIndex = i;
            pinFields[currentIndex].addTextChangedListener(new TextWatcher() {
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (s.length() == 1) {
                        pinFields[currentIndex + 1].requestFocus();
                    }
                }
                public void afterTextChanged(Editable s) {}
            });
        }
    }

    private void startCountdown() {
        new CountDownTimer(30000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                tvTimeRemaining.setText(String.format("Thời gian còn lại: 00:%02d", millisUntilFinished / 1000));
            }

            @Override
            public void onFinish() {
                if (getDialog() != null && getDialog().isShowing()) {
                    dismiss();
                    Toast.makeText(getContext(), "Hết thời gian xác nhận.", Toast.LENGTH_SHORT).show();
                }
            }
        }.start();
    }

    // SỬA ĐỔI: Dùng BCrypt để xác thực mật khẩu ví
    private void verifyWalletPassword(String inputPassword) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(getContext(), "Không thể xác thực người dùng", Toast.LENGTH_SHORT).show();
            dismiss();
            return;
        }

        db.collection("users").document(user.getUid()).get()
            .addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists() && documentSnapshot.contains("walletPassword")) {
                    String hashedPassword = documentSnapshot.getString("walletPassword");
                    if (BCrypt.checkpw(inputPassword, hashedPassword)) {
                        // Mật khẩu đúng
                        sendResult(true);
                    } else {
                        // Mật khẩu sai
                        Toast.makeText(getContext(), "Mật khẩu ví không chính xác", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getContext(), "Không tìm thấy thông tin ví", Toast.LENGTH_SHORT).show();
                }
            })
            .addOnFailureListener(e -> {
                Toast.makeText(getContext(), "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
    }

    private void sendResult(boolean isSuccess) {
        Bundle result = new Bundle();
        result.putBoolean(BUNDLE_KEY_SUCCESS, isSuccess);
        getParentFragmentManager().setFragmentResult(REQUEST_KEY, result);
        dismiss();
    }
}
