    package com.example.quincy.data.model;

    import com.google.gson.annotations.SerializedName;

    import java.util.List;
    import java.util.Map;

    public class MangaModel {

        @SerializedName(value = "manga_id", alternate = {"id"})
        private String mangaId;

        @SerializedName(value = "title", alternate = {"name", "manga_title"})
        private String title;

        @SerializedName(value = "description", alternate = {"synopsis"})
        private String description;

        @SerializedName(value = "cover_image_url", alternate = {"cover_image", "cover_url", "cover"})
        private String coverImageUrl;

        @SerializedName(value = "cover_portrait_url", alternate = {"cover_portrait", "poster_url", "portrait_url"})
        private String coverPortraitUrl;

        @SerializedName("status")
        private Object status;

        @SerializedName("release_year")
        private Object releaseYear;

        @SerializedName("latest_chapter_number")
        private Object latestChapterNumber;

        @SerializedName("bookmark_count")
        private Integer bookmarkCount;

        @SerializedName("user_rate")
        private Double userRate;

        @SerializedName("weighted_score")
        private Double weightedScore;

        @SerializedName("rating_count")
        private Long ratingCount;

        @SerializedName("taxonomy")
        private Map<String, List<TaxonomyItem>> taxonomy;

        public MangaModel() {
        }

        public String getMangaId() {
            return mangaId;
        }

        public String getTitle() {
            return title;
        }

        public String getDescription() {
            return description;
        }

        public String getCoverImageUrl() {
            return coverImageUrl;
        }

        public String getCoverPortraitUrl() {
            return coverPortraitUrl;
        }

        public String getStatus() {
            if (status == null) {
                return null;
            }
            if (status instanceof String) {
                return (String) status;
            }
            if (status instanceof Number) {
                return String.valueOf(((Number) status).longValue());
            }
            return String.valueOf(status);
        }

        public Integer getReleaseYear() {
            if (releaseYear == null) {
                return null;
            }
            if (releaseYear instanceof Number) {
                return ((Number) releaseYear).intValue();
            }
            if (releaseYear instanceof String) {
                try {
                    return Integer.parseInt(((String) releaseYear).trim());
                } catch (Exception ignored) {
                }
            }
            return null;
        }

        public String getLatestChapterNumber() {
            if (latestChapterNumber == null) {
                return null;
            }
            if (latestChapterNumber instanceof String) {
                return (String) latestChapterNumber;
            }
            if (latestChapterNumber instanceof Number) {
                double d = ((Number) latestChapterNumber).doubleValue();
                if (d == Math.floor(d)) {
                    return String.valueOf((long) d);
                }
                return String.valueOf(d);
            }
            return String.valueOf(latestChapterNumber);
        }

        public Integer getBookmarkCount() {
            return bookmarkCount;
        }

        public Double getUserRate() {
            return userRate;
        }

        public Double getWeightedScore() {
            return weightedScore;
        }

        public Double getDisplayRating() {
            if (weightedScore != null && weightedScore > 0) {
                return weightedScore;
            }
            if (userRate != null && userRate > 0) {
                return userRate;
            }
            if (weightedScore != null) {
                return weightedScore;
            }
            return userRate;
        }

        public Long getRatingCount() {
            return ratingCount;
        }

        public Map<String, List<TaxonomyItem>> getTaxonomy() {
            return taxonomy;
        }

        public static class TaxonomyItem {

            @SerializedName(value = "taxonomy_id", alternate = {"id"})
            private String taxonomyId;

            @SerializedName("slug")
            private String slug;

            @SerializedName(value = "name", alternate = {"title", "taxonomy_name"})
            private String name;

            public TaxonomyItem() {
            }

            public TaxonomyItem(String taxonomyId, String slug, String name) {
                this.taxonomyId = taxonomyId;
                this.slug = slug;
                this.name = name;
            }

            public String getTaxonomyId() {
                return taxonomyId;
            }

            public String getSlug() {
                return slug;
            }

            public String getName() {
                return name;
            }
        }
    }
