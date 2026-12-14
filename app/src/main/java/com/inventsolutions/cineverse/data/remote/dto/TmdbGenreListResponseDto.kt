package com.inventsolutions.cineverse.data.remote.dto

import com.google.gson.annotations.SerializedName

data class TmdbGenreListResponseDto(
    @SerializedName("genres") val genres: List<TmdbGenreDto> = emptyList()
)
