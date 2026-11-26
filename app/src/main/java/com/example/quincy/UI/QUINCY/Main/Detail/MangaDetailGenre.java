package com.example.quincy.UI.QUINCY.Main.Detail;

import android.content.Context;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.quincy.R;
import com.example.quincy.data.model.MangaModel;

import java.util.List;
import java.util.Map;

public class MangaDetailGenre {

    private MangaDetailGenre() {
    }

    public static void showGenres(
            Context context,
            LinearLayout genreContainer,
            MangaModel manga
    ) {

        if (genreContainer == null) {
            return;
        }

        genreContainer.removeAllViews();

        if (context == null || manga == null || manga.getTaxonomy() == null) {
            return;
        }

        Map<String, List<MangaModel.TaxonomyItem>> taxonomy =
                manga.getTaxonomy();

        addValues(
                context,
                genreContainer,
                getTaxonomyList(taxonomy, "Genre")
        );

        addValues(
                context,
                genreContainer,
                getTaxonomyList(taxonomy, "Format")
        );
    }

    private static List<MangaModel.TaxonomyItem> getTaxonomyList(
            Map<String, List<MangaModel.TaxonomyItem>> taxonomy,
            String key
    ) {
        if (taxonomy == null || key == null) {
            return null;
        }
        if (taxonomy.containsKey(key)) {
            return taxonomy.get(key);
        }
        for (Map.Entry<String, List<MangaModel.TaxonomyItem>> entry : taxonomy.entrySet()) {
            if (entry.getKey() != null && entry.getKey().equalsIgnoreCase(key)) {
                return entry.getValue();
            }
        }
        return null;
    }

    private static void addValues(
            Context context,
            LinearLayout container,
            List<MangaModel.TaxonomyItem> values
    ) {

        if (context == null || container == null || values == null || values.isEmpty()) {
            return;
        }

        for (MangaModel.TaxonomyItem item : values) {

            if (item == null
                    || item.getName() == null
                    || item.getName().trim().isEmpty()) {
                continue;
            }

            TextView genreView = new TextView(context);

            genreView.setText(item.getName());
            genreView.setTextColor(
                    ContextCompat.getColor(
                            context,
                            android.R.color.white
                    )
            );
            genreView.setTextSize(12);
            genreView.setGravity(Gravity.CENTER);
            genreView.setPadding(14, 8, 14, 8);
            genreView.setBackgroundResource(R.drawable.bg_genre_card);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            params.setMargins(0, 0, 8, 8);
            genreView.setLayoutParams(params);

            container.addView(genreView);
        }
    }
}
