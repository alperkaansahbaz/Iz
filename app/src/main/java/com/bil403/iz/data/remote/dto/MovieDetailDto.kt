package com.bil403.iz.data.remote.dto

import com.google.gson.annotations.SerializedName

/** Tek film yanıtı. videos ve credits, append_to_response sayesinde aynı istekte gelir. */
data class MovieDetailDto(
    @SerializedName("id") val id: Int?,
    @SerializedName("title") val title: String?,
    @SerializedName("original_title") val originalTitle: String?,
    @SerializedName("overview") val overview: String?,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("release_date") val releaseDate: String?,
    @SerializedName("vote_average") val voteAverage: Double?,
    @SerializedName("runtime") val runtime: Int?,
    @SerializedName("genres") val genres: List<GenreDto>?,
    @SerializedName("videos") val videos: VideoListDto?,
    @SerializedName("credits") val credits: CreditsDto?,
)

data class VideoListDto(@SerializedName("results") val results: List<VideoDto>?)

data class VideoDto(
    @SerializedName("key") val key: String?,
    @SerializedName("name") val name: String?,
    @SerializedName("site") val site: String?,
    @SerializedName("type") val type: String?,
    @SerializedName("official") val official: Boolean?,
    @SerializedName("iso_639_1") val language: String?,
)

data class CreditsDto(@SerializedName("cast") val cast: List<CastDto>?)

data class CastDto(
    @SerializedName("id") val id: Int?,
    @SerializedName("name") val name: String?,
    @SerializedName("character") val character: String?,
    @SerializedName("profile_path") val profilePath: String?,
)
