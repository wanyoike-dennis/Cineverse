package com.inventsolutions.cineverse.domain.model

data class PagedResult<T>(
    val items: List<T>,
    val page: Int,
    val totalPages: Int,
    val totalResults: Int
) {
    val hasNextPage: Boolean
        get() = page < totalPages
}
