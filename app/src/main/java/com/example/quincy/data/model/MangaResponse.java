package com.example.quincy.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;
import java.util.Map;

public class MangaResponse {

    @SerializedName("retcode")
    private int retcode;

    @SerializedName("message")
    private String message;

    @SerializedName("meta")
    private Map<String, Object> meta;

    @SerializedName("data")
    private List<MangaModel> data;

    public int getRetcode() {
        return retcode;
    }

    public String getMessage() {
        return message;
    }

    public Map<String, Object> getMeta() {
        return meta;
    }

    public List<MangaModel> getData() {
        return data;
    }

    public boolean hasNext() {
        if (meta == null) {
            return false;
        }

        Object value = meta.get("has_next");
        if (value == null) {
            value = meta.get("hasNext");
        }

        if (value instanceof Boolean) {
            return (Boolean) value;
        }

        if (value instanceof Number) {
            return ((Number) value).intValue() == 1;
        }

        if (value instanceof String) {
            return "true".equalsIgnoreCase((String) value) || "1".equals(value);
        }

        return false;
    }
}
