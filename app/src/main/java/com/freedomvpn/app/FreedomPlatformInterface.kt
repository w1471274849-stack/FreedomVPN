
package com.freedomvpn.app

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.net.NetworkCapabilities
import android.net.VpnService
import android.net.wifi.WifiManager
import android.os.Build
import android.util.Log

import io.nekohasekai.libbox.PlatformInterface
import io.nekohasekai.libbox.StringIterator
import io.nekohasekai.libbox.NetworkInterfaceIterator
import io.nekohasekai.libbox.TunOptions
import io.nekohasekai.libbox.RoutePrefix
import io.nekohasekai.libbox.RoutePrefixIterator
import io.nekohasekai.libbox.StringBox
import io.nekohasekai.libbox.WIFIState
import io.nekohasekai.libbox.ConnectionOwner
import io.nekohasekai.libbox.InterfaceUpdateListener
import io.nekohasekai.libbox.NeighborUpdateListener
import io.nekohasekai.libbox.NeighborEntryIterator
import io.nekohasekai.libbox.LocalDNSTransport
import io.nekohasekai.libbox.BridgeSession
import io.nekohasekai.libbox.BridgeOptions
import io.nekohasekai.libbox.PlatformUser
import io.nekohasekai.libbox.ShellSession
import io.nekohasekai.libbox.Notification

import java.net.InetAddress
import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetSocketAddress
import java.net.DatagramSocket
import java.net.Socket
import java.net.SocketAddress
import java.util.Collections

private const val PLATFORM_TAG = "FreedomPlatform"

private class FreedomStringIterator(
    private val values: List<String>
) : StringIterator {

    private var position = 0

    override fun hasNext(): Boolean {
        return position < values.size
    }

    override fun len(): Int {
        return values.size
    }

    override fun next(): String {
        if (!hasNext()) {
            throw NoSuchElementException("No more strings")
        }
        return values[position++]
    }
}

private class FreedomRoutePrefixIterator(
    private val values: List<RoutePrefix>
) : RoutePrefixIterator {

    private var position = 0

    override fun hasNext(): Boolean {
        return position < values.size
    }

    override fun next(): RoutePrefix {
        if (!hasNext()) {
            throw NoSuchElementException("No more routes")
        }
        return values[position++]
    }
}

class FreedomPlatformInterface(
    private val service: VpnService
) : PlatformInterface {

    private val context: Context =
        service.applicationContext

    private val connectivityManager =
        context.getSystemService(
            Context.CONNECTIVITY_SERVICE
        ) as ConnectivityManager

    private val wifiManager =
        context.applicationContext.getSystemService(
            Context.WIFI_SERVICE
        ) as WifiManager

    companion object {
        private const val TAG = PLATFORM_TAG
    }

    override fun openTun(options: TunOptions): Int {
        if (VpnService.prepare(service) != null) {
            throw IllegalStateException(
                "VPN permission not granted"
            )
        }

        val builder = service.Builder()
            .setSession("FreedomVPN")
            .setMtu(options.getMTU())

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            builder.setMetered(false)
        }

        try {
            val ipv4 = options.getInet4Address()
            while (ipv4.hasNext()) {
                val address = ipv4.next()
                builder.addAddress(
                    address.address(),
                    address.prefix()
                )
            }

            val ipv6 = options.getInet6Address()
            while (ipv6.hasNext()) {
                val address = ipv6.next()
                builder.addAddress(
                    address.address(),
                    address.prefix()
                )
            }

            if (options.getAutoRoute()) {
                val dns = options.getDNSServerAddress()
                while (dns.hasNext()) {
                    builder.addDnsServer(dns.next())
                }

                val routes4 = options.getInet4RouteRange()
                while (routes4.hasNext()) {
                    val route = routes4.next()
                    builder.addRoute(
                        route.address(),
                        route.prefix()
                    )
                }

                val routes6 = options.getInet6RouteRange()
                while (routes6.hasNext()) {
                    val route = routes6.next()
                    builder.addRoute(
                        route.address(),
                        route.prefix()
                    )
                }
            }

            val include = options.getIncludePackage()
            while (include.hasNext()) {
                builder.addAllowedApplication(include.next())
            }

            val exclude = options.getExcludePackage()
            while (exclude.hasNext()) {
                builder.addDisallowedApplication(exclude.next())
            }

            val tun = builder.establish()
                ?: throw IllegalStateException(
                    "Failed to establish VPN interface"
                )

            Log.i(TAG, "TUN interface established")

            // 将文件描述符所有权交给底层引擎。
            return tun.detachFd()

        } catch (e: Exception) {
            Log.e(TAG, "Open TUN failed", e)
            throw IllegalStateException(
                "Open TUN failed",
                e
            )
        }
    }

    override fun autoDetectInterfaceControl(fd: Int) {
        if (!service.protect(fd)) {
            Log.w(TAG, "Failed to protect socket: $fd")
        }
    }

    override fun cancelNotification(
        identifier: String,
        typeID: Int
    ) {
    }

    override fun checkPlatformShell() {
    }

    override fun clearDNSCache() {
    }

    override fun closeDefaultInterfaceMonitor(
        listener: InterfaceUpdateListener
    ) {
    }

    override fun closeNeighborMonitor(
        listener: NeighborUpdateListener
    ) {
    }

    override fun createBridge(
        options: BridgeOptions
    ): BridgeSession? {
        return null
    }

    override fun findConnectionOwner(
        ipProtocol: Int,
        sourceAddress: String,
        sourcePort: Int,
        destinationAddress: String,
        destinationPort: Int
    ): ConnectionOwner? {
        return null
    }

    override fun getInterfaces(): NetworkInterfaceIterator {
        return object : NetworkInterfaceIterator {
            override fun hasNext(): Boolean {
                return false
            }

            override fun next(): io.nekohasekai.libbox.NetworkInterface {
                throw NoSuchElementException(
                    "No network interfaces available"
                )
            }
        }
    }

    override fun includeAllNetworks(): Boolean {
        return false
    }

    override fun localDNSTransport(): LocalDNSTransport? {
        return null
    }

    override fun lookupSFTPServer(): String {
        return ""
    }

    override fun lookupUser(
        username: String
    ): PlatformUser? {
        return null
    }

    override fun openShellSession(
        user: PlatformUser,
        command: String,
        environ: StringIterator,
        term: String,
        rows: Int,
        cols: Int
    ): ShellSession? {
        return null
    }

    override fun readSystemSSHHostKey(): String {
        return ""
    }

    override fun readWIFIState(): WIFIState {
        return try {
            @Suppress("DEPRECATION")
            val info = wifiManager.connectionInfo

            WIFIState(
                info.ssid ?: "",
                info.bssid ?: ""
            )
        } catch (e: Exception) {
            Log.w(TAG, "Read Wi-Fi state failed", e)
            WIFIState("", "")
        }
    }

    override fun registerMyInterface(name: String) {
        Log.i(TAG, "Register interface: $name")
    }

    override fun sendNotification(
        notification: Notification
    ) {
    }

    override fun startDefaultInterfaceMonitor(
        listener: InterfaceUpdateListener
    ) {
    }

    override fun startNeighborMonitor(
        listener: NeighborUpdateListener
    ) {
    }

    override fun tailscaleHostname(): String {
        return ""
    }

    override fun underAppStore(): Boolean {
        return false
    }

    override fun underNetworkExtension(): Boolean {
        return false
    }

    override fun usePlatformAutoDetectInterfaceControl(): Boolean {
        return true
    }

    override fun usePlatformBridge(): Boolean {
        return false
    }

    override fun usePlatformShell(): Boolean {
        return false
    }

}
