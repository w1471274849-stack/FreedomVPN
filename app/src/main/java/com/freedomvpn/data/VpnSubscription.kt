
package com.freedomvpn.app.data

/**
 * FreedomVPN 订阅信息
 */
data class VpnSubscription(
    val id: String,
    val name: String,
    val url: String,
    val lastUpdated: Long = 0L,
    val nodeCount: Int = 0,
    val enabled: Boolean = true,
    val status: String = "未更新"
)
