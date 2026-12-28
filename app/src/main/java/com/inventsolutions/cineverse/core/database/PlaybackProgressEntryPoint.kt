package com.inventsolutions.cineverse.core.database

import com.inventsolutions.cineverse.data.local.dao.PlaybackProgressDao
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface PlaybackProgressEntryPoint {
    fun playbackProgressDao(): PlaybackProgressDao
}
