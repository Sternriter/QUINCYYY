package com.example.quincy.Reader;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quincy.R;
import com.example.quincy.data.model.ChapterResponse;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class ReaderChapterAdapter
        extends RecyclerView.Adapter<ReaderChapterAdapter.ViewHolder> {

    public interface OnChapterClickListener {
        void onChapterClick(
                ChapterResponse.ChapterModel chapter
        );
    }

    private final List<ChapterResponse.ChapterModel> chapters =
            new ArrayList<>();

    private final OnChapterClickListener listener;

    public ReaderChapterAdapter(
            OnChapterClickListener listener
    ) {
        this.listener = listener;
    }

    // set 5 chapter
    public void setChapterList(
            List<ChapterResponse.ChapterModel> list
    ) {

        chapters.clear();

        if (list != null) {
            chapters.addAll(list);
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view =
                LayoutInflater.from(parent.getContext())
                        .inflate(
                                R.layout.item_reader_chapter,
                                parent,
                                false
                        );

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {

        ChapterResponse.ChapterModel chapter =
                chapters.get(position);

        holder.chapter.setText(
                "Ch. " +
                        chapter.getChapterNumberText()
        );

        holder.date.setText(
                formatDate(
                        chapter.getReleaseDate()
                )
        );
    }

    @Override
    public int getItemCount() {
        return chapters.size();
    }

    // holder item chapter
    class ViewHolder
            extends RecyclerView.ViewHolder {

        TextView chapter;
        TextView date;

        ViewHolder(@NonNull View itemView) {

            super(itemView);

            chapter =
                    itemView.findViewById(
                            R.id.txtReaderChapter
                    );

            date =
                    itemView.findViewById(
                            R.id.txtReaderChapterDate
                    );

            itemView.setOnClickListener(
                    v -> {

                        int position =
                                getBindingAdapterPosition();

                        if (position != RecyclerView.NO_POSITION
                                && listener != null) {

                            listener.onChapterClick(
                                    chapters.get(position)
                            );
                        }
                    }
            );
        }
    }

    // format tanggal
    private String formatDate(String value) {

        if (value == null || value.isEmpty()) {
            return "";
        }

        try {

            SimpleDateFormat input =
                    new SimpleDateFormat(
                            "yyyy-MM-dd'T'HH:mm:ss",
                            Locale.US
                    );

            input.setTimeZone(
                    TimeZone.getTimeZone("UTC")
            );

            Date date =
                    input.parse(value);

            if (date != null) {

                return new SimpleDateFormat(
                        "d MMM yyyy",
                        Locale.getDefault()
                ).format(date);
            }

        } catch (Exception ignored) {
        }

        return value.length() >= 10
                ? value.substring(0, 10)
                : value;
    }
}