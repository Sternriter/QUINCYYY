package com.example.quincy.UI.QUINCY.Home;

import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.*;

import com.example.quincy.R;
import com.example.quincy.UI.QUINCY.Adapter.MangaAdapter;
import com.example.quincy.UI.QUINCY.Main.MangaDetailActivity;
import com.example.quincy.UI.QUINCY.Main.SeeMoreActivity;
import com.example.quincy.data.model.MangaModel;
import com.example.quincy.viewmodel.MangaViewModel;

import java.util.List;
import java.util.Locale;

public class FragmentHome extends Fragment {

    private RecyclerView latest, popular;
    private MangaViewModel mangaVM;
    private FeaturedBanner banner;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        latest = view.findViewById(R.id.rvLatestManga);
        popular = view.findViewById(R.id.rvMostPopular);

        latest.setLayoutManager(new LinearLayoutManager(
                requireContext(), LinearLayoutManager.HORIZONTAL, false));
        popular.setLayoutManager(new LinearLayoutManager(
                requireContext(), LinearLayoutManager.HORIZONTAL, false));

        mangaVM = new ViewModelProvider(this).get(MangaViewModel.class);
        banner = new FeaturedBanner(requireContext(), view);

        loadLatest();
        loadPopular();
        setupSeeMore(view);
    }

    // load latest
    private void loadLatest() {
        mangaVM.getLatestMangaList(10, 0).observe(getViewLifecycleOwner(), list -> {
            if (list == null || list.isEmpty()) return;

            banner.bind(list.get(0));

            MangaAdapter adapter = new MangaAdapter(list, this::openDetail);
            latest.setAdapter(adapter);
            loadRatings(list, adapter);
        });
    }

    // load popular
    private void loadPopular() {
        mangaVM.getPopularMangaList(10, 0).observe(getViewLifecycleOwner(), list -> {
            if (list == null || list.isEmpty()) return;

            MangaAdapter adapter = new MangaAdapter(list, this::openDetail);
            popular.setAdapter(adapter);
            loadRatings(list, adapter);
        });
    }

    // set rating
    private void loadRatings(List<MangaModel> list, MangaAdapter adapter) {
        if (list == null || adapter == null) return;

        for (MangaModel manga : list) {
            if (manga == null || manga.getMangaId() == null ||
                    manga.getMangaId().trim().isEmpty()) continue;

            Double rating = manga.getWeightedScore();
            if (rating == null || rating == 0.0)
                rating = manga.getUserRate();

            if (rating != null && rating > 0)
                adapter.setRatingForManga(
                        manga.getMangaId(),
                        String.format(Locale.US, "%.1f", rating)
                );
        }
    }

    // tombol see more
    private void setupSeeMore(View view) {
        View latestBtn = view.findViewById(R.id.tvSeeMoreLatest);
        View popularBtn = view.findViewById(R.id.tvSeeMorePopular);

        if (latestBtn != null)
            latestBtn.setOnClickListener(v -> openSeeMore("Latest"));

        if (popularBtn != null)
            popularBtn.setOnClickListener(v -> openSeeMore("Most Popular"));
    }

    // buka see more
    private void openSeeMore(String title) {
        Intent intent = new Intent(requireContext(), SeeMoreActivity.class);
        intent.putExtra("TITLE", title);
        startActivity(intent);
    }

    // buka detail
    private void openDetail(MangaModel manga) {
        if (manga == null || manga.getMangaId() == null ||
                manga.getMangaId().trim().isEmpty()) return;

        Intent intent = new Intent(requireContext(), MangaDetailActivity.class);
        intent.putExtra("MANGA_ID", manga.getMangaId());
        startActivity(intent);
    }
}