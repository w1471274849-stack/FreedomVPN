
package com.freedomvpn.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import android.util.Log

class FreedomVpnService : VpnService() {

    companion object {
        const val ACTION_START =
            "com.freedomvpn.app.START_VPN"

        const val ACTION_STOP =
            "com.freedomvpn.app.STOP_VPN"

        private const val TAG = "FreedomVPN"
        private const val CHANNEL_ID = "freedom_vpn_channel"
        private const val NOTIFICATION_ID = 1001
    }

    private var vpnInterface: ParcelFileDescriptor? = null

    private var isRunning = false

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {
        when (intent?.action) {
            ACTION_START -> startVpn()
            ACTION_STOP -> stopVpn()
            else -> Log.w(TAG, "Unknown VPN action")
        }

        return START_NOT_STICKY
    }

    private fun startVpn() {
        if (isRunning) {
            Log.i(TAG, "VPN is already running")
            return
        }

        try {
            startForeground(
                NOTIFICATION_ID,
                createNotification()
            )

            Log.i(TAG, "VPN service foreground started")

            // 下一阶段由 sing-box libbox 接管 TUN 创建。
            // 在引擎尚未接入前，不建立空 TUN，
            // 避免手机网络流量被截断。

            Log.i(TAG, "Waiting for sing-box engine")
        } catch (e: Exception) {
            Log.e(TAG, "VPN start failed", e)
            stopVpn()
        }
    }

    private fun stopVpn() {
        try {
            vpnInterface?.close()
            vpnInterface = null

            isRunning = false

            Log.i(TAG, "VPN interface closed")
        } catch (e: Exception) {
            Log.e(TAG, "VPN stop failed", e)
        }

        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createNotification(): Notification {
        val manager =
            getSystemService(NotificationManager::class.java)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "FreedomVPN VPN 服务",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "显示 FreedomVPN 运行状态"
                setShowBadge(false)
            }

            manager.createNotificationChannel(channel)
        }

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
                .setContentTitle("FreedomVPN")
                .setContentText("VPN 服务正在准备")
                .setSmallIcon(android.R.drawable.stat_sys_warning)
                .setOngoing(true)
                .setCategory(Notification.CATEGORY_SERVICE)
                .build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
                .setContentTitle("FreedomVPN")
                .setContentText("VPN 服务正在准备")
                .setSmallIcon(android.R.drawable.stat_sys_warning)
                .setOngoing(true)
                .build()
        }
    }

    override fun onRevoke() {
        Log.w(TAG, "VPN permission revoked")
        stopVpn()
        super.onRevoke()
    }

    override fun onDestroy() {
        Log.i(TAG, "FreedomVPN service destroyed")
        stopVpn()
        super.onDestroy()
    }
}
