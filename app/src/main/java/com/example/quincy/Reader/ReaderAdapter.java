package com.example.quincy.Reader;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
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
            @NonNull Holder holder,
            int position) {

        String url = chapter.buildPageUrl(pages.get(position));

        // Bersihkan gambar sebelumnya dari holder yang digunakan ulang
        Glide.with(holder.itemView.getContext())
                .clear(holder.image);

        // Tampilkan slot hitam selama gambar dimuat
        holder.image.setImageDrawable(
                new ColorDrawable(Color.BLACK)
        );

        // Muat gambar halaman
        Glide.with(holder.itemView.getContext())
                .load(url)
                .placeholder(new ColorDrawable(Color.BLACK))
                .error(new ColorDrawable(Color.BLACK))
                .dontTransform()
                .override(
                        com.bumptech.glide.request.target.Target.SIZE_ORIGINAL
                )
                .into(holder.image);

        // Tap halaman untuk menampilkan/menyembunyikan bar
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