package com.example.quincy.Reader;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.quincy.R;
import com.example.quincy.data.model.ChapterDetailData;

import java.util.List;

public class ReaderAdapter
        extends RecyclerView.Adapter<ReaderAdapter.Holder> {

    private final List<String> pages;
    private final ChapterDetailData chapter;
    private final Runnable onClick;

    public ReaderAdapter(
            List<String> pages,
            ChapterDetailData chapter,
            Runnable onClick) {
        this.pages = pages;
        this.chapter = chapter;
        this.onClick = onClick;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        return new Holder(
                LayoutInflater.from(parent.getContext())
                        .inflate(
                                R.layout.item_reader_page,
                                parent,
                                false
                        )
        );
    }

    @Override
    public void onBindViewHolder(
            @NonNull Holder holder, int position) {

        String url = chapter.buildPageUrl(pages.get(position));

        // tampilkan gambar HD e
        Glide.with(holder.itemView.getContext())
                .load(url)
                .dontTransform()
                .override(
                        com.bumptech.glide.request.target.Target.SIZE_ORIGINAL
                )
                .into(holder.image);

        // tap halaman e
        holder.itemView.setOnClickListener(v -> onClick.run());
    }

    @Override
    public int getItemCount() {
        return pages == null ? 0 : pages.size();
    }

    // holder item halaman e
    static class Holder extends RecyclerView.ViewHolder {

        ImageView image;

        Holder(@NonNull View view) {
            super(view);
            image = view.findViewById(R.id.imgPage);
        }
    }
}