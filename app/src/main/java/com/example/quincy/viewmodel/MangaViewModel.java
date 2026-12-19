package com.example.quincy.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.quincy.data.API.ApiClient;
import com.example.quincy.data.API.ApiService;
import com.example.quincy.data.model.MangaModel;
import com.example.quincy.data.model.MangaPage;
import com.example.quincy.data.model.TagModel;
import com.example.quincy.data.repository.MangaRepository;

import java.util.ArrayList;
import java.util.List;

public class MangaViewModel extends ViewModel {

    private final MangaRepository mangaRepository;

    private List<String> selectedGenreIds = new ArrayList<>();
    private List<String> selectedStatuses = new ArrayList<>();

    public MangaViewModel() {
        ApiService api = ApiClient.getClient()
                .create(ApiService.class);

        mangaRepository = new MangaRepository(api);
    }

    // home
    public LiveData<List<MangaModel>> getHomeRecommendations() {
        return mangaRepository.getHomeRecommendations();
    }

    // latest
    public LiveData<List<MangaModel>> getLatestMangaList(
            int limit, int offset) {
        return mangaRepository.getLatestMangaList(limit, offset);
    }

    public LiveData<MangaPage> getLatestMangaPage(
            int limit, int offset) {
        return mangaRepository.getLatestMangaPage(limit, offset);
    }

    // popular
    public LiveData<List<MangaModel>> getPopularMangaList(
            int limit, int offset) {
        return mangaRepository.getPopularMangaList(limit, offset);
    }

    // search
    public LiveData<MangaPage> searchManga(
            String query, int limit, int offset) {
        return mangaRepository.searchManga(
                query,
                limit,
                offset,
                selectedGenreIds,
                selectedStatuses
        );
    }

    // ambil genre
    public LiveData<List<TagModel>> getGenres() {
        return mangaRepository.getGenres();
    }

    // reload genre
    public LiveData<List<TagModel>> reloadGenres() {
        return mangaRepository.getGenres();
    }

    // cek filter aktif
    public boolean hasActiveFilter() {
        return !selectedGenreIds.isEmpty()
                || !selectedStatuses.isEmpty();
    }

    // ambil genre
    public List<String> getSelectedGenreIds() {
        return selectedGenreIds;
    }

    // simpan genre
    public void setSelectedGenreIds(List<String> ids) {
        selectedGenreIds = ids != null
                ? new ArrayList<>(ids)
                : new ArrayList<>();
    }

    // ambil status
    public List<String> getSelectedStatuses() {
        return selectedStatuses;
    }

    // simpan status
    public void setSelectedStatuses(List<String> statuses) {
        selectedStatuses = statuses != null
                ? new ArrayList<>(statuses)
                : new ArrayList<>();
    }

    // reset seluruh filter pencarian
    public void clearFilters() {
        selectedGenreIds.clear();
        selectedStatuses.clear();
    }

    // detail
    public LiveData<MangaModel> getMangaDetail(String mangaId) {
        return mangaRepository.getMangaDetail(mangaId);
    }
}