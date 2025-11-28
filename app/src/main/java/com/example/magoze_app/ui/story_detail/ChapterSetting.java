package com.example.magoze_app.ui.story_detail;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioGroup;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.magoze_app.R;

public class ChapterSetting extends AppCompatActivity {

    public static final String EXTRA_BG_COLOR = "selected_bg_color";
    public static final String EXTRA_READING_MODE = "reading_mode";
    public static final String EXTRA_AUTO_SCROLL = "auto_scroll";

    private Toolbar toolbar;
    private RadioGroup rgTheme, rgReadingMode, rgAutoScroll;
    private Button btnSaveSettings;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chapter_setting);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        toolbar.setNavigationOnClickListener(v -> finish());

        rgTheme = findViewById(R.id.rg_theme);
        rgReadingMode = findViewById(R.id.rg_reading_mode);
        rgAutoScroll = findViewById(R.id.rg_auto_scroll);
        btnSaveSettings = findViewById(R.id.btn_save_settings);

        loadCurrentSettings();

        btnSaveSettings.setOnClickListener(v -> saveSettingsAndFinish());
    }

    private void loadCurrentSettings() {
        // These are the settings passed from ChapterDetail, representing the current state
        String currentBgColor = getIntent().getStringExtra(EXTRA_BG_COLOR);
        String currentReadingMode = getIntent().getStringExtra(EXTRA_READING_MODE);
        boolean isAutoScrollOn = getIntent().getBooleanExtra(EXTRA_AUTO_SCROLL, false);

        // Set the radio buttons to reflect the current settings
        if ("#212121".equals(currentBgColor)) {
            rgTheme.check(R.id.rb_dark);
        } else {
            rgTheme.check(R.id.rb_light);
        }

        if ("flip".equals(currentReadingMode)) {
            rgReadingMode.check(R.id.rb_flip);
        } else {
            rgReadingMode.check(R.id.rb_scroll);
        }

        if (isAutoScrollOn) {
            rgAutoScroll.check(R.id.rb_auto_scroll_on);
        } else {
            rgAutoScroll.check(R.id.rb_auto_scroll_off);
        }
    }

    private void saveSettingsAndFinish() {
        Intent resultIntent = new Intent();

        String bgColor = rgTheme.getCheckedRadioButtonId() == R.id.rb_dark ? "#212121" : "#FFFFFF";
        resultIntent.putExtra(EXTRA_BG_COLOR, bgColor);

        String readingMode = rgReadingMode.getCheckedRadioButtonId() == R.id.rb_flip ? "flip" : "scroll";
        resultIntent.putExtra(EXTRA_READING_MODE, readingMode);

        boolean isAutoScrollOn = rgAutoScroll.getCheckedRadioButtonId() == R.id.rb_auto_scroll_on;
        resultIntent.putExtra(EXTRA_AUTO_SCROLL, isAutoScrollOn);

        setResult(RESULT_OK, resultIntent);
        finish();
    }
}
