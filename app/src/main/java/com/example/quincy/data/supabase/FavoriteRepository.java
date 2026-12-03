
package com.example.quincy.data.supabase;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class FavoriteRepository {

    private static final Handler handler =
            new Handler(Looper.getMainLooper());

    public interface FavoriteCallback {
        void onSuccess();
        void onError(String message);
    }

    public interface FavoriteListCallback {
        void onSuccess(List<String> mangaIds);
        void onError(String message);
    }

    public interface FavoriteStatusCallback {
        void onResult(boolean isFavorite);
        void onError(String message);
    }

    // TAMBAH FAVORIT
    public static void addFavorite(
            Context context,
            String mangaId,
            FavoriteCallback callback
    ) {
        String userId = SupabaseSession.getUserId(context);
        String accessToken = SupabaseSession.getAccessToken(context);

        if (userId == null || userId.isEmpty()
                || accessToken == null || accessToken.isEmpty()) {
            callback.onError("Silakan login terlebih dahulu.");
            return;
        }

        try {
            JSONObject json = new JSONObject();
            json.put("user_id", userId);
            json.put("manga_id", mangaId);

            MediaType mediaType =
                    MediaType.parse("application/json; charset=utf-8");

            RequestBody body = RequestBody.create(
                    json.toString(),
                    mediaType
            );

            Request request = SupabaseClient
                    .createAuthenticatedRequest(
                            "/rest/v1/favorites?on_conflict=user_id,manga_id",
                            accessToken
                    )
                    .addHeader("Content-Type", "application/json")
                    .addHeader(
                            "Prefer",
                            "resolution=ignore-duplicates,return=minimal"
                    )
                    .post(body)
                    .build();

            SupabaseClient.getClient().newCall(request)
                    .enqueue(new Callback() {

                        @Override
                        public void onFailure(Call call, IOException e) {
                            handler.post(() ->
                                    callback.onError(
                                            "Gagal menghubungi Supabase: "
                                                    + e.getMessage()
                                    )
                            );
                        }

                        @Override
                        public void onResponse(
                                Call call,
                                Response response
                        ) throws IOException {

                            int statusCode = response.code();

                            String result = response.body() != null
                                    ? response.body().string()
                                    : "";

                            response.close();

                            if (statusCode >= 200 && statusCode < 300) {
                                handler.post(callback::onSuccess);
                            } else {
                                handler.post(() ->
                                        callback.onError(
                                                "HTTP " + statusCode
                                                        + ": " + result
                                        )
                                );
                            }
                        }
                    });

        } catch (Exception e) {
            callback.onError(
                    "Terjadi kesalahan: " + e.getMessage()
            );
        }
    }

    // HAPUS FAVORIT
    public static void removeFavorite(
            Context context,
            String mangaId,
            FavoriteCallback callback
    ) {
        String userId = SupabaseSession.getUserId(context);
        String accessToken = SupabaseSession.getAccessToken(context);

        if (userId == null || userId.isEmpty()
                || accessToken == null || accessToken.isEmpty()) {
            callback.onError("Silakan login terlebih dahulu.");
            return;
        }

        String endpoint = "/rest/v1/favorites"
                + "?user_id=eq." + Uri.encode(userId)
                + "&manga_id=eq." + Uri.encode(mangaId);

        Request request = SupabaseClient
                .createAuthenticatedRequest(endpoint, accessToken)
                .addHeader("Prefer", "return=minimal")
                .delete()
                .build();

        SupabaseClient.getClient().newCall(request)
                .enqueue(new Callback() {

                    @Override
                    public void onFailure(Call call, IOException e) {
                        handler.post(() ->
                                callback.onError(
                                        "Gagal menghubungi Supabase: "
                                                + e.getMessage()
                                )
                        );
                    }

                    @Override
                    public void onResponse(
                            Call call,
                            Response response
                    ) throws IOException {

                        int statusCode = response.code();

                        String result = response.body() != null
                                ? response.body().string()
                                : "";

                        response.close();

                        if (statusCode >= 200 && statusCode < 300) {
                            handler.post(callback::onSuccess);
                        } else {
                            handler.post(() ->
                                    callback.onError(
                                            "HTTP " + statusCode + ": " + result
                                    )
                            );
                        }
                    }
                });
    }

    // CEK STATUS FAVORIT
    public static void isFavorite(
            Context context,
            String mangaId,
            FavoriteStatusCallback callback
    ) {
        String userId = SupabaseSession.getUserId(context);
        String accessToken = SupabaseSession.getAccessToken(context);

        if (userId == null || userId.isEmpty()
                || accessToken == null || accessToken.isEmpty()) {
            callback.onError("Silakan login terlebih dahulu.");
            return;
        }

        String endpoint = "/rest/v1/favorites"
                + "?select=manga_id"
                + "&user_id=eq." + Uri.encode(userId)
                + "&manga_id=eq." + Uri.encode(mangaId)
                + "&limit=1";

        Request request = SupabaseClient
                .createAuthenticatedRequest(endpoint, accessToken)
                .get()
                .build();

        SupabaseClient.getClient().newCall(request)
                .enqueue(new Callback() {

                    @Override
                    public void onFailure(Call call, IOException e) {
                        handler.post(() ->
                                callback.onError(
                                        "Gagal menghubungi Supabase: "
                                                + e.getMessage()
                                )
                        );
                    }

                    @Override
                    public void onResponse(
                            Call call,
                            Response response
                    ) throws IOException {

                        int statusCode = response.code();

                        String result = response.body() != null
                                ? response.body().string()
                                : "";

                        response.close();

                        if (statusCode < 200 || statusCode >= 300) {
                            handler.post(() ->
                                    callback.onError(
                                            "HTTP " + statusCode + ": " + result
                                    )
                            );
                            return;
                        }

                        try {
                            JSONArray array = new JSONArray(result);
                            boolean favorite = array.length() > 0;

                            handler.post(() ->
                                    callback.onResult(favorite)
                            );

                        } catch (Exception e) {
                            handler.post(() ->
                                    callback.onError(
                                            "Gagal membaca data: " + e.getMessage()
                                    )
                            );
                        }
                    }
                });
    }

    // AMBIL DAFTAR FAVORIT
    public static void getFavorites(
            Context context,
            FavoriteListCallback callback
    ) {
        String userId = SupabaseSession.getUserId(context);
        String accessToken = SupabaseSession.getAccessToken(context);

        if (userId == null || userId.isEmpty()
                || accessToken == null || accessToken.isEmpty()) {
            callback.onError("Silakan login terlebih dahulu.");
            return;
        }

        String endpoint = "/rest/v1/favorites"
                + "?select=manga_id"
                + "&user_id=eq." + userId
                + "&order=created_at.desc";

        Request request = SupabaseClient
                .createAuthenticatedRequest(endpoint, accessToken)
                .get()
                .build();

        SupabaseClient.getClient().newCall(request)
                .enqueue(new Callback() {

                    @Override
                    public void onFailure(Call call, IOException e) {
                        handler.post(() ->
                                callback.onError(
                                        "Gagal menghubungi Supabase: "
                                                + e.getMessage()
                                )
                        );
                    }

                    @Override
                    public void onResponse(
                            Call call,
                            Response response
                    ) throws IOException {

                        int statusCode = response.code();

                        String result = response.body() != null
                                ? response.body().string()
                                : "";

                        response.close();

                        if (statusCode < 200 || statusCode >= 300) {
                            handler.post(() ->
                                    callback.onError(
                                            "HTTP " + statusCode
                                                    + ": " + result
                                    )
                            );
                            return;
                        }

                        try {
                            JSONArray array = new JSONArray(result);
                            List<String> mangaIds = new ArrayList<>();

                            for (int i = 0; i < array.length(); i++) {
                                JSONObject item = array.getJSONObject(i);
                                mangaIds.add(item.getString("manga_id"));
                            }

                            handler.post(() ->
                                    callback.onSuccess(mangaIds)
                            );

                        } catch (Exception e) {
                            handler.post(() ->
                                    callback.onError(
                                            "Gagal membaca data: "
                                                    + e.getMessage()
                                    )
                            );
                        }
                    }
                });
    }
}
