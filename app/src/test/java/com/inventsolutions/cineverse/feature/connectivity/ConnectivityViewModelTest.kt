package com.inventsolutions.cineverse.feature.connectivity

import androidx.lifecycle.viewModelScope
import com.inventsolutions.cineverse.core.network.NetworkMonitor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ConnectivityViewModelTest {

    private val mainDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(mainDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun connectivityStateUpdatesWhenNetworkStatusChanges() = runTest(mainDispatcher) {
        val networkMonitor = FakeNetworkMonitor(initiallyOnline = false)
        val viewModel = ConnectivityViewModel(networkMonitor)

        assertEquals(false, viewModel.isOnline.value)

        networkMonitor.setOnline(true)
        assertEquals(true, viewModel.isOnline.value)

        networkMonitor.setOnline(false)
        assertEquals(false, viewModel.isOnline.value)

        viewModel.viewModelScope.cancel()
    }

    private class FakeNetworkMonitor(
        initiallyOnline: Boolean
    ) : NetworkMonitor {
        private val state = MutableStateFlow(initiallyOnline)

        override val isOnline: Flow<Boolean> = state

        fun setOnline(online: Boolean) {
            state.value = online
        }
    }
}
