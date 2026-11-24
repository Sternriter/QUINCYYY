
package com.example.quincy.UI.QUINCY.Main;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quincy.R;
import com.example.quincy.Reader.ReaderActivity;
import com.example.quincy.UI.QUINCY.Adapter.ChapterAdapter;
import com.example.quincy.UI.QUINCY.Main.Detail.MangaDetailUi;
import com.example.quincy.data.model.ChapterResponse;
import com.example.quincy.data.supabase.FavoriteRepository;
import com.example.quincy.viewmodel.ChapterViewModel;
import com.example.quincy.viewmodel.MangaViewModel;

import java.util.ArrayList;
import java.util.List;

public class MangaDetailActivity extends AppCompatActivity {

    private static final int DETAIL_CHAPTER_LIMIT = 30;

    private MangaViewModel mangaViewModel;
    private ChapterViewModel chapterViewModel;
    private MangaDetailUi detailUi;
    private ChapterAdapter chapterAdapter;

    private TextView tvSeeMoreChapter;
    private ImageView favoriteButton;

    private String mangaId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manga_detail);

        initView();

        if (isFinishing()) return;

        setupViewModel();
        setupDetailUi();
        setupFavoriteButton();
        setupChapterList();
        setupSeeMore();
        loadData();
    }

    private void initView() {

        mangaId = getIntent().getStringExtra("MANGA_ID");

        if (mangaId == null || mangaId.trim().isEmpty()) {
            Toast.makeText(
                    this,
                    "Manga ID tidak ditemukan",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        ImageView poster = findViewById(R.id.ivMangaPoster);
        ImageView back = findViewById(R.id.btnBack);
        favoriteButton = findViewById(R.id.btnFavorite);
        ImageView arrow = findViewById(R.id.ivArrow);

        TextView title = findViewById(R.id.tvMangaTitle);
        TextView rating = findViewById(R.id.tvRating);
        TextView status = findViewById(R.id.tvStatus);
        TextView author = findViewById(R.id.tvAuthor);
        TextView artist = findViewById(R.id.tvArtist);
        TextView synopsis = findViewById(R.id.tvSynopsis);

        LinearLayout genres = findViewById(R.id.genreContainer);
        CardView floating = findViewById(R.id.btnFloatingAction);

        tvSeeMoreChapter = findViewById(R.id.tvSeeMoreChapter);

        if (favoriteButton == null) {
            Toast.makeText(
                    this,
                    "Tombol Favorit belum tersedia di XML",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        detailUi = new MangaDetailUi(
                this,
                poster,
                back,
                favoriteButton,
                arrow,
                title,
                rating,
                status,
                author,
                artist,
                synopsis,
                genres,
                floating
        );
    }

    private void setupViewModel() {
        mangaViewModel =
                new ViewModelProvider(this).get(MangaViewModel.class);

        chapterViewModel =
                new ViewModelProvider(this).get(ChapterViewModel.class);
    }

    private void setupDetailUi() {
        detailUi.setupButtons(
                this::finish,
                this::addToFavorite
        );
    }

    // Tampilkan dan aktifkan tombol Favorit
    private void setupFavoriteButton() {

        if (favoriteButton == null) return;

        favoriteButton.setVisibility(View.VISIBLE);
        favoriteButton.setClickable(true);
        favoriteButton.setFocusable(true);

        favoriteButton.setImageResource(R.drawable.ic_favorite);
        favoriteButton.setContentDescription("Tambahkan ke Favorit");

        favoriteButton.setOnClickListener(v -> addToFavorite());
    }

    // Simpan manga ke Supabase
    private void addToFavorite() {

        if (mangaId == null || mangaId.trim().isEmpty()) {
            Toast.makeText(
                    this,
                    "Manga ID tidak ditemukan",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        favoriteButton.setEnabled(false);

        FavoriteRepository.addFavorite(
                this,
                mangaId,
                new FavoriteRepository.FavoriteCallback() {

                    @Override
                    public void onSuccess() {

                        favoriteButton.setEnabled(true);

                        favoriteButton.setImageResource(R.drawable.ic_favorite);

                        favoriteButton.setContentDescription(
                                "Sudah ditambahkan ke Favorit"
                        );

                        Toast.makeText(
                                MangaDetailActivity.this,
                                "Berhasil ditambahkan ke Favorit!",
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                    @Override
                    public void onError(String message) {

                        favoriteButton.setEnabled(true);

                        new AlertDialog.Builder(
                                MangaDetailActivity.this
                        )
                                .setTitle("Gagal Menambahkan Favorit")
                                .setMessage(message)
                                .setPositiveButton("OK", null)
                                .show();
                    }
                }
        );
    }

    private void setupChapterList() {

        RecyclerView recycler = findViewById(R.id.chapterList);

        recycler.setLayoutManager(
                new LinearLayoutManager(this)
        );

        chapterAdapter = new ChapterAdapter(
                this::onChapterClick,
                false
        );

        recycler.setAdapter(chapterAdapter);
    }

    private void setupSeeMore() {

        tvSeeMoreChapter.setOnClickListener(v -> {

            Intent intent = new Intent(
                    this,
                    ChapterListActivity.class
            );

            intent.putExtra("MANGA_ID", mangaId);
            startActivity(intent);
        });
    }

    private void loadData() {
        loadMangaDetail();
        loadChapters();
    }

    private void loadMangaDetail() {

        mangaViewModel.getMangaDetail(mangaId).observe(this, manga -> {

            if (manga != null) {
                detailUi.bindManga(manga);
            } else {
                Toast.makeText(
                        this,
                        "Gagal memuat manga",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void loadChapters() {

        chapterViewModel.getChapterList(mangaId, 2000, 0)
                .observe(this, chapters -> {

                    if (chapters == null || chapters.isEmpty()) {
                        chapterAdapter.setChapterList(new ArrayList<>());
                        tvSeeMoreChapter.setVisibility(View.GONE);
                        return;
                    }

                    int count = Math.min(
                            DETAIL_CHAPTER_LIMIT,
                            chapters.size()
                    );

                    List<ChapterResponse.ChapterModel> latest =
                            new ArrayList<>(
                                    chapters.subList(0, count)
                            );

                    chapterAdapter.setChapterList(latest);

                    tvSeeMoreChapter.setVisibility(
                            chapters.size() > DETAIL_CHAPTER_LIMIT
                                    ? View.VISIBLE
                                    : View.GONE
                    );
                });
    }

    private void onChapterClick(
            ChapterResponse.ChapterModel chapter
    ) {

        if (chapter == null) return;

        String chapterId = chapter.getChapterId();

        if (chapterId == null || chapterId.isEmpty()) {
            Toast.makeText(
                    this,
                    "Chapter tidak ditemukan",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Intent intent = new Intent(
                this,
                ReaderActivity.class
        );

        intent.putExtra("CHAPTER_ID", chapterId);
        startActivity(intent);
    }
}
