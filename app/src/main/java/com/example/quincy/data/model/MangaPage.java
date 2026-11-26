package com.example.quincy.data.model;

import java.util.List;

public class MangaPage {

    private final List<MangaModel> data;
    private final boolean hasNext;

    public MangaPage(
            List<MangaModel> data,
            boolean hasNext) {

        this.data = data;
        this.hasNext = hasNext;
    }

    public List<MangaModel> getData() {
        return data;
    }

    public boolean hasNext() {
        return hasNext;
    }
}