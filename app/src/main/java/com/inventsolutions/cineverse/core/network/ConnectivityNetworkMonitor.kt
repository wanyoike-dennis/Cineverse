package com.inventsolutions.cineverse.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Observes Android's default network and reports whether it has validated internet access.
 *
 * Connectivity is derived from the callback's NetworkCapabilities rather than querying
 * activeNetwork during callbacks. Android may update activeNetwork before or after delivering
 * individual callback events, which can otherwise leave the UI with a stale connectivity state.
 */
class ConnectivityNetworkMonitor(
    context: Context
) : NetworkMonitor {

    private val connectivityManager =
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    override val isOnline: Flow<Boolean> = callbackFlow {
        var defaultNetwork: Network? = null

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                // The corresponding capabilities callback provides the authoritative status.
                // Keep the previous state until those capabilities arrive to avoid a false
                // offline flash while Android switches between Wi-Fi and mobile data.
                defaultNetwork = network
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) {
                if (network == defaultNetwork) {
                    trySend(networkCapabilities.hasValidatedInternet())
                }
            }

            override fun onLost(network: Network) {
                if (network == defaultNetwork) {
                    defaultNetwork = null
                    trySend(false)
                }
            }
        }

        connectivityManager.registerDefaultNetworkCallback(callback)

        // Seed the initial state. Subsequent changes are driven by the callback above.
        val activeNetwork = connectivityManager.activeNetwork
        defaultNetwork = activeNetwork
        val capabilities = activeNetwork?.let(connectivityManager::getNetworkCapabilities)
        trySend(capabilities?.hasValidatedInternet() == true)

        awaitClose {
            connectivityManager.unregisterNetworkCallback(callback)
        }
    }.distinctUntilChanged()

    private fun NetworkCapabilities.hasValidatedInternet(): Boolean =
        hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}
