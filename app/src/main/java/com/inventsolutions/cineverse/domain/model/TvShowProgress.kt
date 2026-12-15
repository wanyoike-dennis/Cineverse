package com.inventsolutions.cineverse.domain.model

data class TvSeasonProgress(
    val seasonNumber: Int,
    val watchedEpisodes: Int,
    val totalEpisodes: Int
) {
    val progressFraction: Float
        get() = if (totalEpisodes == 0) 0f else watchedEpisodes.toFloat() / totalEpisodes
}

data class TvShowProgress(
    val watchedEpisodes: Int = 0,
    val totalEpisodes: Int = 0,
    val seasonProgress: Map<Int, TvSeasonProgress> = emptyMap(),
    val nextEpisode: TvEpisode? = null
) {
    val progressFraction: Float
        get() = if (totalEpisodes == 0) 0f else watchedEpisodes.toFloat() / totalEpisodes
}
