
package com.freedomvpn.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.IBinder
import android.util.Log

import io.nekohasekai.libbox.Libbox
import io.nekohasekai.libbox.SetupOptions
import io.nekohasekai.libbox.CommandServer
import io.nekohasekai.libbox.CommandServerHandler
import io.nekohasekai.libbox.SystemProxyStatus
import io.nekohasekai.libbox.OverrideOptions

class FreedomVpnService : VpnService(), CommandServerHandler {

    companion object {
        private const val TAG = "FreedomVPN"
        private const val NOTIFICATION_CHANNEL_ID =
            "freedomvpn_service"
        private const val NOTIFICATION_ID = 1001

        const val ACTION_START =
            "com.freedomvpn.app.START_VPN"

        const val ACTION_STOP =
            "com.freedomvpn.app.STOP_VPN"
    }

    private var commandServer: CommandServer? = null
    private var engineReady = false
    private var isRunning = false

    override fun connectSSHAgent(): Int {
        Log.i(TAG, "SSH agent is not enabled")
        return 0
    }

    override fun getSystemProxyStatus(): SystemProxyStatus {
        return SystemProxyStatus().apply {
            setAvailable(false)
            setEnabled(false)
        }
    }

    override fun serviceReload() {
        Log.i(TAG, "Service reload requested")
    }

    override fun serviceStop() {
        stopEngine()
    }

    override fun setSystemProxyEnabled(enabled: Boolean) {
        Log.i(TAG, "System proxy request: $enabled")
    }

    override fun triggerNativeCrash() {
        Log.w(TAG, "Native crash request ignored")
    }

    override fun writeDebugMessage(message: String) {
        Log.d(TAG, message)
    }

    private fun initializeEngine() {
        if (engineReady) return

        val baseDir = filesDir
        val workingDir = getExternalFilesDir(null) ?: filesDir
        val tempDir = cacheDir

        baseDir.mkdirs()
        workingDir.mkdirs()
        tempDir.mkdirs()

        val options = SetupOptions().apply {
            setBasePath(baseDir.absolutePath)
            setWorkingPath(workingDir.absolutePath)
            setTempPath(tempDir.absolutePath)
            setFixAndroidStack(true)
            setCommandServerListenPort(0)
            setCommandServerSecret("")
            setLogMaxLines(3000)
            setDebug(false)
            setCrashReportSource("FreedomVPN")
            setAppVersion("1")
            setAppMarketingVersion("1.0")
            setOomKillerEnabled(false)
            setOomKillerDisabled(true)
            setOomMemoryLimit(0L)
            setPowerReportEnabled(false)
            setPlatformMetadata("Android")
        }

        Libbox.setup(options)
        engineReady = true

        Log.i(TAG, "sing-box engine initialized")
    }

    private fun startCommandServer() {
        try {
            val platform = FreedomPlatformInterface(this)
            val server = Libbox.newCommandServer(this, platform)

            server.start()
            commandServer = server

            Log.i(TAG, "sing-box command server started")
        } catch (e: Exception) {
            Log.e(TAG, "Command server start failed", e)
            throw e
        }
    }

    private fun startProxy(configContent: String) {
        val server = commandServer
            ?: throw IllegalStateException(
                "Command server is not ready"
            )

        require(configContent.isNotBlank()) {
            "VPN configuration is empty"
        }

        val options = OverrideOptions()

        server.startOrReloadService(
            configContent,
            options
        )

        isRunning = true
        Log.i(TAG, "sing-box service started")
    }

    private fun stopEngine() {
        try {
            commandServer?.closeService()
            commandServer?.close()
            commandServer = null

            isRunning = false
            engineReady = false

            Log.i(TAG, "sing-box engine stopped")
        } catch (e: Exception) {
            Log.e(TAG, "Stop engine failed", e)
        }
    }

    private fun showForegroundNotification() {
        val channelId = NOTIFICATION_CHANNEL_ID

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "FreedomVPN VPN 服务",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "显示 FreedomVPN 服务状态"
            }

            val manager =
                getSystemService(NotificationManager::class.java)

            manager.createNotificationChannel(channel)
        }

        val notification = Notification.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle("FreedomVPN")
            .setContentText("服务正在启动，尚未确认 VPN 连接")
            .setOngoing(true)
            .setCategory(Notification.CATEGORY_SERVICE)
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .build()

        startForeground(NOTIFICATION_ID, notification)
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {
        when (intent?.action) {
            ACTION_START -> {
                try {
                    showForegroundNotification()

                    initializeEngine()
                    startCommandServer()

                    Log.i(
                        TAG,
                        "Engine initialized; waiting for a valid VPN configuration"
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "VPN initialization failed", e)

                    stopEngine()
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                }
            }

            ACTION_STOP -> {
                stopEngine()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }

            else -> {
                Log.w(TAG, "Unknown VPN service action")
                stopSelf()
            }
        }

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        stopEngine()
        stopForeground(STOP_FOREGROUND_REMOVE)

        super.onDestroy()

        Log.i(TAG, "VPN service destroyed")
    }

    override fun onBind(intent: Intent?): IBinder? {
        return super.onBind(intent)
    }
}
