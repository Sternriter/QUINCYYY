
package com.example.quincy.data.repository;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.quincy.data.supabase.HistoryRepository;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class GuestHistoryRepository {

    private static final String PREF_NAME = "QuincyGuestHistory";
    private static final String KEY_HISTORY = "history";

    private static SharedPreferences getPreferences(Context context) {
        return context.getApplicationContext().getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );
    }

    // Mengambil seluruh data history lokal
    private static JSONArray getHistoryData(Context context) {
        String json = getPreferences(context)
                .getString(KEY_HISTORY, "[]");

        try {
            return new JSONArray(json);
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    // Menyimpan perubahan history
    private static void saveData(Context context, JSONArray data) {
        boolean success = getPreferences(context)
                .edit()
                .putString(KEY_HISTORY, data.toString())
                .commit();

        if (!success) {
            throw new IllegalStateException("Gagal menyimpan history Guest.");
        }
    }

    // Mencari data berdasarkan manga dan chapter
    private static int findHistory(
            JSONArray data,
            String mangaId,
            String chapterId
    ) {
        for (int i = 0; i < data.length(); i++) {
            JSONObject item = data.optJSONObject(i);

            if (item == null) continue;

            if (mangaId.equals(item.optString("manga_id"))
                    && chapterId.equals(item.optString("chapter_id"))) {
                return i;
            }
        }

        return -1;
    }

    // Menyimpan history chapter
    public static void saveHistory(
            Context context,
            String mangaId,
            String chapterId,
            String chapterNumber,
            HistoryRepository.HistoryCallback callback
    ) {
        if (mangaId == null || mangaId.trim().isEmpty()
                || chapterId == null || chapterId.trim().isEmpty()) {
            postHistoryError(callback, "Manga ID atau Chapter ID tidak valid.");
            return;
        }

        try {
            JSONArray data = getHistoryData(context);

            int index = findHistory(data, mangaId, chapterId);

            JSONObject item;

            if (index >= 0) {
                // Update data lama tanpa mereset halaman
                item = data.getJSONObject(index);
            } else {
                // Membuat history baru
                item = new JSONObject();
                item.put("manga_id", mangaId);
                item.put("chapter_id", chapterId);
                item.put("page", 1);
                data.put(item);
            }

            item.put("chapter_number", chapterNumber);
            item.put("updated_at", getCurrentTime());

            saveData(context, data);

            if (callback != null) {
                callback.onSuccess();
            }

        } catch (Exception e) {
            postHistoryError(callback, e.getMessage());
        }
    }

    // Mengambil seluruh history
    public static void getHistory(
            Context context,
            HistoryRepository.HistoryListCallback callback
    ) {
        try {
            JSONArray data = getHistoryData(context);

            List<HistoryRepository.HistoryItem> items =
                    new ArrayList<>();

            for (int i = 0; i < data.length(); i++) {
                JSONObject obj = data.optJSONObject(i);

                if (obj != null) {
                    items.add(
                            new HistoryRepository.HistoryItem(obj)
                    );
                }
            }

            // Urutkan berdasarkan waktu terbaru
            Collections.sort(items, (a, b) ->
                    String.valueOf(b.updatedAt)
                            .compareTo(String.valueOf(a.updatedAt))
            );

            if (callback != null) {
                callback.onSuccess(items);
            }

        } catch (Exception e) {
            if (callback != null) {
                callback.onError(e.getMessage());
            }
        }
    }

    // Mengambil posisi halaman terakhir
    public static void getReadingProgress(
            Context context,
            String mangaId,
            String chapterId,
            HistoryRepository.PageCallback callback
    ) {
        try {
            JSONArray data = getHistoryData(context);

            int index = findHistory(data, mangaId, chapterId);

            int page = 1;

            if (index >= 0) {
                page = data.getJSONObject(index).optInt("page", 1);
            }

            if (callback != null) {
                callback.onSuccess(Math.max(1, page));
            }

        } catch (Exception e) {
            if (callback != null) {
                callback.onError(e.getMessage());
            }
        }
    }

    // Menyimpan posisi halaman terakhir
    public static void saveReadingProgress(
            Context context,
            String mangaId,
            String chapterId,
            int page,
            HistoryRepository.ProgressCallback callback
    ) {
        try {
            JSONArray data = getHistoryData(context);

            int index = findHistory(data, mangaId, chapterId);

            if (index < 0) {
                if (callback != null) {
                    callback.onError("History chapter tidak ditemukan.");
                }
                return;
            }

            JSONObject item = data.getJSONObject(index);

            item.put("page", Math.max(1, page));

            saveData(context, data);

            if (callback != null) {
                callback.onSuccess();
            }

        } catch (Exception e) {
            if (callback != null) {
                callback.onError(e.getMessage());
            }
        }
    }

    // Menghapus riwayat untuk satu manga beserta semua chapter-nya
    public static void deleteHistory(
            Context context,
            String mangaId,
            HistoryRepository.HistoryCallback callback
    ) {
        if (mangaId == null || mangaId.trim().isEmpty()) {
            postHistoryError(callback, "Manga ID tidak valid.");
            return;
        }

        try {
            JSONArray data = getHistoryData(context);
            JSONArray updatedData = new JSONArray();

            for (int i = 0; i < data.length(); i++) {
                JSONObject item = data.optJSONObject(i);

                if (item == null) continue;

                if (!mangaId.equals(item.optString("manga_id"))) {
                    updatedData.put(item);
                }
            }

            saveData(context, updatedData);

            if (callback != null) {
                callback.onSuccess();
            }

        } catch (Exception e) {
            postHistoryError(callback, e.getMessage());
        }
    }

    // Menghapus seluruh history Guest
    public static void clearHistory(Context context) {
        getPreferences(context)
                .edit()
                .remove(KEY_HISTORY)
                .commit();
    }

    // Waktu UTC
    private static String getCurrentTime() {
        SimpleDateFormat format = new SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                Locale.US
        );

        format.setTimeZone(TimeZone.getTimeZone("UTC"));

        return format.format(new Date());
    }

    private static void postHistoryError(
            HistoryRepository.HistoryCallback callback,
            String message
    ) {
        if (callback != null) {
            callback.onError(
                    message == null ? "Terjadi kesalahan." : message
            );
        }
    }
}
