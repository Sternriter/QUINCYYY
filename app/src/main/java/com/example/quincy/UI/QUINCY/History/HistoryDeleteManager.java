
package com.example.quincy.UI.QUINCY.History;

import android.content.Context;

import com.example.quincy.data.repository.GuestHistoryRepository;
import com.example.quincy.data.supabase.HistoryRepository;
import com.example.quincy.data.supabase.SupabaseSession;

import java.util.ArrayList;
import java.util.List;

public class HistoryDeleteManager {

    public interface DeleteCallback {
        void onComplete(int successCount, List<String> errors);
    }

    public void deleteSelectedHistory(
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
        // Semua penghapusan selesai.
        if (index >= mangaIds.size()) {
            callback.onComplete(successCount, errors);
            return;
        }

        String mangaId = mangaIds.get(index);

        HistoryRepository.HistoryCallback historyCallback =
                new HistoryRepository.HistoryCallback() {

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
                };

        if (SupabaseSession.isLoggedIn(context)) {

            HistoryRepository.deleteHistory(
                    context,
                    mangaId,
                    historyCallback
            );

        } else if (SupabaseSession.isGuestMode(context)) {

            GuestHistoryRepository.deleteHistory(
                    context,
                    mangaId,
                    historyCallback
            );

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
