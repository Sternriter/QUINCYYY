package com.example.quincy.Reader;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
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
import com.example.quincy.viewmodel.ChapterViewModel;

import java.util.*;

import retrofit2.*;

public class ReaderActivity extends AppCompatActivity {

    private RecyclerView reader;
    private LinearLayoutManager manager;
    private TextView txtChapter, txtPage, btnPrevious, btnNext, btnChapterList;
    private View topBar, bottomBar;
    private ApiService api;
    private ChapterViewModel chapterVM;
    private PopupWindow chapterPopup;
    private String currentMangaId, currentChapterId;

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
        chapterVM = new ViewModelProvider(this).get(ChapterViewModel.class);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnChapterList.setOnClickListener(v -> showChapterPopup());

        reader.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                updatePage();
            }
        });

        String id = getIntent().getStringExtra("CHAPTER_ID");
        if (id == null || id.isEmpty()) {
            error();
            finish();
            return;
        }

        loadChapter(id);
    }

    // ambil chapter
    private void loadChapter(String id) {
        api.getChapterDetail(id).enqueue(new Callback<ApiResponse<ChapterDetailData>>() {
            @Override
            public void onResponse(Call<ApiResponse<ChapterDetailData>> call,
                                   Response<ApiResponse<ChapterDetailData>> res) {
                if (!res.isSuccessful() || res.body() == null ||
                        !res.body().isSuccess() || res.body().getData() == null) {
                    error();
                    return;
                }
                showChapter(res.body().getData());
            }

            @Override
            public void onFailure(Call<ApiResponse<ChapterDetailData>> call, Throwable t) {
                error();
            }
        });
    }

    // tampilkan chapter
    private void showChapter(ChapterDetailData chapter) {
        List<String> pages = chapter.getChapter().getData();

        currentMangaId = chapter.getMangaId();
        currentChapterId = chapter.getChapterId();

        reader.setAdapter(new ReaderAdapter(pages, chapter, this::toggleBars));
        reader.scrollToPosition(0);

        txtChapter.setText("Ch. " + chapter.getChapterNumber());
        txtPage.setText("Halaman\n1/" + pages.size());

        setButton(btnPrevious, chapter.getPrevChapterId());
        setButton(btnNext, chapter.getNextChapterId());
    }

    // tombol prev next
    private void setButton(TextView button, String id) {
        boolean active = id != null && !id.isEmpty();

        button.setEnabled(active);
        button.setAlpha(active ? 1f : .4f);

        if (active) button.setOnClickListener(v -> loadChapter(id));
    }

    // update halaman
    private void updatePage() {
        if (reader.getAdapter() == null) return;

        int page = manager.findFirstVisibleItemPosition();
        txtPage.setText("Halaman\n" + (page + 1) + "/" +
                reader.getAdapter().getItemCount());
    }

    // popup chapter
    private void showChapterPopup() {
        View view = LayoutInflater.from(this)
                .inflate(R.layout.popup_reader_chapter, null);

        RecyclerView rv = view.findViewById(R.id.rvReaderChapter);
        TextView all = view.findViewById(R.id.btnAllChapter);

        rv.setLayoutManager(new LinearLayoutManager(this));

        ReaderChapterAdapter adapter =
                new ReaderChapterAdapter(this::openChapter);
        rv.setAdapter(adapter);

        // ambil chapter
        chapterVM.getChapterList(currentMangaId, 2000, 0)
                .observe(this, chapters -> {
                    if (chapters == null) return;

                    int index = -1;
                    for (int i = 0; i < chapters.size(); i++) {
                        if (currentChapterId.equals(chapters.get(i).getChapterId())) {
                            index = i;
                            break;
                        }
                    }

                    if (index < 0) return;

                    adapter.setChapterList(new ArrayList<>(
                            chapters.subList(index,
                                    Math.min(index + 5, chapters.size()))
                    ));
                });

        // lihat semua
        all.setOnClickListener(v -> {
            closePopup();
            Intent intent = new Intent(this, ChapterListActivity.class);
            intent.putExtra("MANGA_ID", currentMangaId);
            startActivity(intent);
        });

        chapterPopup = new PopupWindow(
                view,
                getResources().getDisplayMetrics().widthPixels - dp(24),
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true
        );

        chapterPopup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        chapterPopup.setOutsideTouchable(true);
        chapterPopup.setElevation(dp(8));
        chapterPopup.showAtLocation(
                reader,
                Gravity.TOP | Gravity.CENTER_HORIZONTAL,
                0,
                dp(52)
        );
    }

    // klik chapter popup
    private void openChapter(ChapterResponse.ChapterModel chapter) {
        if (chapter == null) return;

        closePopup();
        currentChapterId = chapter.getChapterId();
        loadChapter(currentChapterId);
    }

    // tutup popup
    private void closePopup() {
        if (chapterPopup != null && chapterPopup.isShowing())
            chapterPopup.dismiss();
    }

    // tampil/sembunyikan bar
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
                    if (!show) view.setVisibility(View.GONE);
                })
                .start();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void error() {
        Toast.makeText(this, "Gagal memuat chapter", Toast.LENGTH_SHORT).show();
    }
}