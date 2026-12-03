
package com.example.quincy.UI.QUINCY.Favorite;

import android.content.Context;

import com.example.quincy.data.repository.GuestFavoriteRepository;
import com.example.quincy.data.supabase.FavoriteRepository;
import com.example.quincy.data.supabase.SupabaseSession;

import java.util.ArrayList;
import java.util.List;

public class FavoriteDeleteManager {

    public interface DeleteCallback {
        void onComplete(int successCount, List<String> errors);
    }

    public void deleteSelectedFavorites(
            Context context,
            List<String> mangaIds,
            DeleteCallback callback
    ) {
        List<String> errors = new ArrayList<>();

        deleteNext(
                context.getApplicationContext(),
                mangaIds,
                0,
                0,
                errors,
                callback
        );
    }

    private void deleteNext(
            Context context,
            List<String> mangaIds,
            int index,
            int successCount,
            List<String> errors,
            DeleteCallback callback
    ) {
        if (index >= mangaIds.size()) {
            callback.onComplete(successCount, errors);
            return;
        }

        String mangaId = mangaIds.get(index);

        if (SupabaseSession.isLoggedIn(context)) {

            FavoriteRepository.removeFavorite(
                    context,
                    mangaId,
                    new FavoriteRepository.FavoriteCallback() {

                        @Override
                        public void onSuccess() {
                            deleteNext(
                                    context,
                                    mangaIds,
                                    index + 1,
                                    successCount + 1,
                                    errors,
                                    callback
                            );
                        }

                        @Override
                        public void onError(String message) {
                            errors.add(message);

                            deleteNext(
                                    context,
                                    mangaIds,
                                    index + 1,
                                    successCount,
                                    errors,
                                    callback
                            );
                        }
                    }
            );

        } else if (SupabaseSession.isGuestMode(context)) {

            try {
                GuestFavoriteRepository.removeFavorite(
                        context,
                        mangaId
                );

                deleteNext(
                        context,
                        mangaIds,
                        index + 1,
                        successCount + 1,
                        errors,
                        callback
                );

            } catch (Exception e) {

                errors.add(e.getMessage() != null
                        ? e.getMessage()
                        : "Gagal menghapus favorit");

                deleteNext(
                        context,
                        mangaIds,
                        index + 1,
                        successCount,
                        errors,
                        callback
                );
            }

        } else {

            errors.add("Sesi pengguna tidak ditemukan");

            deleteNext(
                    context,
                    mangaIds,
                    index + 1,
                    successCount,
                    errors,
                    callback
            );
        }
    }
}
