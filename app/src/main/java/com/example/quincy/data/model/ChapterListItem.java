package com.example.quincy.data.model;

import com.google.gson.annotations.SerializedName;

public class ChapterListItem {

    @SerializedName(value = "chapter_id", alternate = {"id"})
    private String chapterId;

    @SerializedName("manga_id")
    private String mangaId;

    @SerializedName(value = "chapter_title", alternate = {"title"})
    private String chapterTitle;

    @SerializedName(value = "chapter_number", alternate = {"number"})
    private Object chapterNumber;

    @SerializedName("thumbnail_image_url")
    private String thumbnailImageUrl;

    @SerializedName("view_count")
    private Long viewCount;

    @SerializedName("release_date")
    private String releaseDate;

    public ChapterListItem() {
    }

    public ChapterListItem(
            String chapterId,
            String mangaId,
            Double chapterNumber,
            String chapterTitle,
            String thumbnailImageUrl,
            Long viewCount,
            String releaseDate
    ) {
        this.chapterId = chapterId;
        this.mangaId = mangaId;
        this.chapterNumber = chapterNumber;
        this.chapterTitle = chapterTitle;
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

    public String getChapterTitle() {
        return chapterTitle;
    }

    public String getTitle() {
        return chapterTitle;
    }

    public Double getChapterNumber() {
        if (chapterNumber == null) {
            return null;
        }
        if (chapterNumber instanceof Number) {
            return ((Number) chapterNumber).doubleValue();
        }
        if (chapterNumber instanceof String) {
            try {
                return Double.parseDouble(((String) chapterNumber).trim());
            } catch (Exception ignored) {
            }
        }
        return null;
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

    public String getChapterNumberText() {
        Double num = getChapterNumber();
        if (num == null) {
            return "-";
        }
        if (num == Math.floor(num)) {
            return String.valueOf((long) num.doubleValue());
        }
        return String.valueOf(num);
    }
}
