
package com.example.quincy.UI.QUINCY.Main;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.quincy.R;
import com.example.quincy.Reader.ReaderActivity;
import com.example.quincy.UI.QUINCY.Adapter.ChapterAdapter;
import com.example.quincy.data.model.ChapterResponse;
import com.example.quincy.data.model.MangaModel;
import com.example.quincy.data.supabase.HistoryRepository;
import com.example.quincy.viewmodel.ChapterViewModel;
import com.example.quincy.viewmodel.MangaViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ChapterListActivity extends AppCompatActivity {

    private static final int LIMIT = 10;

    private MangaViewModel mangaVM;
    private ChapterViewModel chapterVM;
    private ChapterAdapter adapter;

    private final List<ChapterResponse.ChapterModel> all =
            new ArrayList<>();

    private String currentMangaId;

    private int shown = 0;
    private boolean loading = false;
    private boolean searching = false;

    @Override
    protected void onCreate(@Nullable Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_chapter_list);

        currentMangaId = getIntent().getStringExtra("MANGA_ID");

        if (currentMangaId == null || currentMangaId.isEmpty()) {
            Toast.makeText(
                    this,
                    "Manga ID tidak ditemukan",
                    Toast.LENGTH_SHORT
            ).show();
            finish();
            return;
        }

        mangaVM = new ViewModelProvider(this)
                .get(MangaViewModel.class);

        chapterVM = new ViewModelProvider(this)
                .get(ChapterViewModel.class);

        setupChapterList();
        loadManga(currentMangaId);
        loadChapters(currentMangaId);
    }

    private void setupChapterList() {

        RecyclerView rv = findViewById(R.id.rvChapter);
        rv.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ChapterAdapter(this::openChapter, true);
        rv.setAdapter(adapter);

        EditText search = findViewById(R.id.etSearchChapter);
        ImageView clear = findViewById(R.id.btnClearChapter);

        clear.setVisibility(View.GONE);

        search.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after
            ) {}

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count
            ) {
                String keyword = s.toString().trim();

                if (keyword.isEmpty()) {
                    searching = false;
                    adapter.clearSearch();

                    int end = Math.min(shown, all.size());

                    adapter.setChapterList(
                            new ArrayList<>(all.subList(0, end))
                    );

                    adapter.setHasMore(shown < all.size());
                    clear.setVisibility(View.GONE);
                    return;
                }

                searching = true;
                clear.setVisibility(View.VISIBLE);

                List<ChapterResponse.ChapterModel> result =
                        new ArrayList<>();

                for (ChapterResponse.ChapterModel chapter : all) {

                    String number = chapter.getChapterNumberText();

                    if (number != null && number.equals(keyword)) {
                        result.add(chapter);
                    }
                }

                adapter.setSearchList(result);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        clear.setOnClickListener(v -> search.setText(""));

        findViewById(R.id.btnBack)
                .setOnClickListener(v -> finish());

        NestedScrollView scroll =
                findViewById(R.id.chapterScrollView);

        scroll.setOnScrollChangeListener(
                (NestedScrollView v, int x, int y, int ox, int oy) -> {

                    if (y > oy
                            && !loading
                            && !searching
                            && y + v.getHeight()
                            >= v.getChildAt(0).getHeight() - 300) {

                        showNext();
                    }
                }
        );
    }

    // Detail manga
    private void loadManga(String id) {

        mangaVM.getMangaDetail(id).observe(this, manga -> {

            if (manga == null) return;

            ImageView cover = findViewById(R.id.imgCover);
            TextView title = findViewById(R.id.txtTitle);
            TextView rating = findViewById(R.id.txtRating);
            TextView status = findViewById(R.id.txtStatus);
            TextView author = findViewById(R.id.txtAuthor);
            TextView artist = findViewById(R.id.txtArtist);

            String coverUrl = manga.getCoverPortraitUrl();

            if (coverUrl == null || coverUrl.trim().isEmpty()) {
                coverUrl = manga.getCoverImageUrl();
            }

            Glide.with(this)
                    .load(coverUrl)
                    .into(cover);

            title.setText(
                    manga.getTitle() == null ? "" : manga.getTitle()
            );

            Double score = manga.getDisplayRating();

            rating.setText(
                    score == null
                            ? "N/A"
                            : String.format(Locale.US, "%.1f", score)
            );

            status.setText(formatStatus(manga.getStatus()));

            Map<String, List<MangaModel.TaxonomyItem>> tax =
                    manga.getTaxonomy();

            if (tax == null) return;

            setTaxonomy(author, "Author: ", tax.get("Author"));
            setTaxonomy(artist, "Artist: ", tax.get("Artist"));
        });
    }

    private void setTaxonomy(
            TextView view,
            String prefix,
            List<MangaModel.TaxonomyItem> list
    ) {
        if (list == null || list.isEmpty()) {
            view.setText("");
            return;
        }

        StringBuilder text = new StringBuilder(prefix);

        for (MangaModel.TaxonomyItem item : list) {

            if (item == null || item.getName() == null) continue;

            if (text.length() > prefix.length()) {
                text.append(", ");
            }

            text.append(item.getName());
        }

        view.setText(text);
    }

    private String formatStatus(String status) {

        if (status == null) return "";

        if ("1".equals(status)) return "Ongoing";
        if ("2".equals(status)) return "Completed";

        return status;
    }

    // Load semua chapter
    private void loadChapters(String id) {

        chapterVM.getChapterList(id, 2000, 0)
                .observe(this, chapters -> {

                    if (chapters == null || chapters.isEmpty()) {
                        adapter.setHasMore(false);
                        return;
                    }

                    all.clear();
                    all.addAll(chapters);

                    shown = 0;
                    showNext();
                });
    }

    // Tambah 10 chapter
    private void showNext() {

        if (loading || shown >= all.size()) {
            adapter.setHasMore(false);
            return;
        }

        loading = true;

        int next = Math.min(shown + LIMIT, all.size());

        List<ChapterResponse.ChapterModel> list =
                new ArrayList<>(all.subList(shown, next));

        if (shown == 0) {
            adapter.setChapterList(list);
        } else {
            adapter.addChapterList(list);
        }

        shown = next;
        loading = false;

        adapter.setHasMore(shown < all.size());
    }

    // Buka reader dan simpan history
    private void openChapter(
            ChapterResponse.ChapterModel chapter
    ) {

        if (chapter == null
                || chapter.getChapterId() == null
                || chapter.getChapterId().isEmpty()) {
            return;
        }

        String chapterId = chapter.getChapterId();
        String chapterNumber = chapter.getChapterNumberText();

        HistoryRepository.saveHistory(
                this,
                currentMangaId,
                chapterId,
                chapterNumber,
                new HistoryRepository.HistoryCallback() {

                    @Override
                    public void onSuccess() {
                        // History berhasil disimpan
                    }

                    @Override
                    public void onError(String message) {
                        Toast.makeText(
                                ChapterListActivity.this,
                                "History gagal disimpan: " + message,
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );

        Intent intent = new Intent(
                this,
                ReaderActivity.class
        );

        intent.putExtra("CHAPTER_ID", chapterId);
        intent.putExtra("MANGA_ID", currentMangaId);

        startActivity(intent);
    }
}
