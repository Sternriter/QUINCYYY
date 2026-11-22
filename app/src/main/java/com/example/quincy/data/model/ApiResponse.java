package com.example.quincy.data.model;

import com.google.gson.JsonElement;
import com.google.gson.annotations.SerializedName;

public class ApiResponse<T> {

    @SerializedName("retcode")
    private Integer retcode;

    @SerializedName("message")
    private String message;

    @SerializedName("meta")
    private JsonElement meta;

    @SerializedName("data")
    private T data;

    public Integer getRetcode() {
        return retcode;
    }

    public String getMessage() {
        return message;
    }

    public JsonElement getMeta() {
        return meta;
    }

    public T getData() {
        return data;
    }

    public boolean isSuccess() {
        return retcode != null
                && retcode == 0
                && data != null;
    }
}