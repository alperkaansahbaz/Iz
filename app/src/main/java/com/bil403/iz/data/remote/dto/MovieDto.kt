package com.bil403.iz.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * TMDB'nin film JSON'unun birebir karşılığı (Hafta 5: DTO + @SerializedName).
 *
 * Alanların HEPSİ nullable: GSON, Kotlin'in null güvenliğini bilmez. Sunucu bir alanı
 * göndermezse "null olamaz" dediğimiz alana bile null yazar ve uygulama sonradan çöker.
 * Bu yüzden null ayıklama tek yerde, mapper'da yapılır (defansif kodlama).
 */
data class MovieDto(
    @SerializedName("id") val id: Int?,
    @SerializedName("title") val title: String?,
    @SerializedName("original_title") val originalTitle: String?,
    @SerializedName("overview") val overview: String?,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("release_date") val releaseDate: String?,
    @SerializedName("vote_average") val voteAverage: Double?,
    @SerializedName("genre_ids") val genreIds: List<Int>?,
)

/** Liste dönen uç noktaların zarfı: dıştaki { } bir nesne, results ise [ ] bir dizi. */
data class MoviePageDto(
    @SerializedName("page") val page: Int?,
    @SerializedName("results") val results: List<MovieDto>?,
    @SerializedName("total_pages") val totalPages: Int? = null,
)

/** Türkiye'deki yayın platformları (TMDB bu bilgiyi JustWatch'tan alır). */
data class WatchProviderListDto(
    @SerializedName("results") val results: List<WatchProviderDto>?,
)

data class WatchProviderDto(
    @SerializedName("provider_id") val id: Int?,
    @SerializedName("provider_name") val name: String?,
    @SerializedName("logo_path") val logoPath: String?,
    @SerializedName("display_priority") val priority: Int?,
)
