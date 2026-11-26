package com.example.quincy.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.quincy.data.API.ApiClient;
import com.example.quincy.data.API.ApiService;
import com.example.quincy.data.model.ChapterDetailData;
import com.example.quincy.data.model.ChapterResponse;
import com.example.quincy.data.repository.ChapterRepository;

import java.util.List;

public class ChapterViewModel extends ViewModel {

    private final ChapterRepository repository;

    public ChapterViewModel() {

        ApiService apiService = ApiClient.getClient()
                .create(ApiService.class);

        repository = new ChapterRepository(apiService);
    }

    // daftar chapter
    public LiveData<List<ChapterResponse.ChapterModel>>
    getChapterList(String mangaId) {

        return repository.getChapterList(
                mangaId,
                2000,
                0
        );
    }

    // daftar chapter dengan limit
    public LiveData<List<ChapterResponse.ChapterModel>>
    getChapterList(
            String mangaId,
            int limit,
            int offset) {

        int actualLimit = limit > 0
                ? limit
                : 2000;

        return repository.getChapterList(
                mangaId,
                actualLimit,
                offset
        );
    }

    // chapter terbaru
    public LiveData<String> getLatestChapter(
            String mangaId) {

        return repository.getLatestChapter(
                mangaId
        );
    }

    // detail chapter
    public LiveData<ChapterDetailData> getChapterDetail(
            String chapterId) {

        return repository.getChapterDetail(
                chapterId
        );
    }

    // tambah view
    public void addChapterView(
            String mangaId,
            String chapterId) {

        repository.addChapterView(
                mangaId,
                chapterId
        );
    }
}