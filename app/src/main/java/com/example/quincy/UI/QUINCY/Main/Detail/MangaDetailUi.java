package com.example.quincy.UI.QUINCY.Main.Detail;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import com.bumptech.glide.Glide;

import com.example.quincy.R;
import com.example.quincy.data.model.MangaModel;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MangaDetailUi {

    private final Context context;

    private final ImageView ivMangaPoster;
    private final ImageView btnBack;
    private final ImageView btnFavorite;
    private final ImageView ivArrow;

    private final TextView tvMangaTitle;
    private final TextView tvRating;
    private final TextView tvStatus;
    private final TextView tvAuthor;
    private final TextView tvArtist;
    private final TextView tvSynopsis;

    private final LinearLayout genreContainer;
    private final CardView btnFloatingAction;

    private boolean synopsisExpanded = false;

    public MangaDetailUi(
            Context context,
            ImageView ivMangaPoster,
            ImageView btnBack,
            ImageView btnFavorite,
            ImageView ivArrow,
            TextView tvMangaTitle,
            TextView tvRating,
            TextView tvStatus,
            TextView tvAuthor,
            TextView tvArtist,
            TextView tvSynopsis,
            LinearLayout genreContainer,
            CardView btnFloatingAction
    ) {
        this.context = context;
        this.ivMangaPoster = ivMangaPoster;
        this.btnBack = btnBack;
        this.btnFavorite = btnFavorite;
        this.ivArrow = ivArrow;
        this.tvMangaTitle = tvMangaTitle;
        this.tvRating = tvRating;
        this.tvStatus = tvStatus;
        this.tvAuthor = tvAuthor;
        this.tvArtist = tvArtist;
        this.tvSynopsis = tvSynopsis;
        this.genreContainer = genreContainer;
        this.btnFloatingAction = btnFloatingAction;
    }

    public void setupButtons(Runnable onBack, Runnable onFavorite) {

        if (btnBack != null)
            btnBack.setOnClickListener(v -> onBack.run());

        if (btnFavorite != null)
            btnFavorite.setOnClickListener(v -> onFavorite.run());

        if (btnFloatingAction != null)
            btnFloatingAction.setOnClickListener(v -> toggleSynopsis());
    }

    public void bindManga(MangaModel manga) {

        if (manga == null) return;

        setTitle(manga);
        setSynopsis(manga);
        setStatus(manga);
        setRating(manga);
        setAuthorArtist(manga);
        setGenres(manga);
        setPoster(manga);
    }

    // title
    private void setTitle(MangaModel manga) {

        String title = manga.getTitle();

        if (title == null || title.trim().isEmpty())
            title = "Unknown Title";

        if (tvMangaTitle != null)
            tvMangaTitle.setText(title);
    }

    // synopsis
    private void setSynopsis(MangaModel manga) {

        String text = manga.getDescription();

        if (text == null || text.trim().isEmpty())
            text = "No synopsis available.";

        if (tvSynopsis != null)
            tvSynopsis.setText(text);
    }

    // status
    public void setStatus(MangaModel manga) {

        if (tvStatus == null) return;

        String status = manga.getStatus();
        String text;

        if ("1".equals(status)
                || "Ongoing".equalsIgnoreCase(status)) {

            text = "Ongoing";

        } else if ("2".equals(status)
                || "Completed".equalsIgnoreCase(status)) {

            text = "Completed";

        } else if (status != null
                && !status.trim().isEmpty()) {

            text = capitalize(status);

        } else {

            text = "Unknown";
        }

        tvStatus.setVisibility(View.VISIBLE);
        tvStatus.setText("Status: " + text);
    }

    // rating
    private void setRating(MangaModel manga) {

        if (tvRating == null) return;

        Double rating = manga.getWeightedScore();

        if (rating == null || rating <= 0)
            rating = manga.getUserRate();

        if (rating == null || rating <= 0) {

            tvRating.setText("N/A");

        } else {

            tvRating.setText(
                    String.format(
                            Locale.US,
                            "%.1f",
                            rating
                    )
            );
        }
    }

    // author + artist
    private void setAuthorArtist(MangaModel manga) {

        Map<String, List<MangaModel.TaxonomyItem>> taxonomy =
                manga.getTaxonomy();

        if (taxonomy == null || taxonomy.isEmpty()) {

            if (tvAuthor != null)
                tvAuthor.setText("Author: Unknown");

            if (tvArtist != null)
                tvArtist.setText("Artist: Unknown");

            return;
        }

        String author =
                joinValues(
                        getTaxonomyItems(taxonomy, "Author")
                );

        String artist =
                joinValues(
                        getTaxonomyItems(taxonomy, "Artist")
                );

        if (tvAuthor != null)
            tvAuthor.setText("Author: " + author);

        if (tvArtist != null)
            tvArtist.setText("Artist: " + artist);
    }

    // cari taxonomy e
    private List<MangaModel.TaxonomyItem> getTaxonomyItems(
            Map<String, List<MangaModel.TaxonomyItem>> taxonomy,
            String key
    ) {

        if (taxonomy == null || key == null)
            return null;

        if (taxonomy.containsKey(key))
            return taxonomy.get(key);

        for (Map.Entry<String, List<MangaModel.TaxonomyItem>> entry :
                taxonomy.entrySet()) {

            if (entry.getKey() != null
                    && entry.getKey().equalsIgnoreCase(key)) {

                return entry.getValue();
            }
        }

        return null;
    }

    // genre
    private void setGenres(MangaModel manga) {

        if (genreContainer != null) {

            MangaDetailGenre.showGenres(
                    context,
                    genreContainer,
                    manga
            );
        }
    }

    // gabungkan taxonomy e
    private String joinValues(
            List<MangaModel.TaxonomyItem> values
    ) {

        if (values == null || values.isEmpty())
            return "Unknown";

        StringBuilder result =
                new StringBuilder();

        for (MangaModel.TaxonomyItem item : values) {

            if (item == null
                    || item.getName() == null
                    || item.getName().trim().isEmpty()) {

                continue;
            }

            if (result.length() > 0)
                result.append(", ");

            result.append(item.getName());
        }

        return result.length() == 0
                ? "Unknown"
                : result.toString();
    }

    // poster
    private void setPoster(MangaModel manga) {

        if (ivMangaPoster == null || manga == null)
            return;

        String coverUrl = manga.getCoverPortraitUrl();

        if (coverUrl == null || coverUrl.trim().isEmpty())
            coverUrl = manga.getCoverImageUrl();

        if (coverUrl == null || coverUrl.trim().isEmpty())
            return;

        android.util.Log.d(
                "QUINCY_COVER",
                "LOAD = " + coverUrl
        );

        Glide.with(ivMangaPoster.getContext())
                .load(coverUrl)
                .dontAnimate()
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(ivMangaPoster);
    }

    // buka/tutup synopsis
    private void toggleSynopsis() {

        if (tvSynopsis == null || ivArrow == null)
            return;

        if (synopsisExpanded) {

            tvSynopsis.setMaxLines(4);
            ivArrow.setRotation(0);

        } else {

            tvSynopsis.setMaxLines(Integer.MAX_VALUE);
            ivArrow.setRotation(180);
        }

        synopsisExpanded = !synopsisExpanded;
    }

    private String capitalize(String text) {

        if (text == null || text.isEmpty())
            return text;

        return text.substring(0, 1)
                .toUpperCase(Locale.US)
                + text.substring(1);
    }

    public void setFavoriteState(boolean isFavorite) {
        if (btnFavorite == null) return;

        btnFavorite.setImageResource(
                isFavorite
                        ? R.drawable.ic_favorite
                        : R.drawable.ic_heart_outline
        );
    }
}