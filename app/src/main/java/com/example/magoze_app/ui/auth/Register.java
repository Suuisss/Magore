package com.example.magoze_app.ui.auth;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.data.model.AccountUser;
import com.example.magoze_app.data.model.ListAccountUser;

public class Register extends AppCompatActivity {
    private EditText edt_email_register, edt_password_register, edt_confirm_password_register;
    private Button continue_button_register;
    private TextView tv_login_register;
    private ImageView img_register_banner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.register);

        edt_email_register = findViewById(R.id.edt_email_register);
        edt_password_register = findViewById(R.id.edt_password_register);
        edt_confirm_password_register = findViewById(R.id.edt_confirm_password_register);
        continue_button_register = findViewById(R.id.continue_button_register);
        tv_login_register = findViewById(R.id.tv_login_register);
        img_register_banner = findViewById(R.id.img_register_banner);

        continue_button_register.setOnClickListener(v -> {
            String email = edt_email_register.getText().toString().trim();
            String password = edt_password_register.getText().toString().trim();
            String confirmPassword = edt_confirm_password_register.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Email không hợp lệ", Toast.LENGTH_SHORT).show();
                return;
            }

            if (isEmailExists(email)) {
                Toast.makeText(this, "Email đã tồn tại!", Toast.LENGTH_SHORT).show();
                return;
            }

            AccountUser newUser = new AccountUser(email, password, "user");
            ListAccountUser.register(newUser);

            Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
        });
    }

    private boolean isEmailExists(String email) {
        for (AccountUser user : ListAccountUser.getUserList()) {
            if (user.getEmail().equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }
}
