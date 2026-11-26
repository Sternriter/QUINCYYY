package com.example.quincy.data.supabase;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class SupabaseAuth {

    private static final MediaType JSON =
            MediaType.get("application/json; charset=utf-8");

    private static final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    public interface AuthCallback {
        void onSuccess(JSONObject result);
        void onError(String message);
    }


    // REGISTER
    public static void register(
            String email,
            String password,
            String username,
            AuthCallback callback) {

        JSONObject json = new JSONObject();

        try {
            json.put("email", email);
            json.put("password", password);

            JSONObject userData = new JSONObject();
            userData.put("username", username);

            json.put("data", userData);

        } catch (Exception e) {
            callback.onError("Gagal membuat data registrasi");
            return;
        }

        RequestBody body = RequestBody.create(
                json.toString(), JSON
        );

        // Deep Link QUINCY
        String redirectUrl = Uri.encode(
                "quincy://auth/confirm"
        );

        Request request = SupabaseClient
                .createRequest(
                        "/auth/v1/signup?redirect_to=" + redirectUrl
                )
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        execute(request, callback);
    }


    // LOGIN
    public static void login(
            String email,
            String password,
            AuthCallback callback) {

        JSONObject json = new JSONObject();

        try {
            json.put("email", email);
            json.put("password", password);

        } catch (Exception e) {
            callback.onError("Gagal membuat data login");
            return;
        }

        RequestBody body = RequestBody.create(
                json.toString(), JSON
        );

        Request request = SupabaseClient
                .createRequest("/auth/v1/token?grant_type=password")
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        execute(request, callback);
    }

    // REFRESH SESSION
    public static void refreshSession(
            String refreshToken,
            AuthCallback callback) {

        JSONObject json = new JSONObject();

        try {
            json.put("refresh_token", refreshToken);
        } catch (Exception e) {
            callback.onError("Gagal membuat data refresh token");
            return;
        }

        RequestBody body = RequestBody.create(
                json.toString(),
                JSON
        );

        Request request = SupabaseClient
                .createRequest("/auth/v1/token?grant_type=refresh_token")
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        execute(request, callback);
    }

    // UPDATE PASSWORD (RESET PASSWORD)
    public static void updatePassword(
            String accessToken,
            String newPassword,
            AuthCallback callback) {

        JSONObject json = new JSONObject();

        try {
            json.put("password", newPassword);
        } catch (Exception e) {
            callback.onError("Gagal membuat data password baru");
            return;
        }

        RequestBody body = RequestBody.create(
                json.toString(),
                JSON
        );

        Request request = SupabaseClient
                .createAuthenticatedRequest(
                        "/auth/v1/user",
                        accessToken
                )
                .addHeader("Content-Type", "application/json")
                .put(body)
                .build();

        execute(request, callback);
    }

    // EXECUTE REQUEST
    private static void execute(
            Request request,
            AuthCallback callback) {

        SupabaseClient.getClient()
                .newCall(request)
                .enqueue(new Callback() {

                    @Override
                    public void onFailure(
                            Call call,
                            IOException e) {

                        Log.e(
                                "QUINCY_SUPABASE",
                                "Connection error: " +
                                        e.getClass().getSimpleName()
                        );

                        mainHandler.post(() ->
                                callback.onError(
                                        "Tidak dapat terhubung ke server. Periksa koneksi internet."
                                )
                        );
                    }

                    @Override
                    public void onResponse(
                            Call call,
                            Response response) throws IOException {

                        int statusCode = response.code();
                        String result;

                        try (Response res = response) {
                            result = res.body() != null
                                    ? res.body().string()
                                    : "";
                        }

                        Log.d("QUINCY_SUPABASE", "HTTP Status: " + statusCode);

                        if (statusCode >= 400) {
                            Log.e("QUINCY_AUTH_ERROR",
                                    "HTTP " + statusCode + " Body: " + result);
                        }

                        JSONObject responseJson;

                        try {
                            responseJson = TextUtilsHelper.parse(result);

                        } catch (Exception e) {

                            if (statusCode >= 200 && statusCode < 300) {
                                responseJson = new JSONObject();
                            } else {
                                mainHandler.post(() ->
                                        callback.onError(
                                                "Server mengembalikan respons yang tidak valid."
                                        )
                                );
                                return;
                            }
                        }

                        JSONObject finalJson = responseJson;

                        mainHandler.post(() -> {

                            if (statusCode >= 200 &&
                                    statusCode < 300) {

                                callback.onSuccess(finalJson);

                            } else {

                                String message = finalJson.optString(
                                        "msg",
                                        finalJson.optString(
                                                "message",
                                                finalJson.optString(
                                                        "error_description",
                                                        finalJson.optString(
                                                                "error",
                                                                "Terjadi kesalahan"
                                                        )
                                                )
                                        )
                                );

                                String code = finalJson.optString("code", "");

                                if (!code.isEmpty()) {
                                    message += " (" + code + ")";
                                }

                                callback.onError(
                                        "HTTP " + statusCode + ": " + message
                                );
                            }
                        });
                    }
                });
    }

    private static class TextUtilsHelper {

        static JSONObject parse(String value) throws Exception {
            if (value == null || value.trim().isEmpty()) {
                return new JSONObject();
            }

            return new JSONObject(value);
        }
    }
}