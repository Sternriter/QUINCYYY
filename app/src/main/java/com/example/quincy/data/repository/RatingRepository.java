package com.example.quincy.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.quincy.data.API.ApiService;

public class RatingRepository {

    private final ApiService api;

    public RatingRepository(ApiService api) {
        this.api = api;
    }

    public LiveData<String> getMangaRating(
            String mangaId
    ) {

        MutableLiveData<String> result =
                new MutableLiveData<>();

        result.setValue("N/A");

        return result;
    }
}