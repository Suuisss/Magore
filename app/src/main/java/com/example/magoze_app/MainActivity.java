package com.example.magoze_app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.magoze_app.ui.account.AccountUser;
import com.example.magoze_app.ui.auth.Login;

public class MainActivity extends AppCompatActivity {
    private Button btn_touch_start_app;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.start_app);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.start_app), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        btn_touch_start_app = findViewById(R.id.btn_touch_start_app);
        btn_touch_start_app.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, Login.class);
            startActivity(intent);
            finish(); // Đóng MainActivity lại sau khi chuyển màn hình
        });


    }

}