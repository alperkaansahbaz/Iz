package com.bil403.iz.data.remote

import com.bil403.iz.data.remote.dto.GenreListDto
import com.bil403.iz.data.remote.dto.MoviePageDto
import retrofit2.http.GET
import retrofit2.http.Query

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

    @GET("genre/movie/list")
    suspend fun genres(@Query("language") language: String = LANGUAGE): GenreListDto

    companion object {
        const val BASE_URL = "https://api.themoviedb.org/3/"
        const val LANGUAGE = "tr-TR"
    }
}
