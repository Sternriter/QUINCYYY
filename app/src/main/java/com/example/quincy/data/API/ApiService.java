package com.example.quincy.data.API;

import com.example.quincy.data.model.ApiResponse;
import com.example.quincy.data.model.ChapterDetailData;
import com.example.quincy.data.model.ChapterListItem;
import com.example.quincy.data.model.MangaDetailResponse;
import com.example.quincy.data.model.MangaResponse;
import com.example.quincy.data.model.RecommendationResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // home recommendation
    @GET("v1/manga/recommendation/lists/home")
    Call<RecommendationResponse> getHomeRecommendations();


    // manga terbaru
    @GET("v1/manga/list")
    Call<MangaResponse> getLatestManga(
            @Query("type") String type,
            @Query("is_update") boolean isUpdate,
            @Query("sort") String sort,
            @Query("sort_order") String sortOrder,
            @Query("offset") int offset,
            @Query("limit") int limit
    );


    // search manga
    @GET("v1/manga/list")
    Call<MangaResponse> searchManga(
            @Query("q") String query,
            @Query("offset") int offset,
            @Query("limit") int limit
    );


    // search + genre + status
    @GET("v1/manga/list")
    Call<MangaResponse> getMangaByGenre(
            @Query("q") String query,
            @Query("genre") String genre,
            @Query("status") Integer status,
            @Query("sort") String sort,
            @Query("sort_order") String sortOrder,
            @Query("offset") int offset,
            @Query("limit") int limit
    );


    // manga populer
    @GET("v1/manga/top")
    Call<MangaResponse> getPopularManga(
            @Query("filter") String filter,
            @Query("limit") int limit
    );


    // detail manga
    @GET("v1/manga/detail/{id}")
    Call<MangaDetailResponse> getMangaDetail(
            @Path("id") String mangaId
    );


    // daftar chapter
    @GET("v1/chapter/{id}/list")
    Call<ApiResponse<List<ChapterListItem>>> getChapterList(
            @Path("id") String mangaId,
            @Query("sort_by") String sortBy,
            @Query("sort_order") String sortOrder,
            @Query("limit") int limit
    );


    // detail chapter
    @GET("v1/chapter/detail/{id}")
    Call<ApiResponse<ChapterDetailData>> getChapterDetail(
            @Path("id") String chapterId
    );


    // tambah jumlah view chapter
    @POST("v1/chapter/add-view")
    Call<Void> addChapterView(
            @Body AddViewRequest request
    );


    // data untuk tambah view
    class AddViewRequest {

        @com.google.gson.annotations.SerializedName("manga_id")
        public final String mangaId;

        @com.google.gson.annotations.SerializedName("chapter_id")
        public final String chapterId;

        public AddViewRequest(
                String mangaId,
                String chapterId
        ) {
            this.mangaId = mangaId;
            this.chapterId = chapterId;
        }
    }
}