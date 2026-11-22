package com.example.quincy.data.repository;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.quincy.data.API.ApiService;
import com.example.quincy.data.model.*;

import java.util.*;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChapterRepository {

    private static final String TAG = "QUINCY_CHAPTER";
    private final ApiService api;

    public ChapterRepository(ApiService api) {
        this.api = api;
    }

    // daftar chapter
    public LiveData<List<ChapterResponse.ChapterModel>> getChapterList(String mangaId) {
        return getChapterList(mangaId, 2000, 0);
    }

    public LiveData<List<ChapterResponse.ChapterModel>> getChapterList(
            String mangaId, int limit, int ignoredOffset) {

        MutableLiveData<List<ChapterResponse.ChapterModel>> result =
                new MutableLiveData<>();

        int actualLimit = limit > 0 ? limit : 2000;

        api.getChapterList(
                mangaId, "chapter_number", "desc", actualLimit
        ).enqueue(new Callback<ApiResponse<List<ChapterListItem>>>() {

            @Override
            public void onResponse(
                    Call<ApiResponse<List<ChapterListItem>>> call,
                    Response<ApiResponse<List<ChapterListItem>>> response) {

                if (!response.isSuccessful() || response.body() == null) {
                    Log.e(TAG, "HTTP error: " + response.code());
                    result.setValue(new ArrayList<>());
                    return;
                }

                ApiResponse<List<ChapterListItem>> body = response.body();

                if (body.getData() == null) {
                    Log.e(TAG, "API data null: " + body.getMessage());
                    result.setValue(new ArrayList<>());
                    return;
                }

                List<ChapterResponse.ChapterModel> chapters = new ArrayList<>();

                for (ChapterListItem item : body.getData()) {
                    if (item == null) continue;

                    chapters.add(new ChapterResponse.ChapterModel(
                            item.getChapterId(),
                            item.getMangaId(),
                            item.getChapterNumber(),
                            item.getChapterTitle(),
                            item.getThumbnailImageUrl(),
                            item.getViewCount(),
                            item.getReleaseDate()
                    ));
                }

                // urutkan chapter terbesar ke kecil
                Collections.sort(chapters, (c1, c2) -> {
                    Double n1 = c1.getChapterNumber();
                    Double n2 = c2.getChapterNumber();

                    if (n1 == null && n2 == null) return 0;
                    if (n1 == null) return 1;
                    if (n2 == null) return -1;

                    return Double.compare(n2, n1);
                });

                Log.d(TAG, "Chapter received: " + chapters.size());
                result.setValue(chapters);
            }

            @Override
            public void onFailure(
                    Call<ApiResponse<List<ChapterListItem>>> call,
                    Throwable t) {

                Log.e(TAG, "Chapter request failed", t);
                result.setValue(new ArrayList<>());
            }
        });

        return result;
    }

    // ambil chapter terbaru
    public LiveData<String> getLatestChapter(String mangaId) {
        MutableLiveData<String> result = new MutableLiveData<>();

        api.getChapterList(
                mangaId, "chapter_number", "desc", 1
        ).enqueue(new Callback<ApiResponse<List<ChapterListItem>>>() {

            @Override
            public void onResponse(
                    Call<ApiResponse<List<ChapterListItem>>> call,
                    Response<ApiResponse<List<ChapterListItem>>> response) {

                String chapter = "N/A";

                if (response.isSuccessful() && response.body() != null &&
                        response.body().getData() != null &&
                        !response.body().getData().isEmpty()) {

                    ChapterListItem item = response.body().getData().get(0);

                    if (item != null && item.getChapterNumber() != null)
                        chapter = formatChapter(item.getChapterNumber());
                }

                result.setValue(chapter);
            }

            @Override
            public void onFailure(
                    Call<ApiResponse<List<ChapterListItem>>> call,
                    Throwable t) {
                result.setValue("N/A");
            }
        });

        return result;
    }

    // detail chapter
    public LiveData<ChapterDetailData> getChapterDetail(String chapterId) {
        MutableLiveData<ChapterDetailData> result = new MutableLiveData<>();

        api.getChapterDetail(chapterId)
                .enqueue(new Callback<ApiResponse<ChapterDetailData>>() {

                    @Override
                    public void onResponse(
                            Call<ApiResponse<ChapterDetailData>> call,
                            Response<ApiResponse<ChapterDetailData>> response) {

                        result.setValue(
                                response.isSuccessful() &&
                                        response.body() != null &&
                                        response.body().getData() != null
                                        ? response.body().getData()
                                        : null
                        );
                    }

                    @Override
                    public void onFailure(
                            Call<ApiResponse<ChapterDetailData>> call,
                            Throwable t) {
                        result.setValue(null);
                    }
                });

        return result;
    }

    // tambah view chapter
    public void addChapterView(String mangaId, String chapterId) {
        if (mangaId == null || chapterId == null) return;

        api.addChapterView(
                new ApiService.AddViewRequest(mangaId, chapterId)
        ).enqueue(new Callback<Void>() {

            @Override
            public void onResponse(
                    Call<Void> call,
                    Response<Void> response) {
                // berhasil
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                // tidak ganggu reader
            }
        });
    }

    // format nomor chapter
    private String formatChapter(Double chapter) {
        if (chapter == null) return "N/A";

        if (chapter == Math.floor(chapter))
            return String.valueOf((long) chapter.doubleValue());

        return String.valueOf(chapter);
    }
}