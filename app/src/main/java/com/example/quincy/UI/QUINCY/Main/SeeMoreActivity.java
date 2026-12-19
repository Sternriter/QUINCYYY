package com.example.quincy.UI.QUINCY.Main;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quincy.R;
import com.example.quincy.UI.QUINCY.Adapter.MangaAdapter;
import com.example.quincy.data.model.MangaModel;
import com.example.quincy.data.model.MangaPage;
import com.example.quincy.viewmodel.MangaViewModel;

import java.util.ArrayList;
import java.util.List;

public class SeeMoreActivity extends AppCompatActivity {

    private static final int PAGE_SIZE = 20;
    private static final int MAX_MANGA = 200;

    private RecyclerView rvSeeMoreGrid;
    private TextView tvToolbarTitle;
    private ImageView btnBack;

    private MangaViewModel mangaViewModel;
    private MangaAdapter mangaAdapter;
    private GridLayoutManager gridLayoutManager;

    private int offset = 0;

    private boolean isLoading = false;
    private boolean isLastPage = false;
    private boolean isPopular = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_see_more);

        initView();
        setupViewModel();
        setupRecyclerView();
        setupToolbar();
        setupInfiniteScroll();

        // load data pertama
        loadNextPage();
    }

    private void initView() {

        rvSeeMoreGrid = findViewById(R.id.rvSeeMoreGrid);
        tvToolbarTitle = findViewById(R.id.tvToolbarTitle);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupViewModel() {

        mangaViewModel =
                new ViewModelProvider(this)
                        .get(MangaViewModel.class);
    }

    private void setupRecyclerView() {

        gridLayoutManager =
                new GridLayoutManager(this, 3);

        int spacing = (int) (8 * getResources().getDisplayMetrics().density);

        rvSeeMoreGrid.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(
                    android.graphics.Rect outRect,
                    View view,
                    RecyclerView parent,
                    RecyclerView.State state
            ) {
                outRect.set(spacing, spacing, spacing, spacing);
            }
        });

        rvSeeMoreGrid.setLayoutManager(
                gridLayoutManager
        );

        mangaAdapter =
                new MangaAdapter(
                        new ArrayList<>(),
                        this::openMangaDetail
                );

        rvSeeMoreGrid.setAdapter(
                mangaAdapter
        );
    }

    private void setupToolbar() {

        if (btnBack != null) {
            btnBack.setOnClickListener(
                    v -> finish()
            );
        }

        String title =
                getIntent().getStringExtra("TITLE");

        if (title != null && !title.isEmpty()) {

            if (tvToolbarTitle != null) {
                tvToolbarTitle.setVisibility(
                        View.VISIBLE
                );

                tvToolbarTitle.setText(title);
            }

            isPopular =
                    title.toLowerCase()
                            .contains("popular");

        } else {

            if (tvToolbarTitle != null) {
                tvToolbarTitle.setVisibility(
                        View.GONE
                );
            }
        }
    }

    // load 20 manga
    private void loadNextPage() {

        if (isLoading
                || isLastPage
                || mangaAdapter.getItemCount() >= MAX_MANGA) {
            return;
        }

        isLoading = true;

        //  20
        int limit = Math.min(
                PAGE_SIZE,
                MAX_MANGA - mangaAdapter.getItemCount()
        );

        // popular
        if (isPopular) {

            LiveData<List<MangaModel>> popularLiveData =
                    mangaViewModel.getPopularMangaList(
                            limit,
                            offset
                    );

            popularLiveData.observe(
                    this,
                    new Observer<List<MangaModel>>() {

                        @Override
                        public void onChanged(
                                List<MangaModel> list
                        ) {

                            popularLiveData.removeObserver(
                                    this
                            );

                            isLoading = false;

                            if (list == null
                                    || list.isEmpty()) {

                                isLastPage = true;
                                return;
                            }

                            int beforeCount =
                                    mangaAdapter.getItemCount();

                            mangaAdapter.addMangaList(
                                    list
                            );

                            int afterCount =
                                    mangaAdapter.getItemCount();

                            if (afterCount <= beforeCount) {
                                isLastPage = true;
                                return;
                            }

                            offset += list.size();

                            if (afterCount >= MAX_MANGA
                                    || list.size() < PAGE_SIZE) {
                                isLastPage = true;
                            }
                        }
                    }
            );

            return;
        }

        // latest pakai offset
        LiveData<MangaPage> pageLiveData =
                mangaViewModel.getLatestMangaPage(
                        limit,
                        offset
                );

        pageLiveData.observe(
                this,
                new Observer<MangaPage>() {

                    @Override
                    public void onChanged(
                            MangaPage page
                    ) {

                        pageLiveData.removeObserver(
                                this
                        );

                        isLoading = false;

                        if (page == null
                                || page.getData() == null
                                || page.getData().isEmpty()) {

                            isLastPage = true;
                            return;
                        }

                        List<MangaModel> data =
                                page.getData();

                        int beforeCount =
                                mangaAdapter.getItemCount();

                        mangaAdapter.addMangaList(
                                data
                        );

                        int afterCount =
                                mangaAdapter.getItemCount();

                        // kalau data sama, stop
                        if (afterCount <= beforeCount) {
                            isLastPage = true;
                            return;
                        }

                        offset += data.size();

                        // stop  200
                        if (afterCount >= MAX_MANGA) {
                            isLastPage = true;
                            return;
                        }

                        // ngecek masih ada data
                        isLastPage =
                                !page.hasNext();
                    }
                }
        );
    }

    // cek scroll bawah
    private void setupInfiniteScroll() {

        rvSeeMoreGrid.addOnScrollListener(
                new RecyclerView.OnScrollListener() {

                    @Override
                    public void onScrolled(
                            RecyclerView recyclerView,
                            int dx,
                            int dy
                    ) {

                        super.onScrolled(
                                recyclerView,
                                dx,
                                dy
                        );

                        if (dy <= 0
                                || isLoading
                                || isLastPage) {
                            return;
                        }

                        int totalItemCount =
                                gridLayoutManager
                                        .getItemCount();

                        int lastVisibleItem =
                                gridLayoutManager
                                        .findLastVisibleItemPosition();

                        // load 20 berikutnya
                        if (lastVisibleItem >= totalItemCount - 6) {
                            loadNextPage();
                        }
                    }
                }
        );
    }

    // buka detail manga
    private void openMangaDetail(
            MangaModel manga
    ) {

        if (manga == null
                || manga.getMangaId() == null
                || manga.getMangaId().trim().isEmpty()) {
            return;
        }

        Intent intent =
                new Intent(
                        this,
                        MangaDetailActivity.class
                );

        intent.putExtra(
                "MANGA_ID",
                manga.getMangaId()
        );

        startActivity(intent);
    }
}
