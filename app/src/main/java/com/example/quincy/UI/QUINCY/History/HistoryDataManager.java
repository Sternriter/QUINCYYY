
package com.example.quincy.UI.QUINCY.History;

import android.content.Context;

import androidx.lifecycle.LifecycleOwner;

import com.example.quincy.data.model.MangaModel;
import com.example.quincy.data.supabase.HistoryRepository;
import com.example.quincy.data.supabase.SupabaseSession;
import com.example.quincy.data.repository.GuestHistoryRepository;
import com.example.quincy.viewmodel.MangaViewModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HistoryDataManager {

    public interface HistoryDataCallback {
        void onSuccess(
                List<MangaModel> mangaList,
                Map<String, HistoryRepository.HistoryItem> historyMap
        );

        void onError(String message);
    }

    public void loadHistory(
            Context context,
            LifecycleOwner lifecycleOwner,
            MangaViewModel mangaViewModel,
            HistoryDataCallback callback
    ) {
        if (SupabaseSession.isLoggedIn(context)) {

            HistoryRepository.getHistory(
                    context,
                    createHistoryCallback(
                            lifecycleOwner,
                            mangaViewModel,
                            callback
                    )
            );

        } else if (SupabaseSession.isGuestMode(context)) {

            GuestHistoryRepository.getHistory(
                    context,
                    createHistoryCallback(
                            lifecycleOwner,
                            mangaViewModel,
                            callback
                    )
            );

        } else {
            callback.onSuccess(
                    new ArrayList<>(),
                    new LinkedHashMap<>()
            );
        }
    }

    private HistoryRepository.HistoryListCallback createHistoryCallback(
            LifecycleOwner lifecycleOwner,
            MangaViewModel mangaViewModel,
            HistoryDataCallback callback
    ) {
        return new HistoryRepository.HistoryListCallback() {

            @Override
            public void onSuccess(
                    List<HistoryRepository.HistoryItem> items
            ) {
                processHistory(
                        items,
                        lifecycleOwner,
                        mangaViewModel,
                        callback
                );
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        };
    }

    private void processHistory(
            List<HistoryRepository.HistoryItem> historyItems,
            LifecycleOwner lifecycleOwner,
            MangaViewModel mangaViewModel,
            HistoryDataCallback callback
    ) {
        if (historyItems == null || historyItems.isEmpty()) {
            callback.onSuccess(
                    new ArrayList<>(),
                    new LinkedHashMap<>()
            );
            return;
        }

        // Salin daftar agar tidak mengubah data asli dari repository.
        List<HistoryRepository.HistoryItem> sortedHistory =
                new ArrayList<>(historyItems);

        // Urutkan dari riwayat paling baru.
        Collections.sort(
                sortedHistory,
                (first, second) -> {
                    String dateFirst = first.updatedAt == null
                            ? ""
                            : first.updatedAt;

                    String dateSecond = second.updatedAt == null
                            ? ""
                            : second.updatedAt;

                    return dateSecond.compareTo(dateFirst);
                }
        );

        Map<String, HistoryRepository.HistoryItem> historyMap =
                new LinkedHashMap<>();

        List<HistoryRepository.HistoryItem> uniqueHistory =
                new ArrayList<>();

        // Ambil satu riwayat terbaru untuk setiap manga.
        for (HistoryRepository.HistoryItem item : sortedHistory) {

            if (item.mangaId == null ||
                    item.mangaId.trim().isEmpty()) {
                continue;
            }

            if (!historyMap.containsKey(item.mangaId)) {
                historyMap.put(item.mangaId, item);
                uniqueHistory.add(item);
            }
        }

        if (uniqueHistory.isEmpty()) {
            callback.onSuccess(
                    new ArrayList<>(),
                    historyMap
            );
            return;
        }

        loadMangaDetails(
                uniqueHistory,
                historyMap,
                lifecycleOwner,
                mangaViewModel,
                callback
        );
    }

    private void loadMangaDetails(
            List<HistoryRepository.HistoryItem> historyItems,
            Map<String, HistoryRepository.HistoryItem> historyMap,
            LifecycleOwner lifecycleOwner,
            MangaViewModel mangaViewModel,
            HistoryDataCallback callback
    ) {
        int total = historyItems.size();

        List<MangaModel> result = new ArrayList<>(
                Collections.nCopies(total, null)
        );

        boolean[] received = new boolean[total];
        boolean[] finished = {false};
        int[] completed = {0};

        for (int i = 0; i < total; i++) {

            final int index = i;

            HistoryRepository.HistoryItem item =
                    historyItems.get(i);

            mangaViewModel.getMangaDetail(item.mangaId)
                    .observe(lifecycleOwner, manga -> {

                        if (finished[0]) return;

                        if (manga != null) {
                            result.set(index, manga);
                        }

                        if (!received[index]) {
                            received[index] = true;
                            completed[0]++;
                        }

                        if (completed[0] >= total) {

                            finished[0] = true;

                            List<MangaModel> finalList =
                                    new ArrayList<>();

                            for (MangaModel mangaModel : result) {
                                if (mangaModel != null) {
                                    finalList.add(mangaModel);
                                }
                            }

                            callback.onSuccess(
                                    finalList,
                                    historyMap
                            );
                        }
                    });
        }
    }
}
