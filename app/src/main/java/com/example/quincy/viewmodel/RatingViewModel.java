package com.example.quincy.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.quincy.data.API.ApiClient;
import com.example.quincy.data.API.ApiService;
import com.example.quincy.data.repository.RatingRepository;

public class RatingViewModel extends ViewModel {

    private final RatingRepository ratingRepository;

    public RatingViewModel() {

        ApiService apiService =
                ApiClient.getClient()
                        .create(ApiService.class);

        ratingRepository =
                new RatingRepository(apiService);
    }

    // rating mangadex e
    public LiveData<String> getMangaRating(
            String mangaId
    ) {

        return ratingRepository.getMangaRating(
                mangaId
        );
    }
}