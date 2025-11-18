package com.example.magoze_app.ui.admin.code;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.magoze_app.R;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class DiscountCodeScreen extends AppCompatActivity {

    private EditText edtTenMa, edtLoaiGiam, edtGiaTri, edtSoLuong, edtDieuKien;
    private EditText edtNgayBatDau, edtNgayKetThuc;
    private TextView spinnerCategory;
    private Button btnHuy, btnTaoMa;
    private Toolbar toolbar;

    private FirebaseFirestore db;
    private final Calendar myCalendar = Calendar.getInstance();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.discount_code_screen);

        db = FirebaseFirestore.getInstance();

        initViews();
        setupToolbar();
        setupListeners();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        edtTenMa = findViewById(R.id.edt_ten_ma);
        edtLoaiGiam = findViewById(R.id.edt_loai_giam);
        edtGiaTri = findViewById(R.id.edt_gia_tri);
        edtSoLuong = findViewById(R.id.edt_so_luong);
        edtDieuKien = findViewById(R.id.edt_dieu_kien);
        edtNgayBatDau = findViewById(R.id.edt_ngay_bat_dau);
        edtNgayKetThuc = findViewById(R.id.edt_ngay_ket_thuc);
        spinnerCategory = findViewById(R.id.spinner_category);
        btnHuy = findViewById(R.id.btn_cancel);
        btnTaoMa = findViewById(R.id.btn_create);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        toolbar.setNavigationOnClickListener(v -> finish());
    }


    private void setupListeners() {
        edtNgayBatDau.setOnClickListener(v -> showDatePickerDialog(edtNgayBatDau));
        edtNgayKetThuc.setOnClickListener(v -> showDatePickerDialog(edtNgayKetThuc));
        btnHuy.setOnClickListener(v -> finish());
        btnTaoMa.setOnClickListener(v -> createDiscountCode());

        // Xử lý sự kiện khi người dùng nhấn vào spinnerCategory
        spinnerCategory.setOnClickListener(v -> {
            // Ở đây bạn có thể hiển thị một dialog hoặc một màn hình mới để chọn danh mục
            Toast.makeText(DiscountCodeScreen.this, "Chức năng chọn danh mục", Toast.LENGTH_SHORT).show();
        });
    }

    private void showDatePickerDialog(final EditText dateField) {
        DatePickerDialog.OnDateSetListener dateSetListener = (view, year, month, dayOfMonth) -> {
            myCalendar.set(Calendar.YEAR, year);
            myCalendar.set(Calendar.MONTH, month);
            myCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateLabel(dateField);
        };

        new DatePickerDialog(this, dateSetListener, myCalendar.get(Calendar.YEAR),
                myCalendar.get(Calendar.MONTH), myCalendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateLabel(EditText dateField) {
        String myFormat = "dd/MM/yyyy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        dateField.setText(sdf.format(myCalendar.getTime()));
    }

    private void createDiscountCode() {
        String tenMa = edtTenMa.getText().toString().trim();
        String loaiGiam = edtLoaiGiam.getText().toString().trim();
        String giaTri = edtGiaTri.getText().toString().trim();
        String soLuong = edtSoLuong.getText().toString().trim();
        String dieuKien = edtDieuKien.getText().toString().trim();
        String ngayBatDau = edtNgayBatDau.getText().toString().trim();
        String ngayKetThuc = edtNgayKetThuc.getText().toString().trim();
        String category = spinnerCategory.getText().toString();

        if (tenMa.isEmpty() || loaiGiam.isEmpty() || giaTri.isEmpty() || soLuong.isEmpty() ||
                dieuKien.isEmpty() || ngayBatDau.isEmpty() || ngayKetThuc.isEmpty() || category.equals("Chọn danh mục truyện")) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> discountData = new HashMap<>();
        discountData.put("name", tenMa);
        discountData.put("type", loaiGiam);
        discountData.put("value", Double.parseDouble(giaTri));
        discountData.put("quantity", Integer.parseInt(soLuong));
        discountData.put("condition", dieuKien);
        discountData.put("startDate", ngayBatDau);
        discountData.put("endDate", ngayKetThuc);
        discountData.put("category", category);

        db.collection("discountCodes").add(discountData)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Tạo mã giảm giá thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}

