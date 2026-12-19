
package com.example.quincy.data.supabase;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

public class SupabaseSession {

    private static final String PREF_NAME = "QuincySession";

    private static SharedPreferences getPreferences(Context context) {
        return context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );
    }

    public static void saveSession(Context context, JSONObject data) {
        if (data == null) return;

        SharedPreferences.Editor editor =
                getPreferences(context).edit();

        String accessToken = data.optString("access_token", "");
        String refreshToken = data.optString("refresh_token", "");

        editor.putString("access_token", accessToken);
        editor.putString("refresh_token", refreshToken);

        JSONObject user = data.optJSONObject("user");

        if (user != null) {
            editor.putString("user_id", user.optString("id", ""));
            editor.putString("user_email", user.optString("email", ""));

            JSONObject metadata = user.optJSONObject("user_metadata");

            if (metadata != null) {
                editor.putString("username", metadata.optString("username", ""));
            }
        }

        editor.putBoolean("guest_mode", false);
        editor.apply();
    }

    public static String getAccessToken(Context context) {
        return getPreferences(context)
                .getString("access_token", null);
    }

    public static String getRefreshToken(Context context) {
        return getPreferences(context)
                .getString("refresh_token", null);
    }

    public static String getUserId(Context context) {
        return getPreferences(context)
                .getString("user_id", null);
    }

    public static String getUserEmail(Context context) {
        return getPreferences(context)
                .getString("user_email", null);
    }

    public static String getUsername(Context context) {
        return getPreferences(context)
                .getString("username", "");
    }

    public static boolean isLoggedIn(Context context) {
        String token = getAccessToken(context);

        return token != null && !token.trim().isEmpty();
    }

    public static void clearSession(Context context) {
        getPreferences(context).edit().clear().apply();
    }

    public static void setGuestMode(Context context, boolean enabled) {
        getPreferences(context)
                .edit()
                .putBoolean("guest_mode", enabled)
                .apply();
    }

    public static boolean isGuestMode(Context context) {
        return getPreferences(context)
                .getBoolean("guest_mode", false);
    }
}
