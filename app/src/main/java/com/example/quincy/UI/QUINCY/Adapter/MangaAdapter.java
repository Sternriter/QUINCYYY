package com.example.quincy.UI.QUINCY.Adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.quincy.R;
import com.example.quincy.data.model.MangaModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class MangaAdapter extends RecyclerView.Adapter<MangaAdapter.MangaViewHolder> {

    private final List<MangaModel> mangaList = new ArrayList<>();
    private final Map<String, String> chapterOverrides = new HashMap<>();
    private final Map<String, String> ratingOverrides = new HashMap<>();

    private final OnMangaClickListener listener;
    private final String type;

    private boolean selectionMode = false;

    private final Set<String> selectedMangaIds = new HashSet<>();

    public interface OnMangaClickListener {
        void onMangaClick(MangaModel manga);
    }

    public MangaAdapter(List<MangaModel> list) {
        this(list, null, "home");
    }

    public MangaAdapter(List<MangaModel> list, OnMangaClickListener listener) {
        this(list, listener, "home");
    }

    public MangaAdapter(
            List<MangaModel> list,
            OnMangaClickListener listener,
            String type
    ) {
        this.listener = listener;
        this.type = type;

        if (list != null) {
            addMangaList(list);
        }
    }

    public void setMangaList(List<MangaModel> list) {
        mangaList.clear();
        chapterOverrides.clear();
        ratingOverrides.clear();

        if (list != null) {
            for (MangaModel manga : list) {
                addIfNew(manga);
            }
        }

        notifyDataSetChanged();
    }

    public void addMangaList(List<MangaModel> list) {
        if (list == null || list.isEmpty()) return;

        for (MangaModel manga : list) {
            addIfNew(manga);
        }

        notifyDataSetChanged();
    }

    private void addIfNew(MangaModel manga) {
        if (manga == null || !valid(manga.getMangaId())) return;

        for (MangaModel old : mangaList) {
            if (old != null &&
                    manga.getMangaId().equals(old.getMangaId())) {
                return;
            }
        }

        mangaList.add(manga);
    }

    // Mengaktifkan atau menonaktifkan mode seleksi
    public void setSelectionMode(boolean enabled) {
        selectionMode = enabled;

        if (!enabled) {
            selectedMangaIds.clear();
        }

        notifyDataSetChanged();
    }

    public boolean isSelectionMode() {
        return selectionMode;
    }

    // Mengambil ID manga yang dipilih
    public Set<String> getSelectedMangaIds() {
        return new HashSet<>(selectedMangaIds);
    }

    public void setChapterForManga(String id, String chapter) {
        if (!valid(id) || !valid(chapter)) return;

        chapterOverrides.put(id, chapter);
        updateItem(id);
    }

    public void setRatingForManga(String id, String rating) {
        if (!valid(id) || !valid(rating)) return;

        ratingOverrides.put(id, rating);
        updateItem(id);
    }

    private void updateItem(String id) {
        for (int i = 0; i < mangaList.size(); i++) {
            MangaModel manga = mangaList.get(i);

            if (manga != null && id.equals(manga.getMangaId())) {
                notifyItemChanged(i);
                break;
            }
        }
    }

    @NonNull
    @Override
    public MangaViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        int layout = "search".equals(type)
                ? R.layout.item_manga_horizontal
                : R.layout.item_manga;

        View view = LayoutInflater.from(parent.getContext())
                .inflate(layout, parent, false);

        return new MangaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull MangaViewHolder holder,
            int position
    ) {
        MangaModel manga = mangaList.get(position);

        if (manga == null) return;

        String id = manga.getMangaId();

        // TITLE
        holder.tvTitle.setText(
                valid(manga.getTitle())
                        ? manga.getTitle()
                        : "Unknown Title"
        );

        // RATING
        String rating = ratingOverrides.get(id);
        Double score = manga.getWeightedScore();

        if (!valid(rating)) {
            if (score == null || score == 0) {
                score = manga.getUserRate();
            }

            rating = score != null && score > 0
                    ? String.format(Locale.US, "%.1f", score)
                    : "N/A";
        }

        holder.tvRating.setText(rating);

        // CHAPTER
        String chapter = chapterOverrides.get(id);

        if (!valid(chapter)) {
            chapter = manga.getLatestChapterNumber();
        }

        holder.tvChapter.setText(
                valid(chapter) ? "Ch. " + chapter : "Ch. -"
        );

        // STATUS
        setStatus(holder.tvStatus, manga.getStatus());

        // DESCRIPTION
        if (holder.tvDescription != null) {
            String description = manga.getDescription();

            holder.tvDescription.setText(
                    valid(description)
                            ? description
                            : "No description"
            );
        }

        // COVER
        String cover = valid(manga.getCoverPortraitUrl())
                ? manga.getCoverPortraitUrl()
                : manga.getCoverImageUrl();

        if (valid(cover)) {
            Glide.with(holder.imgCover.getContext())
                    .load(cover)
                    .centerCrop()
                    .into(holder.imgCover);
        } else {
            holder.imgCover.setImageDrawable(null);
        }

        // CHECKBOX SELEKSI
        if (holder.cbSelectManga != null) {

            holder.cbSelectManga.setVisibility(
                    selectionMode ? View.VISIBLE : View.GONE
            );

            // Lepas listener lama agar tidak salah mengubah pilihan
            holder.cbSelectManga.setOnCheckedChangeListener(null);

            holder.cbSelectManga.setChecked(
                    selectedMangaIds.contains(id)
            );

            holder.cbSelectManga.setOnCheckedChangeListener(
                    (buttonView, isChecked) -> {
                        if (isChecked) {
                            selectedMangaIds.add(id);
                        } else {
                            selectedMangaIds.remove(id);
                        }
                    }
            );
        }

        // CLICK CARD
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMangaClick(manga);
            }
        });
    }

    private void setStatus(TextView view, String status) {
        if (view == null) return;

        if ("1".equals(status) ||
                "Ongoing".equalsIgnoreCase(status)) {

            view.setText("Ongoing");
            view.setBackgroundColor(Color.parseColor("#FA4D14"));
            view.setVisibility(View.VISIBLE);

        } else if ("2".equals(status) ||
                "Completed".equalsIgnoreCase(status)) {

            view.setText("Completed");
            view.setBackgroundColor(Color.parseColor("#43A047"));
            view.setVisibility(View.VISIBLE);

        } else {
            view.setVisibility(View.GONE);
        }
    }

    private boolean valid(String value) {
        return value != null && !value.trim().isEmpty();
    }

    @Override
    public int getItemCount() {
        return mangaList.size();
    }

    public static class MangaViewHolder extends RecyclerView.ViewHolder {

        ImageView imgCover;
        TextView tvStatus;
        TextView tvTitle;
        TextView tvRating;
        TextView tvChapter;
        TextView tvDescription;
        CheckBox cbSelectManga;

        public MangaViewHolder(@NonNull View view) {
            super(view);

            imgCover = view.findViewById(R.id.imgCover);
            tvStatus = view.findViewById(R.id.tvStatus);
            tvTitle = view.findViewById(R.id.tvTitle);
            tvRating = view.findViewById(R.id.tvRating);
            tvChapter = view.findViewById(R.id.tvChapter);
            tvDescription = view.findViewById(R.id.tvDescription);

            // Hanya tersedia di item_manga_horizontal
            cbSelectManga = view.findViewById(R.id.cbSelectManga);
        }
    }
}
