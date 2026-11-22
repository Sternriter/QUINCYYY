package com.example.quincy.UI.QUINCY.Search;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.quincy.R;
import com.example.quincy.data.model.TagModel;
import com.example.quincy.viewmodel.MangaViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

public class SearchGenreFragment extends Fragment {

    private MangaViewModel viewModel;

    private ChipGroup chipGroupGenre;
    private ProgressBar progressGenre;
    private View layoutRetry;

    public SearchGenreFragment() {
        super(R.layout.fragment_search_genre);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity())
                .get(MangaViewModel.class);

        chipGroupGenre =
                view.findViewById(R.id.chipGroupGenre);

        progressGenre =
                view.findViewById(R.id.progressGenre);

        layoutRetry =
                view.findViewById(R.id.layoutRetry);

        // tombol kembali
        view.findViewById(R.id.btnBack)
                .setOnClickListener(v ->
                        requireActivity()
                                .getSupportFragmentManager()
                                .popBackStack()
                );

        // tombol search
        view.findViewById(R.id.btnSearchGenre)
                .setOnClickListener(v -> {

                    saveFilters();

                    requireActivity()
                            .getSupportFragmentManager()
                            .popBackStack();
                });

        // retry genre
        view.findViewById(R.id.btnRetryGenre)
                .setOnClickListener(v -> {

                    showLoading();
                    viewModel.reloadGenres();
                });

        showLoading();

        // load genre
        viewModel.getGenres()
                .observe(
                        getViewLifecycleOwner(),
                        genres -> {

                            progressGenre.setVisibility(
                                    View.GONE
                            );

                            if (genres == null
                                    || genres.isEmpty()) {

                                chipGroupGenre.setVisibility(
                                        View.GONE
                                );

                                layoutRetry.setVisibility(
                                        View.VISIBLE
                                );

                                return;
                            }

                            layoutRetry.setVisibility(
                                    View.GONE
                            );

                            chipGroupGenre.setVisibility(
                                    View.VISIBLE
                            );

                            buildGenreChips(genres);
                        }
                );
    }

    // loading
    private void showLoading() {

        progressGenre.setVisibility(
                View.VISIBLE
        );

        layoutRetry.setVisibility(
                View.GONE
        );
    }

    // buat chip genre
    private void buildGenreChips(
            List<TagModel> genres) {

        chipGroupGenre.removeAllViews();

        List<String> selected =
                viewModel.getSelectedGenreIds();

        for (TagModel genre : genres) {

            if (genre == null)
                continue;

            Chip chip =
                    (Chip) getLayoutInflater()
                            .inflate(
                                    R.layout.chip_genre,
                                    chipGroupGenre,
                                    false
                            );

            chip.setId(
                    View.generateViewId()
            );

            chip.setText(
                    genre.getName()
            );

            chip.setTag(
                    genre.getId()
            );

            chip.setChecked(
                    selected.contains(
                            genre.getId()
                    )
            );

            chipGroupGenre.addView(chip);
        }
    }

    // simpan genre
    private void saveFilters() {

        List<String> genres =
                new ArrayList<>();

        for (int i = 0;
             i < chipGroupGenre.getChildCount();
             i++) {

            Chip chip =
                    (Chip) chipGroupGenre
                            .getChildAt(i);

            if (!chip.isChecked())
                continue;

            String genre =
                    (String) chip.getTag();

            if (genre != null) {
                genres.add(genre);
            }
        }

        viewModel.setSelectedGenreIds(
                genres
        );
    }
}