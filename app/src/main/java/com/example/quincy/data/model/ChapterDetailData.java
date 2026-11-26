package com.example.quincy.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ChapterDetailData {

    @SerializedName(value = "chapter_id", alternate = {"id"})
    private String chapterId;

    @SerializedName("manga_id")
    private String mangaId;

    @SerializedName(value = "chapter_number", alternate = {"number"})
    private Double chapterNumber;

    @SerializedName(value = "chapter_title", alternate = {"title"})
    private String chapterTitle;

    @SerializedName("base_url")
    private String baseUrl;

    @SerializedName("base_url_low")
    private String baseUrlLow;

    @SerializedName("chapter")
    private Chapter chapter;

    @SerializedName("thumbnail_image_url")
    private String thumbnailImageUrl;

    @SerializedName("view_count")
    private Long viewCount;

    @SerializedName("prev_chapter_id")
    private String prevChapterId;

    @SerializedName("prev_chapter_number")
    private Double prevChapterNumber;

    @SerializedName("next_chapter_id")
    private String nextChapterId;

    @SerializedName("next_chapter_number")
    private Double nextChapterNumber;

    @SerializedName("release_date")
    private String releaseDate;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    public String getChapterId() {
        return chapterId;
    }

    public String getMangaId() {
        return mangaId;
    }

    public Double getChapterNumber() {
        return chapterNumber;
    }

    public String getChapterTitle() {
        return chapterTitle;
    }

    public String getTitle() {
        return chapterTitle;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public String getBaseUrlLow() {
        return baseUrlLow;
    }

    public Chapter getChapter() {
        return chapter;
    }

    public String getThumbnailImageUrl() {
        return thumbnailImageUrl;
    }

    public Long getViewCount() {
        return viewCount;
    }

    public String getPrevChapterId() {
        return prevChapterId;
    }

    public Double getPrevChapterNumber() {
        return prevChapterNumber;
    }

    public String getNextChapterId() {
        return nextChapterId;
    }

    public Double getNextChapterNumber() {
        return nextChapterNumber;
    }

    public String getReleaseDate() {
        return releaseDate;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public String buildPageUrl(String filename) {
        if (baseUrl == null
                || chapter == null
                || chapter.getPath() == null
                || filename == null) {
            return null;
        }

        String base = baseUrl.trim();
        String path = chapter.getPath().trim();
        String file = filename.trim();

        if (base.endsWith("/") && path.startsWith("/")) {
            base = base.substring(0, base.length() - 1);
        } else if (!base.endsWith("/") && !path.startsWith("/")) {
            base = base + "/";
        }

        if (path.endsWith("/") && file.startsWith("/")) {
            file = file.substring(1);
        } else if (!path.endsWith("/") && !file.startsWith("/")) {
            path = path + "/";
        }

        return base + path + file;
    }

    public static class Chapter {

        @SerializedName("path")
        private String path;

        @SerializedName("data")
        private List<String> data;

        public String getPath() {
            return path;
        }

        public List<String> getData() {
            return data;
        }
    }
}
