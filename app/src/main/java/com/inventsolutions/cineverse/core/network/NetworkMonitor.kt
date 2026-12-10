package com.inventsolutions.cineverse.core.network

import kotlinx.coroutines.flow.Flow

/**
 * Exposes whether the device currently has a validated internet connection.
 */
interface NetworkMonitor {
    val isOnline: Flow<Boolean>
}
