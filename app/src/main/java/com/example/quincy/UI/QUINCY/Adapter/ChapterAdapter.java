package com.example.quincy.UI.QUINCY.Adapter;

import android.view.*;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quincy.R;
import com.example.quincy.data.model.ChapterResponse;

import java.text.SimpleDateFormat;
import java.util.*;

public class ChapterAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int CHAPTER = 0, LOAD_MORE = 1;

    private final List<ChapterResponse.ChapterModel> chapters = new ArrayList<>();
    private final OnChapterClickListener listener;
    private final boolean showLoadMore;

    private boolean hasMore = true;
    private boolean searching = false;

    public interface OnChapterClickListener {
        void onChapterClick(ChapterResponse.ChapterModel chapter);
    }

    public ChapterAdapter(OnChapterClickListener listener, boolean showLoadMore) {
        this.listener = listener;
        this.showLoadMore = showLoadMore;
    }

    // set daftar chapter
    public void setChapterList(List<ChapterResponse.ChapterModel> list) {
        chapters.clear();
        if (list != null) chapters.addAll(list);
        notifyDataSetChanged();
    }

    // tambah chapter + cegah duplikat
    public void addChapterList(List<ChapterResponse.ChapterModel> list) {
        if (list == null) return;

        for (ChapterResponse.ChapterModel chapter : list) {
            if (chapter == null) continue;

            boolean exists = false;
            for (ChapterResponse.ChapterModel old : chapters) {
                if (old.getChapterId() != null &&
                        old.getChapterId().equals(chapter.getChapterId())) {
                    exists = true;
                    break;
                }
            }

            if (!exists) chapters.add(chapter);
        }

        notifyDataSetChanged();
    }

    // tampilkan hasil search
    public void setSearchList(List<ChapterResponse.ChapterModel> list) {
        searching = true;
        chapters.clear();
        if (list != null) chapters.addAll(list);
        notifyDataSetChanged();
    }

    // keluar dari mode search
    public void clearSearch() {
        searching = false;
    }

    public void setHasMore(boolean value) {
        hasMore = value;
        if (showLoadMore && !searching)
            notifyItemChanged(chapters.size());
    }

    @Override
    public int getItemViewType(int position) {
        return showLoadMore && !searching && position == chapters.size()
                ? LOAD_MORE : CHAPTER;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int type) {

        int layout = type == LOAD_MORE
                ? R.layout.item_load_more
                : R.layout.item_chapter;

        View view = LayoutInflater.from(parent.getContext())
                .inflate(layout, parent, false);

        return type == LOAD_MORE
                ? new LoadHolder(view)
                : new ChapterHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull RecyclerView.ViewHolder holder, int position) {

        if (holder instanceof LoadHolder) {
            ((LoadHolder) holder).txt.setText(
                    hasMore
                            ? "MUAT LEBIH BANYAK"
                            : "SEMUA CHAPTER TELAH DIMUAT"
            );
            return;
        }

        ChapterResponse.ChapterModel chapter = chapters.get(position);
        ChapterHolder h = (ChapterHolder) holder;

        String number = chapter.getChapterNumberText();

        h.title.setText(
                number == null || number.isEmpty()
                        ? "Chapter"
                        : "Chapter " + number
        );

        h.date.setText(formatDate(chapter.getReleaseDate()));
    }

    @Override
    public int getItemCount() {
        return chapters.size() + (showLoadMore && !searching ? 1 : 0);
    }

    class ChapterHolder extends RecyclerView.ViewHolder {

        TextView title, date;

        ChapterHolder(@NonNull View view) {
            super(view);

            title = view.findViewById(R.id.tvChapterTitle);
            date = view.findViewById(R.id.tvChapterDate);

            view.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();

                if (pos != RecyclerView.NO_POSITION && pos < chapters.size())
                    listener.onChapterClick(chapters.get(pos));
            });
        }
    }

    class LoadHolder extends RecyclerView.ViewHolder {

        TextView txt;

        LoadHolder(@NonNull View view) {
            super(view);
            txt = view.findViewById(R.id.txtLoadMore);
        }
    }

    private String formatDate(String value) {
        if (value == null || value.isEmpty()) return "";

        try {
            SimpleDateFormat input = new SimpleDateFormat(
                    "yyyy-MM-dd'T'HH:mm:ss", Locale.US
            );
            input.setTimeZone(TimeZone.getTimeZone("UTC"));

            Date date = input.parse(value);

            return date == null
                    ? value
                    : new SimpleDateFormat(
                    "d MMM yyyy", Locale.getDefault()
            ).format(date);

        } catch (Exception e) {
            return value.length() >= 10
                    ? value.substring(0, 10)
                    : value;
        }
    }
}