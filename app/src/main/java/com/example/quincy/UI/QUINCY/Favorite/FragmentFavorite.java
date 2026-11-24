
package com.example.quincy.UI.QUINCY.Favorite;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.quincy.Reader.ReaderActivity;
import com.example.quincy.UI.QUINCY.Main.MangaDetailActivity;
import com.example.quincy.data.supabase.FavoriteRepository;

import java.util.List;

public class FragmentFavorite extends Fragment {

    private LinearLayout container;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull android.view.LayoutInflater inflater,
            @Nullable ViewGroup parent,
            @Nullable Bundle savedInstanceState
    ) {
        ScrollView scrollView = new ScrollView(requireContext());

        container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(40, 40, 40, 40);

        scrollView.addView(container);

        loadFavorites();

        return scrollView;
    }

    @Override
    public void onResume() {
        super.onResume();

        if (container != null) {
            loadFavorites();
        }
    }

    private void loadFavorites() {
        if (!isAdded() || container == null) return;

        container.removeAllViews();

        TextView heading = new TextView(requireContext());
        heading.setText("Manga Favorit");
        heading.setTextSize(24);
        heading.setTypeface(null, Typeface.BOLD);

        container.addView(heading);

        TextView loading = new TextView(requireContext());
        loading.setText("Memuat daftar favorit...");
        loading.setTextSize(14);

        container.addView(loading);

        FavoriteRepository.getFavorites(
                requireContext(),
                new FavoriteRepository.FavoriteListCallback() {

                    @Override
                    public void onSuccess(List<String> mangaIds) {
                        if (!isAdded() || container == null) return;

                        container.removeAllViews();
                        container.addView(heading);

                        if (mangaIds == null || mangaIds.isEmpty()) {
                            showMessage("Belum ada manga favorit.");
                            return;
                        }

                        for (String mangaId : mangaIds) {
                            addFavoriteItem(mangaId);
                        }
                    }

                    @Override
                    public void onError(String message) {
                        if (!isAdded() || container == null) return;

                        container.removeAllViews();
                        container.addView(heading);
                        showMessage("Gagal memuat favorit:\n" + message);
                    }
                }
        );
    }

    private void addFavoriteItem(String mangaId) {
        LinearLayout item = new LinearLayout(requireContext());
        item.setOrientation(LinearLayout.VERTICAL);
        item.setPadding(24, 24, 24, 24);
        item.setBackgroundColor(0xFFF0F3F8);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 20, 0, 0);
        item.setLayoutParams(params);

        TextView title = new TextView(requireContext());
        title.setText("Manga ID: " + mangaId);
        title.setTextSize(16);
        title.setTypeface(null, Typeface.BOLD);

        TextView open = new TextView(requireContext());
        open.setText("Lihat detail manga →");
        open.setTextSize(14);
        open.setPadding(0, 12, 0, 0);

        item.addView(title);
        item.addView(open);

        item.setOnClickListener(v -> {
            Intent intent = new Intent(
                    requireContext(),
                    MangaDetailActivity.class
            );

            intent.putExtra("MANGA_ID", mangaId);
            startActivity(intent);
        });

        container.addView(item);
    }

    private void showMessage(String message) {
        TextView text = new TextView(requireContext());
        text.setText(message);
        text.setTextSize(15);
        text.setGravity(Gravity.CENTER);
        text.setPadding(20, 40, 20, 40);

        container.addView(text);
    }
}
