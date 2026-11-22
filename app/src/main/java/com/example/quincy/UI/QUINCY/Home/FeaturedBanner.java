package com.example.quincy.UI.QUINCY.Home;

import android.content.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;

import com.bumptech.glide.Glide;
import com.example.quincy.R;
import com.example.quincy.UI.QUINCY.Main.MangaDetailActivity;
import com.example.quincy.data.model.MangaModel;

import java.util.*;

public class FeaturedBanner {

    private final Context context;
    private final ImageView cover;
    private final TextView title, genre, status;
    private MangaModel manga;

    public FeaturedBanner(Context context, View view) {
        this.context = context;

        cover = view.findViewById(R.id.imgBannerCover);
        title = view.findViewById(R.id.tvFeaturedTitle);
        genre = view.findViewById(R.id.tvFeaturedGenre);
        status = view.findViewById(R.id.tvFeaturedStatus);

        Button read = view.findViewById(R.id.btnFeaturedRead);
        if (read != null) read.setOnClickListener(v -> openDetail());
        if (cover != null) cover.setOnClickListener(v -> openDetail());
    }

    // set data banner
    public void bind(MangaModel manga) {
        if (manga == null) return;
        this.manga = manga;

        String coverUrl = manga.getCoverPortraitUrl();
        if (coverUrl == null || coverUrl.isEmpty())
            coverUrl = manga.getCoverImageUrl();

        if (cover != null && coverUrl != null && !coverUrl.isEmpty())
            Glide.with(context).load(coverUrl).centerCrop().into(cover);

        String mangaTitle = manga.getTitle();
        if (mangaTitle == null || mangaTitle.isEmpty())
            mangaTitle = "Unknown Title";

        if (title != null) title.setText(mangaTitle);
        if (genre != null) genre.setText(extractGenres(manga));

        if (status != null) {
            String value = manga.getStatus();

            if (value == null || value.trim().isEmpty()) {
                status.setVisibility(View.GONE);
            } else {
                status.setVisibility(View.VISIBLE);

                if ("1".equals(value) || "Ongoing".equalsIgnoreCase(value)) {
                    status.setText("Ongoing");
                    status.setBackgroundColor(Color.parseColor("#FA4D14"));
                } else if ("2".equals(value) || "Completed".equalsIgnoreCase(value)) {
                    status.setText("Completed");
                    status.setBackgroundColor(Color.parseColor("#43A047"));
                } else {
                    status.setText(value);
                    status.setBackgroundColor(Color.parseColor("#FA4D14"));
                }
            }
        }
    }

    // ambil genre
    private String extractGenres(MangaModel manga) {
        if (manga == null || manga.getTaxonomy() == null) return "";

        Map<String, List<MangaModel.TaxonomyItem>> taxonomy = manga.getTaxonomy();
        List<MangaModel.TaxonomyItem> items = taxonomy.get("Genre");

        if (items == null) {
            for (Map.Entry<String, List<MangaModel.TaxonomyItem>> e : taxonomy.entrySet()) {
                if (e.getKey() != null && e.getKey().equalsIgnoreCase("Genre")) {
                    items = e.getValue();
                    break;
                }
            }
        }

        if (items == null || items.isEmpty()) return "";

        StringBuilder sb = new StringBuilder();

        for (MangaModel.TaxonomyItem item : items) {
            if (item == null || item.getName() == null ||
                    item.getName().trim().isEmpty()) continue;

            if (sb.length() > 0) sb.append(" • ");
            sb.append(item.getName());

            if (sb.length() > 30) break;
        }

        return sb.toString();
    }

    // buka detail
    private void openDetail() {
        if (manga == null || manga.getMangaId() == null) return;

        Intent intent = new Intent(context, MangaDetailActivity.class);
        intent.putExtra("MANGA_ID", manga.getMangaId());
        context.startActivity(intent);
    }
}