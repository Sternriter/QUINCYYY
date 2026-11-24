
package com.example.quincy.data.supabase;

import okhttp3.OkHttpClient;
import okhttp3.Request;

import java.util.concurrent.TimeUnit;

public class SupabaseClient {

    private static final OkHttpClient client =
            new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build();

    public static OkHttpClient getClient() {
        return client;
    }

    public static Request.Builder createRequest(String endpoint) {

        String baseUrl = SupabaseConfig.SUPABASE_URL.trim();

        // Menghapus slash terakhir
        while (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }

        // Memastikan endpoint diawali slash
        if (!endpoint.startsWith("/")) {
            endpoint = "/" + endpoint;
        }

        if (!baseUrl.startsWith("https://")) {
            throw new IllegalStateException(
                    "Supabase URL harus menggunakan HTTPS"
            );
        }

        return new Request.Builder()
                .url(baseUrl + endpoint)
                .addHeader("apikey", SupabaseConfig.SUPABASE_KEY)
                .addHeader("Accept", "application/json");
    }

    public static Request.Builder createAuthenticatedRequest(
            String endpoint,
            String accessToken) {

        return createRequest(endpoint)
                .addHeader(
                        "Authorization",
                        "Bearer " + accessToken
                );
    }
}
