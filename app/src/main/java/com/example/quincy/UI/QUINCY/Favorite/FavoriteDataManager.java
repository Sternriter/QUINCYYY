
package com.example.quincy.UI.QUINCY.Favorite;

import android.content.Context;

import androidx.lifecycle.LifecycleOwner;

import com.example.quincy.data.model.MangaModel;
import com.example.quincy.data.repository.GuestFavoriteRepository;
import com.example.quincy.data.supabase.FavoriteRepository;
import com.example.quincy.data.supabase.SupabaseSession;
import com.example.quincy.viewmodel.MangaViewModel;

import java.util.ArrayList;
import java.util.List;

public class FavoriteDataManager {

    public interface FavoriteDataCallback {
        void onSuccess(List<MangaModel> favorites);
        void onError(String message);
    }

    public void loadFavorites(
            Context context,
            LifecycleOwner lifecycleOwner,
            MangaViewModel mangaViewModel,
            FavoriteDataCallback callback
    ) {
        if (SupabaseSession.isLoggedIn(context)) {

            FavoriteRepository.getFavorites(
                    context,
                    new FavoriteRepository.FavoriteListCallback() {

                        @Override
                        public void onSuccess(List<String> mangaIds) {
                            loadMangaDetails(
                                    mangaIds,
                                    lifecycleOwner,
                                    mangaViewModel,
                                    callback
                            );
                        }

                        @Override
                        public void onError(String message) {
                            callback.onError(message);
                        }
                    }
            );

        } else if (SupabaseSession.isGuestMode(context)) {

            List<MangaModel> favorites =
                    GuestFavoriteRepository.getAllFavorites(context);

            callback.onSuccess(
                    favorites != null
                            ? favorites
                            : new ArrayList<>()
            );

        } else {
            callback.onSuccess(new ArrayList<>());
        }
    }

    private void loadMangaDetails(
            List<String> mangaIds,
            LifecycleOwner lifecycleOwner,
            MangaViewModel mangaViewModel,
            FavoriteDataCallback callback
    ) {
        if (mangaIds == null || mangaIds.isEmpty()) {
            callback.onSuccess(new ArrayList<>());
            return;
        }

        List<MangaModel> results = new ArrayList<>();

        for (int i = 0; i < mangaIds.size(); i++) {
            results.add(null);
        }

        boolean[] received = new boolean[mangaIds.size()];
        boolean[] finished = {false};
        int[] completed = {0};

        for (int i = 0; i < mangaIds.size(); i++) {

            final int index = i;
            String mangaId = mangaIds.get(i);

            mangaViewModel.getMangaDetail(mangaId)
                    .observe(lifecycleOwner, manga -> {

                        if (finished[0]) return;

                        if (manga != null) {
                            results.set(index, manga);
                        }

                        if (!received[index]) {
                            received[index] = true;
                            completed[0]++;
                        }

                        if (completed[0] >= mangaIds.size()) {

                            finished[0] = true;

                            List<MangaModel> favorites =
                                    new ArrayList<>();

                            for (MangaModel item : results) {
                                if (item != null) {
                                    favorites.add(item);
                                }
                            }

                            callback.onSuccess(favorites);
                        }
                    });
        }
    }
}
