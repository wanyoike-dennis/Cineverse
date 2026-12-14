package com.inventsolutions.cineverse.data.mapper

import com.inventsolutions.cineverse.data.remote.dto.TmdbPersonDto
import com.inventsolutions.cineverse.domain.model.Person

fun TmdbPersonDto.toDomain(): Person = Person(
    id = id,
    name = name,
    knownForDepartment = knownForDepartment,
    profilePath = profilePath,
    popularity = popularity,
    knownFor = knownFor.map { it.toDomain() }
)
