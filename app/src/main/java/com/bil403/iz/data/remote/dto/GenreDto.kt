package com.bil403.iz.data.remote.dto

import com.google.gson.annotations.SerializedName

data class GenreDto(
    @SerializedName("id") val id: Int?,
    @SerializedName("name") val name: String?,
)

data class GenreListDto(
    @SerializedName("genres") val genres: List<GenreDto>?,
)
