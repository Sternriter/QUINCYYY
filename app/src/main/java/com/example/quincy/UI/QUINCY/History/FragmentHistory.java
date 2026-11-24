
package com.example.quincy.UI.QUINCY.History;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.quincy.Reader.ReaderActivity;
import com.example.quincy.data.supabase.HistoryRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FragmentHistory extends Fragment {

    private FrameLayout root;
    private LinearLayout content;
    private LinearLayout historyList;

    private int white = Color.WHITE;
    private int muted = Color.rgb(165, 160, 175);

    @Nullable
    @Override
    public View onCreateView(
            @NonNull android.view.LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {

        root = new FrameLayout(requireContext());
        root.setBackgroundColor(Color.rgb(5, 3, 10));

        ScrollView scrollView = new ScrollView(requireContext());
        scrollView.setFillViewport(true);

        content = new LinearLayout(requireContext());
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(28), dp(20), dp(24));

        scrollView.addView(content);

        root.addView(
                scrollView,
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                )
        );

        createHeader();

        historyList = new LinearLayout(requireContext());
        historyList.setOrientation(LinearLayout.VERTICAL);

        content.addView(
                historyList,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                )
        );

        return root;
    }

    private void createHeader() {

        TextView title = new TextView(requireContext());
        title.setText("Riwayat Membaca");
        title.setTextColor(white);
        title.setTextSize(25);
        title.setTypeface(null, Typeface.BOLD);

        content.addView(title);

        TextView subtitle = new TextView(requireContext());
        subtitle.setText("Lanjutkan manga yang terakhir kamu baca");
        subtitle.setTextColor(muted);
        subtitle.setTextSize(13);

        LinearLayout.LayoutParams subtitleParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        subtitleParams.topMargin = dp(7);
        subtitleParams.bottomMargin = dp(25);

        content.addView(subtitle, subtitleParams);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadHistory();
    }

    private void loadHistory() {

        if (!isAdded() || historyList == null) return;

        historyList.removeAllViews();

        TextView loading = createText(
                "Memuat riwayat...",
                14,
                muted
        );

        loading.setGravity(Gravity.CENTER);
        loading.setPadding(0, dp(35), 0, dp(35));

        historyList.addView(loading);

        HistoryRepository.getHistory(
                requireContext(),
                new HistoryRepository.HistoryListCallback() {

                    @Override
                    public void onSuccess(
                            List<HistoryRepository.HistoryItem> items
                    ) {

                        if (!isAdded()) return;

                        historyList.removeAllViews();

                        // Ambil chapter terbaru untuk setiap manga.
                        Map<String, HistoryRepository.HistoryItem> latest =
                                new LinkedHashMap<>();

                        for (HistoryRepository.HistoryItem item : items) {

                            if (item.mangaId == null
                                    || item.chapterId == null
                                    || item.mangaId.isEmpty()
                                    || item.chapterId.isEmpty()) {
                                continue;
                            }

                            if (!latest.containsKey(item.mangaId)) {
                                latest.put(item.mangaId, item);
                            }
                        }

                        if (latest.isEmpty()) {
                            showEmpty();
                            return;
                        }

                        for (HistoryRepository.HistoryItem item
                                : latest.values()) {

                            addHistoryCard(item);
                        }
                    }

                    @Override
                    public void onError(String message) {

                        if (!isAdded()) return;

                        historyList.removeAllViews();

                        TextView error = createText(
                                "Gagal memuat riwayat.\n" + message,
                                13,
                                Color.rgb(255, 120, 120)
                        );

                        error.setGravity(Gravity.CENTER);
                        error.setPadding(0, dp(30), 0, dp(30));

                        historyList.addView(error);

                        Toast.makeText(
                                requireContext(),
                                "Riwayat gagal dimuat",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }

    private void addHistoryCard(
            HistoryRepository.HistoryItem item
    ) {

        LinearLayout card = new LinearLayout(requireContext());
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(15), dp(16), dp(15));

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.rgb(20, 16, 29));
        background.setCornerRadius(dp(14));
        background.setStroke(dp(1), Color.rgb(48, 40, 59));

        card.setBackground(background);
        card.setClickable(true);
        card.setFocusable(true);

        TextView mangaTitle = createText(
                "Manga ID: " + item.mangaId,
                15,
                white
        );
        mangaTitle.setTypeface(null, Typeface.BOLD);

        card.addView(mangaTitle);

        TextView chapter = createText(
                "Chapter " + item.chapterNumber,
                13,
                Color.rgb(190, 160, 255)
        );

        LinearLayout.LayoutParams chapterParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        chapterParams.topMargin = dp(10);

        card.addView(chapter, chapterParams);

        TextView page = createText(
                "Terakhir dibaca: Halaman " + item.page,
                12,
                muted
        );

        LinearLayout.LayoutParams pageParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        pageParams.topMargin = dp(5);

        card.addView(page, pageParams);

        TextView continueText = createText(
                "Lanjutkan membaca  →",
                12,
                Color.rgb(190, 160, 255)
        );

        continueText.setTypeface(null, Typeface.BOLD);

        LinearLayout.LayoutParams continueParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        continueParams.topMargin = dp(13);

        card.addView(continueText, continueParams);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        cardParams.bottomMargin = dp(13);

        historyList.addView(card, cardParams);

        card.setOnClickListener(v -> {

            Intent intent = new Intent(
                    requireContext(),
                    ReaderActivity.class
            );

            intent.putExtra("CHAPTER_ID", item.chapterId);
            intent.putExtra("MANGA_ID", item.mangaId);

            startActivity(intent);
        });
    }

    private void showEmpty() {

        TextView empty = createText(
                "Belum ada riwayat membaca.\n\n"
                        + "Manga yang kamu baca akan muncul di sini.",
                14,
                muted
        );

        empty.setGravity(Gravity.CENTER);
        empty.setPadding(dp(15), dp(55), dp(15), dp(55));

        historyList.addView(empty);
    }

    private TextView createText(
            String value,
            int size,
            int color
    ) {

        TextView text = new TextView(requireContext());
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);

        return text;
    }

    private int dp(int value) {
        return Math.round(
                value * getResources().getDisplayMetrics().density
        );
    }
}
