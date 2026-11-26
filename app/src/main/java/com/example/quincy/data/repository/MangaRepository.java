package com.example.quincy.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.quincy.data.API.ApiService;
import com.example.quincy.data.model.*;

import java.util.*;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MangaRepository {

    private final ApiService api;

    public MangaRepository(ApiService api) {
        this.api = api;
    }

    // home recommendation
    public LiveData<List<MangaModel>> getHomeRecommendations() {
        MutableLiveData<List<MangaModel>> result = new MutableLiveData<>();

        api.getHomeRecommendations().enqueue(new Callback<RecommendationResponse>() {
            @Override
            public void onResponse(Call<RecommendationResponse> call,
                                   Response<RecommendationResponse> response) {
                result.setValue(
                        response.isSuccessful() && response.body() != null &&
                                response.body().getData() != null
                                ? response.body().getData().getMangaList()
                                : new ArrayList<>()
                );
            }

            @Override
            public void onFailure(Call<RecommendationResponse> call, Throwable t) {
                result.setValue(new ArrayList<>());
            }
        });

        return result;
    }

    // latest
    public LiveData<MangaPage> getLatestMangaPage(int limit, int offset) {
        MutableLiveData<MangaPage> result = new MutableLiveData<>();

        api.getLatestManga(
                "project", true, "latest", "desc", offset, limit
        ).enqueue(new Callback<MangaResponse>() {
            @Override
            public void onResponse(Call<MangaResponse> call,
                                   Response<MangaResponse> response) {

                result.setValue(
                        response.isSuccessful() && response.body() != null &&
                                response.body().getData() != null
                                ? new MangaPage(
                                response.body().getData(),
                                response.body().hasNext()
                        )
                                : new MangaPage(new ArrayList<>(), false)
                );
            }

            @Override
            public void onFailure(Call<MangaResponse> call, Throwable t) {
                result.setValue(new MangaPage(new ArrayList<>(), false));
            }
        });

        return result;
    }

    // latest list
    public LiveData<List<MangaModel>> getLatestMangaList(int limit, int offset) {
        MutableLiveData<List<MangaModel>> result = new MutableLiveData<>();

        api.getLatestManga(
                "project", true, "latest", "desc", offset, limit
        ).enqueue(new Callback<MangaResponse>() {
            @Override
            public void onResponse(Call<MangaResponse> call,
                                   Response<MangaResponse> response) {

                result.setValue(
                        response.isSuccessful() && response.body() != null &&
                                response.body().getData() != null
                                ? response.body().getData()
                                : new ArrayList<>()
                );
            }

            @Override
            public void onFailure(Call<MangaResponse> call, Throwable t) {
                result.setValue(new ArrayList<>());
            }
        });

        return result;
    }

    // search + genre
    public LiveData<MangaPage> searchManga(
            String q,
            int limit,
            int offset,
            List<String> genreIds,
            List<String> statuses) {

        MutableLiveData<MangaPage> result = new MutableLiveData<>();

        String genre = genreIds != null && !genreIds.isEmpty()
                ? String.join(",", genreIds)
                : null;

        api.getMangaByGenre(
                q, genre, null, "latest", "desc", offset, limit
        ).enqueue(new Callback<MangaResponse>() {
            @Override
            public void onResponse(Call<MangaResponse> call,
                                   Response<MangaResponse> response) {

                result.setValue(
                        response.isSuccessful() && response.body() != null &&
                                response.body().getData() != null
                                ? new MangaPage(
                                response.body().getData(),
                                response.body().hasNext()
                        )
                                : new MangaPage(new ArrayList<>(), false)
                );
            }

            @Override
            public void onFailure(Call<MangaResponse> call, Throwable t) {
                result.setValue(new MangaPage(new ArrayList<>(), false));
            }
        });

        return result;
    }

    // ambil genre
    public LiveData<List<TagModel>> getGenres() {
        MutableLiveData<List<TagModel>> result = new MutableLiveData<>();

        api.searchManga(null, 0, 100).enqueue(new Callback<MangaResponse>() {
            @Override
            public void onResponse(Call<MangaResponse> call,
                                   Response<MangaResponse> response) {

                Map<String, String> genres = new HashMap<>();

                if (response.isSuccessful() && response.body() != null &&
                        response.body().getData() != null) {

                    for (MangaModel manga : response.body().getData()) {
                        if (manga.getTaxonomy() == null) continue;

                        List<MangaModel.TaxonomyItem> list =
                                manga.getTaxonomy().get("Genre");

                        if (list == null) continue;

                        for (MangaModel.TaxonomyItem genre : list) {
                            if (genre != null &&
                                    genre.getSlug() != null &&
                                    genre.getName() != null) {

                                genres.put(
                                        genre.getSlug(),
                                        genre.getName()
                                );
                            }
                        }
                    }
                }

                List<TagModel> data = new ArrayList<>();

                for (Map.Entry<String, String> e : genres.entrySet())
                    data.add(new TagModel(e.getKey(), e.getValue()));

                data.sort(Comparator.comparing(
                        TagModel::getName,
                        String.CASE_INSENSITIVE_ORDER
                ));

                result.setValue(data);
            }

            @Override
            public void onFailure(Call<MangaResponse> call, Throwable t) {
                result.setValue(new ArrayList<>());
            }
        });

        return result;
    }

    // popular
    public LiveData<List<MangaModel>> getPopularMangaList(int limit, int offset) {
        MutableLiveData<List<MangaModel>> result = new MutableLiveData<>();

        api.getPopularManga("all_time", limit)
                .enqueue(new Callback<MangaResponse>() {
                    @Override
                    public void onResponse(
                            Call<MangaResponse> call,
                            Response<MangaResponse> response) {

                        result.setValue(
                                response.isSuccessful() && response.body() != null &&
                                        response.body().getData() != null
                                        ? response.body().getData()
                                        : new ArrayList<>()
                        );
                    }

                    @Override
                    public void onFailure(Call<MangaResponse> call, Throwable t) {
                        result.setValue(new ArrayList<>());
                    }
                });

        return result;
    }

    // detail manga
    public LiveData<MangaModel> getMangaDetail(String id) {
        MutableLiveData<MangaModel> result = new MutableLiveData<>();

        api.getMangaDetail(id)
                .enqueue(new Callback<MangaDetailResponse>() {
                    @Override
                    public void onResponse(
                            Call<MangaDetailResponse> call,
                            Response<MangaDetailResponse> response) {

                        result.setValue(
                                response.isSuccessful() && response.body() != null
                                        ? response.body().getData()
                                        : null
                        );
                    }

                    @Override
                    public void onFailure(
                            Call<MangaDetailResponse> call, Throwable t) {
                        result.setValue(null);
                    }
                });

        return result;
    }
}