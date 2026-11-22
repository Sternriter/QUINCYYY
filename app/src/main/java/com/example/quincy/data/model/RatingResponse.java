package com.example.quincy.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.Map;

public class RatingResponse {

    @SerializedName("result")
    private String result;

    @SerializedName("statistics")
    private Map<String, MangaStatistics> statistics;

    public String getResult() {
        return result;
    }

    public Map<String, MangaStatistics> getStatistics() {
        return statistics;
    }

    public MangaStatistics getMangaStatistics(String mangaId) {
        if (statistics == null || mangaId == null) {
            return null;
        }

        return statistics.get(mangaId);
    }

    public static class MangaStatistics {

        @SerializedName("rating")
        private Rating rating;

        @SerializedName("follows")
        private int follows;

        public Rating getRating() {
            return rating;
        }

        public int getFollows() {
            return follows;
        }
    }

    public static class Rating {

        @SerializedName("average")
        private double average;

        @SerializedName("bayesian")
        private double bayesian;

        public double getAverage() {
            return average;
        }

        public double getBayesian() {
            return bayesian;
        }
    }
}