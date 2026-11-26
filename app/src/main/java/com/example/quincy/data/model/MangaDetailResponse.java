package com.example.quincy.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.Map;

public class MangaDetailResponse {

    @SerializedName("retcode")
    private int retcode;

    @SerializedName("message")
    private String message;

    @SerializedName("meta")
    private Map<String, Object> meta;

    @SerializedName("data")
    private MangaModel data;

    public int getRetcode() {
        return retcode;
    }

    public String getMessage() {
        return message;
    }

    public Map<String, Object> getMeta() {
        return meta;
    }

    public MangaModel getData() {
        return data;
    }
}