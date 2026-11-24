package com.bil403.iz.data.remote

import com.bil403.iz.data.remote.dto.GenreListDto
import com.bil403.iz.data.remote.dto.MovieDetailDto
import com.bil403.iz.data.remote.dto.MoviePageDto
import com.bil403.iz.data.remote.dto.WatchProviderListDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.QueryMap

/**
 * TMDB uç noktaları (Hafta 5: Interface esnekliği). Gövdeleri biz yazmayız, Retrofit
 * çalışma anında Dynamic Proxy ile üretir. suspend: yanıt beklenirken thread kilitlenmez.
 */
interface TmdbApiService {

    @GET("trending/movie/week")
    suspend fun trendingMovies(@Query("language") language: String = LANGUAGE): MoviePageDto

    @GET("movie/popular")
    suspend fun popularMovies(
        @Query("language") language: String = LANGUAGE,
        @Query("page") page: Int = 1,
    ): MoviePageDto

    /** Kullanıcının yazdığı metni Retrofit kendisi URL'e uygun hale çevirir (boşluk, ş, ğ...). */
    @GET("search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("language") language: String = LANGUAGE,
        @Query("page") page: Int = 1,
        @Query("include_adult") includeAdult: Boolean = false,
    ): MoviePageDto

    /**
     * @QueryMap: parametreler çalışma anında belli olur. Tür, yıl, dil, platform... hepsi
     * tek uç noktaya farklı süzgeçlerle gider (Hafta 5: gelişmiş dinamik istek).
     */
    @GET("discover/movie")
    suspend fun discover(
        @QueryMap filters: Map<String, String>,
        @Query("page") page: Int,
        @Query("language") language: String = LANGUAGE,
        @Query("include_adult") includeAdult: Boolean = false,
    ): MoviePageDto

    @GET("watch/providers/movie")
    suspend fun watchProviders(
        @Query("watch_region") region: String = REGION,
        @Query("language") language: String = LANGUAGE,
    ): WatchProviderListDto

    @GET("genre/movie/list")
    suspend fun genres(@Query("language") language: String = LANGUAGE): GenreListDto

    /**
     * @Path adresin omurgasını değiştirir (movie/693134), @Query sonuna filtre ekler (Hafta 5).
     * append_to_response: fragman ve oyuncular için ayrı istek atmadan tek yanıtta hepsi gelir.
     */
    @GET("movie/{movie_id}")
    suspend fun movieDetail(
        @Path("movie_id") movieId: Int,
        @Query("language") language: String = LANGUAGE,
        @Query("append_to_response") append: String = "videos,credits",
        @Query("include_video_language") videoLanguages: String = "tr,en",
    ): MovieDetailDto

    companion object {
        const val BASE_URL = "https://api.themoviedb.org/3/"
        const val LANGUAGE = "tr-TR"
        const val REGION = "TR"
    }
}
