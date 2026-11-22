package com.example.quincy.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;
import java.util.Map;

public class ChapterResponse {

    @SerializedName("retcode")
    private Integer retcode;

    @SerializedName("message")
    private String message;

    @SerializedName("meta")
    private Map<String, Object> meta;

    @SerializedName("data")
    private List<ChapterModel> data;

    public Integer getRetcode() {
        return retcode;
    }

    public String getMessage() {
        return message;
    }

    public Map<String, Object> getMeta() {
        return meta;
    }

    public List<ChapterModel> getData() {
        return data;
    }

    public static class ChapterModel {

        private String chapterId;
        private String mangaId;
        private Double chapterNumber;
        private String title;
        private String thumbnailImageUrl;
        private Long viewCount;
        private String releaseDate;

        public ChapterModel() {
        }

        public ChapterModel(
                String chapterId,
                String mangaId,
                Double chapterNumber,
                String title,
                String thumbnailImageUrl,
                Long viewCount,
                String releaseDate) {

            this.chapterId = chapterId;
            this.mangaId = mangaId;
            this.chapterNumber = chapterNumber;
            this.title = title;
            this.thumbnailImageUrl = thumbnailImageUrl;
            this.viewCount = viewCount;
            this.releaseDate = releaseDate;
        }

        public String getChapterId() {
            return chapterId;
        }

        public String getMangaId() {
            return mangaId;
        }

        public Double getChapterNumber() {
            return chapterNumber;
        }

        public String getChapterNumberText() {

            if (chapterNumber == null)
                return "";

            if (chapterNumber == Math.floor(chapterNumber)) {
                return String.valueOf(
                        (long) chapterNumber.doubleValue()
                );
            }

            return String.valueOf(chapterNumber);
        }

        public String getChapterTitle() {
            return title;
        }

        public String getTitle() {
            return title;
        }

        public String getThumbnailImageUrl() {
            return thumbnailImageUrl;
        }

        public Long getViewCount() {
            return viewCount;
        }

        public String getReleaseDate() {
            return releaseDate;
        }
    }
}