
package com.example.quincy.Reader;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.*;

import com.example.quincy.R;
import com.example.quincy.UI.QUINCY.Main.ChapterListActivity;
import com.example.quincy.data.API.*;
import com.example.quincy.data.model.*;
import com.example.quincy.data.supabase.HistoryRepository;
import com.example.quincy.viewmodel.ChapterViewModel;

import java.util.*;

import retrofit2.*;

public class ReaderActivity extends AppCompatActivity {

    private RecyclerView reader;
    private LinearLayoutManager manager;

    private TextView txtChapter, txtPage,
            btnPrevious, btnNext, btnChapterList;

    private View topBar, bottomBar;

    private ApiService api;
    private ChapterViewModel chapterVM;
    private PopupWindow chapterPopup;

    private String currentMangaId, currentChapterId;

    private final Handler progressHandler =
            new Handler(Looper.getMainLooper());

    private boolean restoringProgress = false;
    private boolean savingProgress = false;

    private int pendingPage = -1;
    private int currentPage = 1;

    private int chapterRequestVersion = 0;

    private Runnable saveProgressRunnable =
            this::saveCurrentProgress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reader);

        reader = findViewById(R.id.recyclerReader);

        manager = new LinearLayoutManager(this);
        reader.setLayoutManager(manager);

        txtChapter = findViewById(R.id.txtChapter);
        txtPage = findViewById(R.id.txtPage);

        btnPrevious = findViewById(R.id.btnPrevious);
        btnNext = findViewById(R.id.btnNext);
        btnChapterList = findViewById(R.id.btnChapterList);

        topBar = findViewById(R.id.topBar);
        bottomBar = findViewById(R.id.bottomBar);

        topBar.setVisibility(View.GONE);
        bottomBar.setVisibility(View.GONE);

        api = ApiClient.getClient().create(ApiService.class);

        chapterVM = new ViewModelProvider(this)
                .get(ChapterViewModel.class);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        btnChapterList.setOnClickListener(v -> showChapterPopup());

        reader.addOnScrollListener(
                new RecyclerView.OnScrollListener() {
                    @Override
                    public void onScrolled(
                            @NonNull RecyclerView rv,
                            int dx,
                            int dy
                    ) {
                        updatePage();
                    }
                }
        );

        String id = getIntent().getStringExtra("CHAPTER_ID");

        if (id == null || id.isEmpty()) {
            error();
            finish();
            return;
        }

        loadChapter(id);
    }

    // =====================================
    // LOAD CHAPTER
    // =====================================

    private void loadChapter(String id) {

        restoringProgress = true;

        progressHandler.removeCallbacks(saveProgressRunnable);

        chapterRequestVersion++;
        int requestVersion = chapterRequestVersion;

        api.getChapterDetail(id).enqueue(
                new Callback<ApiResponse<ChapterDetailData>>() {

                    @Override
                    public void onResponse(
                            Call<ApiResponse<ChapterDetailData>> call,
                            Response<ApiResponse<ChapterDetailData>> res
                    ) {

                        if (requestVersion != chapterRequestVersion) {
                            return;
                        }

                        if (!res.isSuccessful()
                                || res.body() == null
                                || !res.body().isSuccess()
                                || res.body().getData() == null) {

                            restoringProgress = false;
                            error();
                            return;
                        }

                        showChapter(res.body().getData());
                    }

                    @Override
                    public void onFailure(
                            Call<ApiResponse<ChapterDetailData>> call,
                            Throwable t
                    ) {

                        if (requestVersion != chapterRequestVersion) {
                            return;
                        }

                        restoringProgress = false;
                        error();
                    }
                }
        );
    }

    // =====================================
    // TAMPIL CHAPTER
    // =====================================

    private void showChapter(ChapterDetailData chapter) {

        if (chapter.getChapter() == null
                || chapter.getChapter().getData() == null) {

            restoringProgress = false;
            error();
            return;
        }

        List<String> pages = chapter.getChapter().getData();

        if (pages.isEmpty()) {
            restoringProgress = false;
            error();
            return;
        }

        currentMangaId = chapter.getMangaId();
        currentChapterId = chapter.getChapterId();

        currentPage = 1;
        pendingPage = -1;

        restoringProgress = true;

        progressHandler.removeCallbacks(saveProgressRunnable);

        reader.setAdapter(
                new ReaderAdapter(
                        pages,
                        chapter,
                        this::toggleBars
                )
        );

        txtChapter.setText("Ch. " + chapter.getChapterNumber());
        txtPage.setText("Memuat posisi terakhir...");

        setButton(btnPrevious, chapter.getPrevChapterId());
        setButton(btnNext, chapter.getNextChapterId());

        final String mangaId = currentMangaId;
        final String chapterId = currentChapterId;

        /*
         * Pastikan baris history tersedia terlebih dahulu.
         * Setelah itu baru ambil posisi halaman tersimpan.
         */
        HistoryRepository.saveHistory(
                this,
                mangaId,
                chapterId,
                String.valueOf(chapter.getChapterNumber()),
                new HistoryRepository.HistoryCallback() {

                    @Override
                    public void onSuccess() {
                        loadSavedPage(pages, mangaId, chapterId);
                    }

                    @Override
                    public void onError(String message) {
                        loadSavedPage(pages, mangaId, chapterId);
                    }
                }
        );
    }

    // =====================================
    // PULIHKAN HALAMAN
    // =====================================

    private void loadSavedPage(
            List<String> pages,
            String mangaId,
            String chapterId
    ) {

        if (isFinishing() || isDestroyed()) return;

        if (!mangaId.equals(currentMangaId)
                || !chapterId.equals(currentChapterId)) {
            return;
        }

        HistoryRepository.getReadingProgress(
                this,
                mangaId,
                chapterId,
                new HistoryRepository.PageCallback() {

                    @Override
                    public void onSuccess(int savedPage) {

                        if (isFinishing() || isDestroyed()) return;

                        if (!chapterId.equals(currentChapterId)) return;

                        int position = Math.max(
                                0,
                                Math.min(savedPage - 1, pages.size() - 1)
                        );

                        currentPage = position + 1;

                        reader.scrollToPosition(position);

                        reader.post(() -> {

                            if (!chapterId.equals(currentChapterId)) {
                                return;
                            }

                            restoringProgress = false;
                            updatePage();
                        });
                    }

                    @Override
                    public void onError(String message) {

                        if (isFinishing() || isDestroyed()) return;

                        if (!chapterId.equals(currentChapterId)) return;

                        currentPage = 1;
                        reader.scrollToPosition(0);

                        reader.post(() -> {

                            restoringProgress = false;
                            updatePage();
                        });
                    }
                }
        );
    }

    // =====================================
    // PREVIOUS DAN NEXT
    // =====================================

    private void setButton(TextView button, String id) {

        boolean active = id != null && !id.isEmpty();

        button.setEnabled(active);
        button.setAlpha(active ? 1f : .4f);

        button.setOnClickListener(null);

        if (active) {
            button.setOnClickListener(v -> {

                saveCurrentProgress();

                progressHandler.removeCallbacks(saveProgressRunnable);

                loadChapter(id);
            });
        }
    }

    // =====================================
    // UPDATE NOMOR HALAMAN
    // =====================================

    private void updatePage() {

        if (reader.getAdapter() == null || restoringProgress) {
            return;
        }

        int position = manager.findFirstVisibleItemPosition();

        if (position == RecyclerView.NO_POSITION) return;

        int page = position + 1;

        currentPage = page;

        txtPage.setText(
                "Halaman\n" + page + "/"
                        + reader.getAdapter().getItemCount()
        );

        progressHandler.removeCallbacks(saveProgressRunnable);

        progressHandler.postDelayed(
                saveProgressRunnable,
                700
        );
    }

    // =====================================
    // SIMPAN POSISI HALAMAN
    // =====================================

    private void saveCurrentProgress() {

        if (restoringProgress) return;

        if (currentMangaId == null
                || currentChapterId == null) {
            return;
        }

        if (reader.getAdapter() == null) return;

        int position = manager.findFirstVisibleItemPosition();

        if (position == RecyclerView.NO_POSITION) return;

        int page = position + 1;

        currentPage = page;

        if (savingProgress) {
            pendingPage = page;
            return;
        }

        sendProgress(page);
    }

    private void sendProgress(int page) {

        if (currentMangaId == null
                || currentChapterId == null) {
            return;
        }

        final String mangaId = currentMangaId;
        final String chapterId = currentChapterId;

        savingProgress = true;

        HistoryRepository.saveReadingProgress(
                this,
                mangaId,
                chapterId,
                page,
                new HistoryRepository.ProgressCallback() {

                    @Override
                    public void onSuccess() {
                        finishProgressSave();
                    }

                    @Override
                    public void onError(String message) {
                        finishProgressSave();
                    }
                }
        );
    }

    private void finishProgressSave() {

        savingProgress = false;

        if (pendingPage != -1) {

            int page = pendingPage;
            pendingPage = -1;

            sendProgress(page);
        }
    }

    // =====================================
    // POPUP DAFTAR CHAPTER
    // =====================================

    private void showChapterPopup() {

        if (currentMangaId == null) return;

        View view = LayoutInflater.from(this)
                .inflate(R.layout.popup_reader_chapter, null);

        RecyclerView rv = view.findViewById(R.id.rvReaderChapter);

        TextView all = view.findViewById(R.id.btnAllChapter);

        rv.setLayoutManager(new LinearLayoutManager(this));

        ReaderChapterAdapter adapter =
                new ReaderChapterAdapter(this::openChapter);

        rv.setAdapter(adapter);

        chapterVM.getChapterList(currentMangaId, 2000, 0)
                .observe(this, chapters -> {

                    if (chapters == null) return;

                    int index = -1;

                    for (int i = 0; i < chapters.size(); i++) {

                        if (currentChapterId.equals(
                                chapters.get(i).getChapterId())) {

                            index = i;
                            break;
                        }
                    }

                    if (index < 0) return;

                    adapter.setChapterList(
                            new ArrayList<>(
                                    chapters.subList(
                                            index,
                                            Math.min(index + 5, chapters.size())
                                    )
                            )
                    );
                });

        all.setOnClickListener(v -> {

            closePopup();

            Intent intent = new Intent(
                    this,
                    ChapterListActivity.class
            );

            intent.putExtra("MANGA_ID", currentMangaId);

            startActivity(intent);
        });

        chapterPopup = new PopupWindow(
                view,
                getResources().getDisplayMetrics().widthPixels - dp(24),
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true
        );

        chapterPopup.setBackgroundDrawable(
                new ColorDrawable(Color.TRANSPARENT)
        );

        chapterPopup.setOutsideTouchable(true);
        chapterPopup.setElevation(dp(8));

        chapterPopup.showAtLocation(
                reader,
                Gravity.TOP | Gravity.CENTER_HORIZONTAL,
                0,
                dp(52)
        );
    }

    // =====================================
    // PINDAH CHAPTER DARI POPUP
    // =====================================

    private void openChapter(
            ChapterResponse.ChapterModel chapter
    ) {

        if (chapter == null
                || chapter.getChapterId() == null) {
            return;
        }

        saveCurrentProgress();

        progressHandler.removeCallbacks(saveProgressRunnable);

        closePopup();

        loadChapter(chapter.getChapterId());
    }

    // =====================================
    // TUTUP POPUP
    // =====================================

    private void closePopup() {

        if (chapterPopup != null && chapterPopup.isShowing()) {
            chapterPopup.dismiss();
        }
    }

    // =====================================
    // TOOLBAR
    // =====================================

    private void toggleBars() {

        boolean show = topBar.getVisibility() != View.VISIBLE;

        showBar(topBar, show);
        showBar(bottomBar, show);
    }

    private void showBar(View view, boolean show) {

        view.animate().cancel();

        if (show) {
            view.setVisibility(View.VISIBLE);
            view.setAlpha(0);
        }

        view.animate()
                .alpha(show ? 1 : 0)
                .setDuration(200)
                .withEndAction(() -> {
                    if (!show) {
                        view.setVisibility(View.GONE);
                    }
                })
                .start();
    }

    // =====================================
    // LIFECYCLE
    // =====================================

    @Override
    protected void onPause() {

        progressHandler.removeCallbacks(saveProgressRunnable);

        saveCurrentProgress();

        super.onPause();
    }

    @Override
    protected void onDestroy() {

        progressHandler.removeCallbacks(saveProgressRunnable);

        closePopup();

        super.onDestroy();
    }

    // =====================================
    // UTILITAS
    // =====================================

    private int dp(int value) {
        return Math.round(
                value * getResources().getDisplayMetrics().density
        );
    }

    private void error() {
        Toast.makeText(
                this,
                "Gagal memuat chapter",
                Toast.LENGTH_SHORT
        ).show();
    }
}
