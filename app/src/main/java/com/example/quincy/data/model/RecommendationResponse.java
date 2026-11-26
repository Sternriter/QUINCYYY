package com.example.quincy.data.model;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RecommendationResponse {

    @SerializedName("retcode")
    private int retcode;

    @SerializedName("message")
    private String message;

    @SerializedName("meta")
    private Map<String, Object> meta;

    @SerializedName("data")
    private JsonElement rawData;

    public int getRetcode() {
        return retcode;
    }

    public String getMessage() {
        return message;
    }

    public Map<String, Object> getMeta() {
        return meta;
    }

    public RecommendationData getData() {
        RecommendationData dataObj = new RecommendationData();
        if (rawData == null || rawData.isJsonNull()) {
            return dataObj;
        }

        Gson gson = new Gson();
        try {
            if (rawData.isJsonArray()) {
                Type listType = new TypeToken<List<MangaModel>>() {}.getType();
                List<MangaModel> list = gson.fromJson(rawData, listType);
                dataObj.setItems(list);
            } else if (rawData.isJsonObject()) {
                JsonObject obj = rawData.getAsJsonObject();
                Type listType = new TypeToken<List<MangaModel>>() {}.getType();
                if (obj.has("items") && obj.get("items").isJsonArray()) {
                    List<MangaModel> list = gson.fromJson(obj.get("items"), listType);
                    dataObj.setItems(list);
                } else if (obj.has("mangas") && obj.get("mangas").isJsonArray()) {
                    List<MangaModel> list = gson.fromJson(obj.get("mangas"), listType);
                    dataObj.setMangas(list);
                }
            }
        } catch (Exception ignored) {
        }
        return dataObj;
    }

    public static class RecommendationData {

        @SerializedName("items")
        private List<MangaModel> items = new ArrayList<>();

        @SerializedName("mangas")
        private List<MangaModel> mangas = new ArrayList<>();

        public void setItems(List<MangaModel> items) {
            this.items = items != null ? items : new ArrayList<>();
        }

        public void setMangas(List<MangaModel> mangas) {
            this.mangas = mangas != null ? mangas : new ArrayList<>();
        }

        public List<MangaModel> getItems() {
            return items;
        }

        public List<MangaModel> getMangas() {
            return mangas;
        }

        public List<MangaModel> getMangaList() {
            if (mangas != null && !mangas.isEmpty()) {
                return mangas;
            }

            if (items != null && !items.isEmpty()) {
                return items;
            }

            return new ArrayList<>();
        }
    }
}
