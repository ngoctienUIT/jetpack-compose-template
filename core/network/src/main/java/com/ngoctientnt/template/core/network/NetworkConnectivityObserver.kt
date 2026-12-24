package com.ngoctientnt.template.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NetworkConnectivityObserver @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _networkStatus = MutableStateFlow(readNetworkStatus())
    val networkStatus: StateFlow<NetworkStatus> = _networkStatus.asStateFlow()

    // Use what the callback passes in. Android blocks the network of a background app, and then
    // activeNetwork is null even though the phone is online.
    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities,
        ) {
            _networkStatus.value = networkCapabilities.toNetworkStatus()
        }

        override fun onLost(network: Network) {
            _networkStatus.value = NetworkStatus.Unavailable
        }
    }

    init {
        connectivityManager.registerDefaultNetworkCallback(networkCallback)
    }

    fun refresh() {
        _networkStatus.value = readNetworkStatus()
    }

    private fun readNetworkStatus(): NetworkStatus =
        connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)?.toNetworkStatus()
            ?: NetworkStatus.Unavailable

    private fun NetworkCapabilities.toNetworkStatus(): NetworkStatus {
        val isOnline = hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        return if (isOnline) NetworkStatus.Available else NetworkStatus.Unavailable
    }
}
