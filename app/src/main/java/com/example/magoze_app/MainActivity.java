package com.example.magoze_app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.ui.auth.Login;
import com.example.magoze_app.ui.home.Home;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.start_app);

        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        // Lấy view root để bắt sự kiện click toàn màn hình
        View rootView = findViewById(R.id.start_app);
        
        rootView.setOnClickListener(v -> {
            if (currentUser != null) {
                // Nếu đã đăng nhập -> vào Home
                Intent intent = new Intent(MainActivity.this, Home.class);
                startActivity(intent);
            } else {
                // Chưa đăng nhập -> vào Login
                Intent intent = new Intent(MainActivity.this, Login.class);
                startActivity(intent);
            }
            finish();
        });
    }
}
