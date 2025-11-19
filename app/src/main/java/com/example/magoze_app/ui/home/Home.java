package com.example.magoze_app.ui.home;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.databinding.HomeBinding;
import com.example.magoze_app.ui.account.AccountUser;
import com.example.magoze_app.ui.auth.Login;
import com.example.magoze_app.ui.cart.Cart;
import com.example.magoze_app.ui.library.PersonalLibraryHistory;
import com.example.magoze_app.ui.order.Order;
import com.google.firebase.auth.FirebaseAuth;

public class Home extends AppCompatActivity {

    private HomeBinding binding;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = HomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();

        // TODO: Load data for RecyclerViews

        setupBottomNavigation();

     }

    private void setupBottomNavigation() {
        // Đảm bảo ID này tồn tại trong home.xml
        binding.bottomNavigation.setSelectedItemId(R.id.nav_home);
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                return true; // Đã ở Home
            } else if (itemId == R.id.nav_search) {
                startActivity(new Intent(Home.this, HomeSearch.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (itemId == R.id.nav_store) {
                startActivity(new Intent(Home.this, Order.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (itemId == R.id.nav_favorite) {
                startActivity(new Intent(Home.this, PersonalLibraryHistory.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(Home.this, AccountUser.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }

    private void logout() {
        mAuth.signOut();
        Intent intent = new Intent(Home.this, Login.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
