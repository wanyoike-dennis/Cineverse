package com.inventsolutions.cineverse.domain.model

data class TvEpisodeDetails(
    val episode: TvEpisode,
    val voteCount: Int,
    val guestStars: List<TvCastMember>,
    val crew: List<TvCrewMember>
)
