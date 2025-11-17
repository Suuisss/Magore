package com.example.magoze_app.ui.library;

import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.magoze_app.R;

// SỬA ĐỔI: Chuyển từ Fragment sang AppCompatActivity
public class PersonalLibraryHistory extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // SỬA ĐỔI: Dùng setContentView để thiết lập layout
        setContentView(R.layout.personal_library_history);

        // TODO: Thêm logic để tải và hiển thị lịch sử thư viện ở đây
        // Ví dụ: ánh xạ RecyclerView, nút back, và tải dữ liệu từ Firestore
    }
}
