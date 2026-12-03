
package com.example.quincy.data.repository;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.quincy.data.model.MangaModel;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class GuestFavoriteRepository {

    private static final String PREF_NAME = "QuincyGuestFavorites";
    private static final String KEY_FAVORITES = "favorites";

    private static final Gson gson = new Gson();

    private static SharedPreferences getPreferences(Context context) {
        return context.getApplicationContext().getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );
    }

    // Mengambil seluruh data favorite
    public static List<MangaModel> getAllFavorites(Context context) {

        String json = getPreferences(context)
                .getString(KEY_FAVORITES, "[]");

        Type type = new TypeToken<ArrayList<MangaModel>>() {}.getType();

        List<MangaModel> favorites = gson.fromJson(json, type);

        return favorites != null ? favorites : new ArrayList<>();
    }

    // Menambahkan manga ke favorite
    public static void addFavorite(Context context, MangaModel manga) {

        if (manga == null || manga.getMangaId() == null) {
            return;
        }

        List<MangaModel> favorites = getAllFavorites(context);

        // Mencegah manga tersimpan dua kali
        for (MangaModel item : favorites) {
            if (manga.getMangaId().equals(item.getMangaId())) {
                return;
            }
        }

        favorites.add(manga);
        saveFavorites(context, favorites);
    }

    // Menghapus manga dari favorite
    public static void removeFavorite(Context context, String mangaId) {

        if (mangaId == null) return;

        List<MangaModel> favorites = getAllFavorites(context);

        favorites.removeIf(item ->
                mangaId.equals(item.getMangaId())
        );

        saveFavorites(context, favorites);
    }

    // Memeriksa apakah manga sudah menjadi favorite
    public static boolean isFavorite(Context context, String mangaId) {

        if (mangaId == null) return false;

        List<MangaModel> favorites = getAllFavorites(context);

        for (MangaModel item : favorites) {
            if (mangaId.equals(item.getMangaId())) {
                return true;
            }
        }

        return false;
    }

    // Menyimpan perubahan ke SharedPreferences
    private static void saveFavorites(
            Context context,
            List<MangaModel> favorites
    ) {

        String json = gson.toJson(favorites);

        getPreferences(context)
                .edit()
                .putString(KEY_FAVORITES, json)
                .apply();
    }

    // Menghapus seluruh favorite Guest
    public static void clearFavorites(Context context) {

        getPreferences(context)
                .edit()
                .remove(KEY_FAVORITES)
                .apply();
    }
}
