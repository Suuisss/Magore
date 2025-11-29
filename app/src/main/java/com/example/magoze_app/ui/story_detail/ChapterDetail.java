package com.example.magoze_app.ui.story_detail;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SnapHelper;

import com.bumptech.glide.Glide;
import com.example.magoze_app.R;
import com.example.magoze_app.model.Chapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChapterDetail extends AppCompatActivity {

    private TextView tvChapterTitle;
    private RecyclerView rvPages;
    private Toolbar toolbar;
    private ImageButton btnScrollToTop, btnSettings, btnPrevChapter, btnNextChapter, btnChapterList;
    private LinearLayout layoutLockedChapter;
    private ProgressBar progressBar;

    private String storyId, chapterId;

    private List<String> pageImages;
    private PageAdapter pageAdapter;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private List<Chapter> chapterList = new ArrayList<>();
    private int currentChapterIndex = -1;
    private boolean viewCountIncremented = false;

    private static final String PREFS_NAME = "ChapterSettings";
    private static final String KEY_BG_COLOR = "BackgroundColor";
    private static final String KEY_READING_MODE = "ReadingMode";
    private static final String KEY_AUTO_SCROLL = "AutoScroll";

    private String currentBgColor;
    private String currentReadingMode;
    private boolean isAutoScrollOn;

    private final Handler autoScrollHandler = new Handler(Looper.getMainLooper());
    private Runnable autoScrollRunnable;
    private boolean isUserTouching = false;

    private final ActivityResultLauncher<Intent> settingsLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == AppCompatActivity.RESULT_OK && result.getData() != null) {
                    currentBgColor = result.getData().getStringExtra(ChapterSetting.EXTRA_BG_COLOR);
                    currentReadingMode = result.getData().getStringExtra(ChapterSetting.EXTRA_READING_MODE);
                    isAutoScrollOn = result.getData().getBooleanExtra(ChapterSetting.EXTRA_AUTO_SCROLL, false);
                    saveSettings();
                    applySettings();
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Cấm chụp ảnh màn hình cho Activity này
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        
        setContentView(R.layout.chapter_detail);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        storyId = getIntent().getStringExtra("STORY_ID");
        chapterId = getIntent().getStringExtra("CHAPTER_ID");

        if (storyId == null || chapterId == null) {
            Toast.makeText(this, "Không tìm thấy chapter", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        loadSettings();
        applySettings();

        checkAccessAndLoadContent();
        loadChapterListForNavigation();
    }

    private void loadSettings() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        currentBgColor = prefs.getString(KEY_BG_COLOR, "#FFFFFF");
        currentReadingMode = prefs.getString(KEY_READING_MODE, "scroll");
        isAutoScrollOn = prefs.getBoolean(KEY_AUTO_SCROLL, false);
    }

    private void saveSettings() {
        SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString(KEY_BG_COLOR, currentBgColor);
        editor.putString(KEY_READING_MODE, currentReadingMode);
        editor.putBoolean(KEY_AUTO_SCROLL, isAutoScrollOn);
        editor.apply();
    }

    @SuppressLint("ClickableViewAccessibility")
    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        tvChapterTitle = findViewById(R.id.toolbar_title);
        rvPages = findViewById(R.id.rv_pages);
        btnScrollToTop = findViewById(R.id.btn_scroll_to_top);
        btnSettings = findViewById(R.id.action_settings);
        layoutLockedChapter = findViewById(R.id.layout_locked_chapter);
        progressBar = findViewById(R.id.progress_bar);

        btnPrevChapter = findViewById(R.id.btn_prev_chapter);
        btnNextChapter = findViewById(R.id.btn_next_chapter);
        btnChapterList = findViewById(R.id.btn_chapter_list);

        pageImages = new ArrayList<>();

        btnSettings.setOnClickListener(v -> {
            Intent intent = new Intent(ChapterDetail.this, ChapterSetting.class);
            intent.putExtra(ChapterSetting.EXTRA_BG_COLOR, currentBgColor);
            intent.putExtra(ChapterSetting.EXTRA_READING_MODE, currentReadingMode);
            intent.putExtra(ChapterSetting.EXTRA_AUTO_SCROLL, isAutoScrollOn);
            settingsLauncher.launch(intent);
        });

        btnPrevChapter.setOnClickListener(v -> navigateToChapter(currentChapterIndex - 1));
        btnNextChapter.setOnClickListener(v -> navigateToChapter(currentChapterIndex + 1));
        btnChapterList.setOnClickListener(v -> showChapterListDialog());

        rvPages.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                isUserTouching = true;
                stopAutoScroll();
            } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                isUserTouching = false;
            }
            return false;
        });
    }

    private void applySettings() {
        int bgColor = Color.parseColor(currentBgColor);
        rvPages.setBackgroundColor(bgColor);
        toolbar.setBackgroundColor(bgColor);

        if ("#FFFFFF".equals(currentBgColor)) { // Light theme
            tvChapterTitle.setTextColor(Color.BLACK);
            btnSettings.setColorFilter(Color.BLACK);
            final Drawable upArrow = ContextCompat.getDrawable(this, R.drawable.ic_back);
            if (upArrow != null) {
                upArrow.setColorFilter(Color.BLACK, PorterDuff.Mode.SRC_ATOP);
                getSupportActionBar().setHomeAsUpIndicator(upArrow);
            }
        } else { // Dark theme
            tvChapterTitle.setTextColor(Color.WHITE);
            btnSettings.setColorFilter(Color.WHITE);
            final Drawable upArrow = ContextCompat.getDrawable(this, R.drawable.ic_back);
            if (upArrow != null) {
                upArrow.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
                getSupportActionBar().setHomeAsUpIndicator(upArrow);
            }
        }

        pageAdapter = new PageAdapter(pageImages, currentReadingMode);
        rvPages.setAdapter(pageAdapter);

        SnapHelper existingSnapHelper = rvPages.getOnFlingListener() instanceof SnapHelper ? (SnapHelper) rvPages.getOnFlingListener() : null;
        if (existingSnapHelper != null) {
            existingSnapHelper.attachToRecyclerView(null);
        }
        rvPages.clearOnScrollListeners();

        if ("flip".equals(currentReadingMode)) {
            stopAutoScroll();
            LinearLayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
            rvPages.setLayoutManager(layoutManager);
            new PagerSnapHelper().attachToRecyclerView(rvPages);
            btnScrollToTop.setVisibility(View.GONE);
        } else { // "scroll" mode
            final LinearLayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
            rvPages.setLayoutManager(layoutManager);
            btnScrollToTop.setOnClickListener(v -> rvPages.smoothScrollToPosition(0));
            rvPages.addOnScrollListener(new RecyclerView.OnScrollListener() {
                @Override
                public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                    super.onScrolled(recyclerView, dx, dy);
                    if (layoutManager.findFirstVisibleItemPosition() > 0) {
                        btnScrollToTop.setVisibility(View.VISIBLE);
                    } else {
                        btnScrollToTop.setVisibility(View.GONE);
                    }
                }
            });
            btnScrollToTop.setVisibility(View.GONE);

            if (isAutoScrollOn) {
                startAutoScroll();
            } else {
                stopAutoScroll();
            }
        }
    }

    private void startAutoScroll() {
        stopAutoScroll();
        if (!"scroll".equals(currentReadingMode) || isUserTouching) return;

        autoScrollRunnable = new Runnable() {
            @Override
            public void run() {
                if (rvPages != null) {
                    rvPages.smoothScrollBy(0, 5);
                    autoScrollHandler.postDelayed(this, 16);
                }
            }
        };
        autoScrollHandler.postDelayed(autoScrollRunnable, 1000);
    }

    private void stopAutoScroll() {
        if (autoScrollRunnable != null) {
            autoScrollHandler.removeCallbacks(autoScrollRunnable);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopAutoScroll();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isAutoScrollOn && !isUserTouching) {
            startAutoScroll();
        }
    }

    private void checkAccessAndLoadContent() {
        progressBar.setVisibility(View.VISIBLE);
        layoutLockedChapter.setVisibility(View.GONE);
        rvPages.setVisibility(View.GONE);

        FirebaseUser user = mAuth.getCurrentUser();

        db.collection("story").document(storyId).collection("Chapters").document(chapterId)
                .get()
                .addOnSuccessListener(chapterDoc -> {
                    if (!chapterDoc.exists()) {
                        Toast.makeText(this, "Chương không tồn tại.", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }

                    Double price = chapterDoc.getDouble("cost");
                    boolean isFree = (price != null && price == 0.0);

                    Chapter chapter = chapterDoc.toObject(Chapter.class);
                    if (chapter == null) {
                        Toast.makeText(this, "Lỗi đọc dữ liệu chương.", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }
                    chapter.setId(chapterDoc.getId());

                    if (isFree) {
                        showContent(chapter);
                        return;
                    }

                    if (user == null || user.getEmail() == null) {
                        showLockedViewAndGoBack();
                        return;
                    }

                    db.collection("users").document(user.getEmail())
                            .collection("library")
                            .document(chapterId)
                            .get()
                            .addOnSuccessListener(documentSnapshot -> {
                                if (documentSnapshot.exists() &&
                                        "digital_purchase".equals(documentSnapshot.getString("type"))) {
                                    // Đã mua
                                    showContent(chapter);
                                } else {
                                    // Chưa mua
                                    showLockedViewAndGoBack();
                                }
                            })
                            .addOnFailureListener(e -> showLockedViewAndGoBack());

                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    finish();
                });
    }

    private void showContent(Chapter chapter) {
        progressBar.setVisibility(View.GONE);
        layoutLockedChapter.setVisibility(View.GONE);
        rvPages.setVisibility(View.VISIBLE);

        tvChapterTitle.setText(chapter.getTitle());
        pageImages.clear();
        List<String> images = chapter.getImg();
        if (images != null) {
            pageImages.addAll(images);
        }
        pageAdapter.notifyDataSetChanged();
        rvPages.scrollToPosition(0);

        if (!viewCountIncremented) {
            db.collection("story").document(storyId)
                    .update("views", FieldValue.increment(1))
                    .addOnFailureListener(e -> Log.w("ChapterDetail", "Lỗi tăng lượt xem", e));
            viewCountIncremented = true;
        }

        addChapterToHistory(chapter);
    }
    
    private void addChapterToHistory(Chapter chapter) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null || currentUser.getEmail() == null) {
            return; 
        }
        String userEmail = currentUser.getEmail();

        db.collection("story").document(storyId).get().addOnSuccessListener(storyDoc -> {
            if (storyDoc.exists()) {
                String storyName = storyDoc.getString("name");
                String coverUrl = storyDoc.getString("coverUrl");

                Map<String, Object> historyData = new HashMap<>();
                historyData.put("storyId", storyId);
                historyData.put("storyName", storyName);
                historyData.put("coverUrl", coverUrl);
                historyData.put("lastReadChapterId", chapter.getId());
                historyData.put("lastReadChapterTitle", chapter.getTitle());
                historyData.put("type", "history");
                historyData.put("timestamp", FieldValue.serverTimestamp());

                db.collection("users").document(userEmail)
                        .collection("library").document(storyId)
                        .set(historyData, SetOptions.merge())
                        .addOnFailureListener(e -> Log.w("ChapterDetail", "Lỗi ghi lịch sử đọc", e));
            }
        });
    }

    private void showLockedViewAndGoBack() {
        Toast.makeText(this, "Bạn cần mua chương này để đọc.", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void loadChapterListForNavigation() {
        db.collection("story").document(storyId).collection("Chapters")
                .orderBy("chapterNumber", Query.Direction.ASCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    chapterList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Chapter chapter = document.toObject(Chapter.class);
                        chapter.setId(document.getId());
                        chapterList.add(chapter);
                    }
                    findCurrentChapterIndex();
                });
    }

    private void findCurrentChapterIndex() {
        for (int i = 0; i < chapterList.size(); i++) {
            if (chapterList.get(i).getId().equals(chapterId)) {
                currentChapterIndex = i;
                break;
            }
        }
        updateNavButtons();
    }

    private void updateNavButtons() {
        btnPrevChapter.setEnabled(currentChapterIndex > 0);
        btnNextChapter.setEnabled(currentChapterIndex < chapterList.size() - 1);
    }

    private void navigateToChapter(int index) {
        if (index < 0 || index >= chapterList.size()) {
            return;
        }
        Chapter targetChapter = chapterList.get(index);
        Intent intent = new Intent(this, ChapterDetail.class);
        intent.putExtra("STORY_ID", storyId);
        intent.putExtra("CHAPTER_ID", targetChapter.getId());
        startActivity(intent);
        finish();
    }

    private void showChapterListDialog() {
        if (chapterList.isEmpty()) return;

        String[] chapterTitles = new String[chapterList.size()];
        for (int i = 0; i < chapterList.size(); i++) {
            chapterTitles[i] = chapterList.get(i).getTitle();
        }

        new AlertDialog.Builder(this)
                .setTitle("Chọn chương")
                .setItems(chapterTitles, (dialog, which) -> navigateToChapter(which))
                .show();
    }

    private static class PageAdapter extends RecyclerView.Adapter<PageAdapter.PageViewHolder> {
        private final List<String> pageUrls;
        private final String readingMode;

        public PageAdapter(List<String> pageUrls, String readingMode) {
            this.pageUrls = pageUrls;
            this.readingMode = readingMode;
        }

        @Override
        public int getItemViewType(int position) {
            return "flip".equals(readingMode) ? R.layout.item_page_flip : R.layout.item_page_scroll;
        }

        @NonNull
        @Override
        public PageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(viewType, parent, false);
            return new PageViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull PageViewHolder holder, int position) {
            String url = pageUrls.get(position);
            Glide.with(holder.imageView.getContext()).load(url).placeholder(R.drawable.mangore).into(holder.imageView);
        }

        @Override
        public int getItemCount() {
            return pageUrls.size();
        }

        static class PageViewHolder extends RecyclerView.ViewHolder {
            ImageView imageView;
            public PageViewHolder(@NonNull View itemView) {
                super(itemView);
                imageView = itemView.findViewById(R.id.iv_page);
            }
        }
    }
}
