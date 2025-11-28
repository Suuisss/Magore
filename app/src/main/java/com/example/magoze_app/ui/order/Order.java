package com.example.magoze_app.ui.order;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;
import com.example.magoze_app.adapter.OrderItemAdapter;
import com.example.magoze_app.model.CartItem;
import com.example.magoze_app.ui.account.InfoUser;
import com.example.magoze_app.ui.wallet.Deposit;
import com.example.magoze_app.utils.EmailSender;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class Order extends AppCompatActivity {

    private TextView tvUserName, tvUserPhone, tvUserAddress, tvSubtotal, tvDiscount, tvTotal, tvPaymentMethod;
    private ListView listViewItems;
    private EditText etDiscountCode;
    private Button btnPlaceOrder;
    private ImageView btnBack;
    private RelativeLayout btnPayment;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private ArrayList<CartItem> itemsToOrder;
    private double subtotal = 0;
    private String selectedPaymentMethod = "Ví Magoze";

    private final ActivityResultLauncher<Intent> paymentLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedPaymentMethod = result.getData().getStringExtra(Payment.EXTRA_PAYMENT_METHOD);
                    tvPaymentMethod.setText(selectedPaymentMethod);
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.order);

        itemsToOrder = (ArrayList<CartItem>) getIntent().getSerializableExtra("items");
        if (itemsToOrder == null || itemsToOrder.isEmpty()) {
            Toast.makeText(this, "Không có sản phẩm nào để đặt hàng", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        setupListeners();
        setupOrderItems();
        calculateTotals();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Tải lại thông tin người dùng mỗi khi quay lại màn hình
        loadUserData();
    }

    private void initViews() {
        tvUserName = findViewById(R.id.tv_ten_nguoi_dung_order);
        tvUserPhone = findViewById(R.id.tv_sdt_order);
        tvUserAddress = findViewById(R.id.tv_dia_chi_order);
        tvSubtotal = findViewById(R.id.tv_tien_goc_order);
        tvDiscount = findViewById(R.id.tv_tien_giam_order);
        tvTotal = findViewById(R.id.tv_gia_tong_tien_order);
        listViewItems = findViewById(R.id.listview_san_pham_order);
        etDiscountCode = findViewById(R.id.edt_ma_giam_gia_order);
        btnPlaceOrder = findViewById(R.id.btn_dat_hang_order);
        btnBack = findViewById(R.id.btn_back_order);
        btnPayment = findViewById(R.id.btn_thanh_toan_order);
        tvPaymentMethod = findViewById(R.id.tv_payment_method);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnPlaceOrder.setOnClickListener(v -> placeOrder());
        btnPayment.setOnClickListener(v -> {
            Intent intent = new Intent(Order.this, Payment.class);
            paymentLauncher.launch(intent);
        });
    }

    private void loadUserData() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null || currentUser.getEmail() == null) return;
        
        db.collection("users").document(currentUser.getEmail())
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String fullName = doc.getString("fullName");
                        String phone = doc.getString("phone");
                        String address = doc.getString("address");

                        tvUserName.setText(fullName);
                        tvUserPhone.setText(phone);
                        tvUserAddress.setText(address);

                        if (fullName == null || fullName.isEmpty() || phone == null || phone.isEmpty() || address == null || address.isEmpty()) {
                            showUpdateInfoDialog();
                        }
                    } else {
                        showUpdateInfoDialog();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi tải thông tin người dùng.", Toast.LENGTH_SHORT).show();
                    showUpdateInfoDialog();
                });
    }

    private void showUpdateInfoDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Thông tin chưa đầy đủ")
                .setMessage("Vui lòng cập nhật đầy đủ thông tin (Họ tên, SĐT, Địa chỉ) để tiếp tục đặt hàng.")
                .setPositiveButton("Cập nhật ngay", (dialog, which) -> {
                    startActivity(new Intent(Order.this, InfoUser.class));
                })
                .setNegativeButton("Để sau", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }

    private void setupOrderItems() {
        OrderItemAdapter adapter = new OrderItemAdapter(this, itemsToOrder);
        listViewItems.setAdapter(adapter);
    }
    private void calculateTotals() {
        subtotal = 0;
        for (CartItem item : itemsToOrder) {
            subtotal += item.getPrice() * item.getQuantity();
        }

        double discountValue = 0;

        tvSubtotal.setText(String.format(Locale.GERMANY, "%,.0fđ", subtotal));
        tvDiscount.setText(String.format(Locale.GERMANY, "-%,.0fđ", discountValue));
        tvTotal.setText(String.format(Locale.GERMANY, "%,.0fđ", subtotal - discountValue));
    }

    private void placeOrder() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;

        if (tvUserName.getText().toString().isEmpty() || tvUserPhone.getText().toString().isEmpty() || tvUserAddress.getText().toString().isEmpty()) {
            showUpdateInfoDialog();
            return;
        }

        if ("Ví Magoze".equals(selectedPaymentMethod)) {
            checkWalletBalanceAndProceed();
        } else {
            createOrderInFirestore();
        }
    }

    private void checkWalletBalanceAndProceed() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null || currentUser.getEmail() == null) return;

        db.collection("users").document(currentUser.getEmail()).collection("wallet").document("main").get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Double balance = documentSnapshot.getDouble("balance");
                        if (balance != null && balance >= subtotal) {
                            createOrderInFirestore();
                        } else {
                            showInsufficientFundsDialog();
                        }
                    } else {
                        // Nếu ví không tồn tại, coi như số dư là 0 và hiển thị dialog
                        showInsufficientFundsDialog();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi kiểm tra số dư ví.", Toast.LENGTH_SHORT).show();
                });
    }

    private void showInsufficientFundsDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Không đủ số dư")
                .setMessage("Số dư trong ví không đủ để thanh toán. Bạn có muốn nạp thêm tiền không?")
                .setPositiveButton("Nạp tiền", (dialog, which) -> startActivity(new Intent(Order.this, Deposit.class)))
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void createOrderInFirestore() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null || currentUser.getEmail() == null) return;

        btnPlaceOrder.setEnabled(false);

        WriteBatch batch = db.batch();

        DocumentReference topLevelOrderRef = db.collection("orders").document();
        String newOrderId = topLevelOrderRef.getId();

        Map<String, Object> orderData = new HashMap<>();
        orderData.put("userId", currentUser.getUid()); 
        orderData.put("customerEmail", currentUser.getEmail());
        orderData.put("customerName", tvUserName.getText().toString());
        orderData.put("customerPhone", tvUserPhone.getText().toString());
        orderData.put("address", tvUserAddress.getText().toString());
        orderData.put("paymentMethod", selectedPaymentMethod);
        orderData.put("items", itemsToOrder);
        orderData.put("totalPrice", subtotal);
        orderData.put("status", "pending");
        orderData.put("createdAt", FieldValue.serverTimestamp());

        batch.set(topLevelOrderRef, orderData);

        if ("Ví Magoze".equals(selectedPaymentMethod)) {
            DocumentReference walletRef = db.collection("users").document(currentUser.getEmail()).collection("wallet").document("main");
            batch.update(walletRef, "balance", FieldValue.increment(-subtotal));

            DocumentReference transactionRef = walletRef.collection("transactionHistory").document();
            Map<String, Object> transactionData = new HashMap<>();
            transactionData.put("type", "Thanh toán đơn hàng");
            transactionData.put("amount", -subtotal);
            transactionData.put("timestamp", new Date());
            transactionData.put("detail", "Đơn hàng #" + newOrderId.substring(0, 6));
            batch.set(transactionRef, transactionData);
        }

        Set<String> updatedStoryIds = new HashSet<>();

        for (CartItem item : itemsToOrder) {
            if (item != null && item.getVolumeId() != null && !item.getVolumeId().isEmpty() && item.getStoryId() != null && !item.getStoryId().isEmpty()) {
                DocumentReference itemInCartRef = db.collection("users").document(currentUser.getEmail()).collection("cart").document(item.getVolumeId());
                batch.delete(itemInCartRef);

                DocumentReference volumeRef = db.collection("story").document(item.getStoryId()).collection("Volumes").document(item.getVolumeId());
                batch.update(volumeRef, "stock", FieldValue.increment(-item.getQuantity()));
                
                if (!updatedStoryIds.contains(item.getStoryId())) {
                     DocumentReference storyRef = db.collection("story").document(item.getStoryId());
                     batch.update(storyRef, "purchases", FieldValue.increment(item.getQuantity()));
                }
            } else {
                Log.w("OrderActivity", "Skipping invalid cart item: " + item);
            }
        }

        batch.commit().addOnSuccessListener(aVoid -> {
            Toast.makeText(this, "Đặt hàng thành công!", Toast.LENGTH_LONG).show();
            
            // Gửi email xác nhận
            String emailSubject = "Xác nhận đơn hàng Magoze";
            String emailBody = "Cảm ơn bạn đã đặt hàng tại Magoze!\n\n" +
                               "Mã đơn hàng: " + newOrderId.substring(0, 8) + "\n" +
                               "Tổng tiền: " + String.format(Locale.GERMANY, "%,.0fđ", subtotal) + "\n\n" +
                               "Chúng tôi sẽ sớm xử lý đơn hàng của bạn.";
            new EmailSender(this, currentUser.getEmail(), emailSubject, emailBody).execute();

            Intent intent = new Intent(Order.this, OrderStatus.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Đặt hàng thất bại: " + e.getMessage(), Toast.LENGTH_LONG).show();
            btnPlaceOrder.setEnabled(true);
        });
    }
}
