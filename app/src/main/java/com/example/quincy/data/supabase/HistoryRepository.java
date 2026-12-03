
package com.example.quincy.data.supabase;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class HistoryRepository {

    private static final Handler handler =
            new Handler(Looper.getMainLooper());

    private static final MediaType JSON =
            MediaType.parse("application/json; charset=utf-8");

    public interface HistoryCallback {
        void onSuccess();
        void onError(String message);
    }

    public interface PageCallback {
        void onSuccess(int page);
        void onError(String message);
    }

    public interface ProgressCallback {
        void onSuccess();
        void onError(String message);
    }

    public static class HistoryItem {
        public String id;
        public String mangaId;
        public String chapterId;
        public String chapterNumber;
        public int page;
        public String updatedAt;

        public HistoryItem(JSONObject obj) {
            this.id = obj.optString("id");
            this.mangaId = obj.optString("manga_id");
            this.chapterId = obj.optString("chapter_id");
            this.chapterNumber = obj.optString("chapter_number");
            this.page = obj.optInt("page", 1);
            this.updatedAt = obj.optString("updated_at");
        }
    }

    // Data riwayat untuk halaman History
    public interface HistoryListCallback {
        void onSuccess(List<HistoryItem> items);
        void onError(String message);
    }

    // =====================================
    // SIMPAN HISTORY
    // =====================================

    public static void saveHistory(
            Context context,
            String mangaId,
            String chapterId,
            String chapterNumber,
            HistoryCallback callback
    ) {

        if (mangaId == null || mangaId.trim().isEmpty()
                || chapterId == null || chapterId.trim().isEmpty()) {
            postError(callback, "Manga ID atau Chapter ID tidak valid.");
            return;
        }

        String userId = SupabaseSession.getUserId(context);
        String token = SupabaseSession.getAccessToken(context);

        if (userId == null || token == null) {
            postError(callback, "Silakan login terlebih dahulu.");
            return;
        }

        try {
            String filter = "?select=id"
                    + "&user_id=eq." + encode(userId)
                    + "&manga_id=eq." + encode(mangaId)
                    + "&chapter_id=eq." + encode(chapterId);

            Request request = SupabaseClient
                    .createAuthenticatedRequest(
                            "/rest/v1/history" + filter, token)
                    .get()
                    .build();

            SupabaseClient.getClient().newCall(request)
                    .enqueue(new Callback() {

                        @Override
                        public void onFailure(Call call, IOException e) {
                            postError(callback, e.getMessage());
                        }

                        @Override
                        public void onResponse(
                                Call call,
                                Response response
                        ) throws IOException {

                            String result = response.body() != null
                                    ? response.body().string() : "";

                            boolean success = response.isSuccessful();
                            response.close();

                            if (!success) {
                                postError(callback, result);
                                return;
                            }

                            try {
                                JSONArray array = new JSONArray(result);

                                JSONObject data = new JSONObject();
                                data.put("chapter_number", chapterNumber);
                                data.put("updated_at", getCurrentTime());

                                String endpoint = "/rest/v1/history"
                                        + "?user_id=eq." + encode(userId)
                                        + "&manga_id=eq." + encode(mangaId)
                                        + "&chapter_id=eq." + encode(chapterId);

                                if (array.length() > 0) {

                                    updateHistory(
                                            endpoint,
                                            token,
                                            data,
                                            callback
                                    );

                                } else {

                                    data.put("user_id", userId);
                                    data.put("manga_id", mangaId);
                                    data.put("chapter_id", chapterId);
                                    data.put("page", 1);

                                    insertHistory(token, data, callback);
                                }

                            } catch (Exception e) {
                                postError(callback, e.getMessage());
                            }
                        }
                    });

        } catch (Exception e) {
            postError(callback, e.getMessage());
        }
    }

    // =====================================
    // AMBIL SEMUA RIWAYAT USER
    // =====================================

    public static void getHistory(
            Context context,
            HistoryListCallback callback
    ) {

        String userId = SupabaseSession.getUserId(context);
        String token = SupabaseSession.getAccessToken(context);

        if (userId == null || token == null) {
            postHistoryError(callback, "Silakan login terlebih dahulu.");
            return;
        }

        try {
            String endpoint = "/rest/v1/history"
                    + "?select=id,manga_id,chapter_id,chapter_number,page,updated_at"
                    + "&user_id=eq." + encode(userId)
                    + "&order=updated_at.desc";

            Request request = SupabaseClient
                    .createAuthenticatedRequest(endpoint, token)
                    .get()
                    .build();

            SupabaseClient.getClient().newCall(request)
                    .enqueue(new Callback() {

                        @Override
                        public void onFailure(Call call, IOException e) {
                            postHistoryError(callback, e.getMessage());
                        }

                        @Override
                        public void onResponse(
                                Call call,
                                Response response
                        ) throws IOException {

                            String result = response.body() != null
                                    ? response.body().string() : "";

                            boolean success = response.isSuccessful();
                            response.close();

                            if (!success) {
                                postHistoryError(callback, result);
                                return;
                            }

                            try {
                                JSONArray array = new JSONArray(result);
                                List<HistoryItem> items = new ArrayList<>();
                                for (int i = 0; i < array.length(); i++) {
                                    items.add(new HistoryItem(array.getJSONObject(i)));
                                }

                                if (callback != null) {
                                    handler.post(() ->
                                            callback.onSuccess(items));
                                }

                            } catch (Exception e) {
                                postHistoryError(callback, e.getMessage());
                            }
                        }
                    });

        } catch (Exception e) {
            postHistoryError(callback, e.getMessage());
        }
    }

    // =====================================
    // HAPUS RIWAYAT SATU MANGA
    // =====================================

    public static void deleteHistory(
            Context context,
            String mangaId,
            HistoryCallback callback
    ) {

        String userId = SupabaseSession.getUserId(context);
        String token = SupabaseSession.getAccessToken(context);

        if (userId == null || token == null) {
            postError(callback, "Silakan login terlebih dahulu.");
            return;
        }

        if (mangaId == null || mangaId.trim().isEmpty()) {
            postError(callback, "Manga ID tidak valid.");
            return;
        }

        try {
            // Hapus seluruh chapter milik manga ini untuk user yang sedang login.
            String endpoint = "/rest/v1/history"
                    + "?user_id=eq." + encode(userId)
                    + "&manga_id=eq." + encode(mangaId);

            Request request = SupabaseClient
                    .createAuthenticatedRequest(endpoint, token)
                    .addHeader("Prefer", "return=minimal")
                    .delete()
                    .build();

            executeHistoryRequest(request, callback);

        } catch (Exception e) {
            postError(callback, e.getMessage());
        }
    }

    // =====================================
    // INSERT HISTORY BARU
    // =====================================

    private static void insertHistory(
            String token,
            JSONObject json,
            HistoryCallback callback
    ) {

        RequestBody body = RequestBody.create(
                json.toString(), JSON);

        Request request = SupabaseClient
                .createAuthenticatedRequest(
                        "/rest/v1/history", token)
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=minimal")
                .post(body)
                .build();

        executeHistoryRequest(request, callback);
    }

    // =====================================
    // UPDATE HISTORY TANPA RESET PAGE
    // =====================================

    private static void updateHistory(
            String endpoint,
            String token,
            JSONObject json,
            HistoryCallback callback
    ) {

        RequestBody body = RequestBody.create(
                json.toString(), JSON);

        Request request = SupabaseClient
                .createAuthenticatedRequest(endpoint, token)
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=minimal")
                .patch(body)
                .build();

        executeHistoryRequest(request, callback);
    }

    private static void executeHistoryRequest(
            Request request,
            HistoryCallback callback
    ) {

        SupabaseClient.getClient().newCall(request)
                .enqueue(new Callback() {

                    @Override
                    public void onFailure(Call call, IOException e) {
                        postError(callback, e.getMessage());
                    }

                    @Override
                    public void onResponse(
                            Call call,
                            Response response
                    ) throws IOException {

                        String result = response.body() != null
                                ? response.body().string() : "";

                        boolean success = response.isSuccessful();
                        response.close();

                        if (success) {
                            if (callback != null) {
                                handler.post(callback::onSuccess);
                            }
                        } else {
                            postError(callback, result);
                        }
                    }
                });
    }

    // =====================================
    // AMBIL POSISI HALAMAN TERAKHIR
    // =====================================

    public static void getReadingProgress(
            Context context,
            String mangaId,
            String chapterId,
            PageCallback callback
    ) {

        String userId = SupabaseSession.getUserId(context);
        String token = SupabaseSession.getAccessToken(context);

        if (userId == null || token == null) {
            postPageError(callback, "Sesi login tidak ditemukan.");
            return;
        }

        try {
            String endpoint = "/rest/v1/history?select=page"
                    + "&user_id=eq." + encode(userId)
                    + "&manga_id=eq." + encode(mangaId)
                    + "&chapter_id=eq." + encode(chapterId);

            Request request = SupabaseClient
                    .createAuthenticatedRequest(endpoint, token)
                    .get()
                    .build();

            SupabaseClient.getClient().newCall(request)
                    .enqueue(new Callback() {

                        @Override
                        public void onFailure(Call call, IOException e) {
                            postPageError(callback, e.getMessage());
                        }

                        @Override
                        public void onResponse(
                                Call call,
                                Response response
                        ) throws IOException {

                            String result = response.body() != null
                                    ? response.body().string() : "";

                            boolean success = response.isSuccessful();
                            response.close();

                            if (!success) {
                                postPageError(callback, result);
                                return;
                            }

                            int page = 1;

                            try {
                                JSONArray array = new JSONArray(result);

                                if (array.length() > 0) {
                                    page = array.getJSONObject(0)
                                            .optInt("page", 1);
                                }
                            } catch (Exception ignored) {
                            }

                            final int savedPage = Math.max(1, page);

                            if (callback != null) {
                                handler.post(() ->
                                        callback.onSuccess(savedPage));
                            }
                        }
                    });

        } catch (Exception e) {
            postPageError(callback, e.getMessage());
        }
    }

    // =====================================
    // SIMPAN POSISI HALAMAN
    // =====================================

    public static void saveReadingProgress(
            Context context,
            String mangaId,
            String chapterId,
            int page,
            ProgressCallback callback
    ) {

        String userId = SupabaseSession.getUserId(context);
        String token = SupabaseSession.getAccessToken(context);

        if (userId == null || token == null) {
            postProgressError(callback, "Sesi login tidak ditemukan.");
            return;
        }

        try {
            String endpoint = "/rest/v1/history"
                    + "?user_id=eq." + encode(userId)
                    + "&manga_id=eq." + encode(mangaId)
                    + "&chapter_id=eq." + encode(chapterId);

            JSONObject json = new JSONObject();
            json.put("page", Math.max(1, page));
            json.put("updated_at", getCurrentTime());

            RequestBody body = RequestBody.create(
                    json.toString(), JSON);

            Request request = SupabaseClient
                    .createAuthenticatedRequest(endpoint, token)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Prefer", "return=minimal")
                    .patch(body)
                    .build();

            SupabaseClient.getClient().newCall(request)
                    .enqueue(new Callback() {

                        @Override
                        public void onFailure(Call call, IOException e) {
                            postProgressError(callback, e.getMessage());
                        }

                        @Override
                        public void onResponse(
                                Call call,
                                Response response
                        ) throws IOException {

                            String result = response.body() != null
                                    ? response.body().string() : "";

                            boolean success = response.isSuccessful();
                            response.close();

                            if (callback != null) {
                                handler.post(() -> {
                                    if (success) {
                                        callback.onSuccess();
                                    } else {
                                        callback.onError(result);
                                    }
                                });
                            }
                        }
                    });

        } catch (Exception e) {
            postProgressError(callback, e.getMessage());
        }
    }

    // =====================================
    // UTILITAS
    // =====================================

    private static String encode(String value) throws Exception {
        return URLEncoder.encode(
                value, StandardCharsets.UTF_8.name());
    }

    private static String getCurrentTime() {
        SimpleDateFormat format = new SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                Locale.US
        );

        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        return format.format(new Date());
    }

    private static void postError(
            HistoryCallback callback,
            String message
    ) {
        if (callback != null) {
            handler.post(() -> callback.onError(
                    message == null ? "Terjadi kesalahan." : message
            ));
        }
    }

    private static void postPageError(
            PageCallback callback,
            String message
    ) {
        if (callback != null) {
            handler.post(() -> callback.onError(
                    message == null ? "Terjadi kesalahan." : message
            ));
        }
    }

    private static void postProgressError(
            ProgressCallback callback,
            String message
    ) {
        if (callback != null) {
            handler.post(() -> callback.onError(
                    message == null ? "Terjadi kesalahan." : message
            ));
        }
    }

    private static void postHistoryError(
            HistoryListCallback callback,
            String message
    ) {
        if (callback != null) {
            handler.post(() -> callback.onError(
                    message == null ? "Terjadi kesalahan." : message
            ));
        }
    }
}
