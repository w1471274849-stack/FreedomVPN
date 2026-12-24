package com.freedomvpn.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * FreedomVPN 本地数据管理
 */
class SubscriptionRepository(context: Context) {

    private val preferences = context.applicationContext
        .getSharedPreferences(
            "freedom_vpn_subscriptions",
            Context.MODE_PRIVATE
        )

    private val subscriptions = mutableListOf<VpnSubscription>()
    private val manualNodes = mutableListOf<ManualVpnNode>()

    init {
        loadSubscriptions()
        loadManualNodes()
    }

    // =========================
    // 订阅管理
    // =========================

    @Synchronized
    fun getAll(): List<VpnSubscription> {
        return subscriptions.toList()
    }

    @Synchronized
    fun add(subscription: VpnSubscription): Boolean {
        if (subscription.url.isBlank()) return false
        if (subscriptions.any { it.url == subscription.url }) return false

        subscriptions.add(subscription)
        saveSubscriptions()
        return true
    }

    @Synchronized
    fun delete(id: String): Boolean {
        val removed = subscriptions.removeAll { it.id == id }
        if (removed) saveSubscriptions()
        return removed
    }

    @Synchronized
    fun update(subscription: VpnSubscription): Boolean {
        val index = subscriptions.indexOfFirst {
            it.id == subscription.id
        }

        if (index == -1) return false

        subscriptions[index] = subscription
        saveSubscriptions()
        return true
    }

    // =========================
    // 手动节点管理
    // =========================

    @Synchronized
    fun getAllManualNodes(): List<ManualVpnNode> {
        return manualNodes.toList()
    }

    @Synchronized
    fun addManualNode(node: ManualVpnNode): Boolean {
        if (node.name.isBlank()) return false
        if (node.server.isBlank()) return false
        if (node.port !in 1..65535) return false

        if (manualNodes.any {
                it.server == node.server &&
                it.port == node.port
            }) {
            return false
        }

        manualNodes.add(node)
        saveManualNodes()
        return true
    }

    @Synchronized
    fun deleteManualNode(id: String): Boolean {
        val removed = manualNodes.removeAll {
            it.id == id
        }

        if (removed) saveManualNodes()
        return removed
    }

    @Synchronized
    fun updateManualNode(node: ManualVpnNode): Boolean {
        val index = manualNodes.indexOfFirst {
            it.id == node.id
        }

        if (index == -1) return false

        manualNodes[index] = node
        saveManualNodes()
        return true
    }

    // =========================
    // 保存订阅
    // =========================

    private fun saveSubscriptions() {
        val array = JSONArray()

        subscriptions.forEach { item ->
            array.put(JSONObject().apply {
                put("id", item.id)
                put("name", item.name)
                put("url", item.url)
                put("lastUpdated", item.lastUpdated)
                put("nodeCount", item.nodeCount)
                put("enabled", item.enabled)
                put("status", item.status)
            })
        }

        preferences.edit()
            .putString("subscriptions", array.toString())
            .apply()
    }

    // =========================
    // 读取订阅
    // =========================

    private fun loadSubscriptions() {
        subscriptions.clear()

        val saved = preferences.getString("subscriptions", null)
            ?: return

        try {
            val array = JSONArray(saved)

            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)

                subscriptions.add(
                    VpnSubscription(
                        id = item.getString("id"),
                        name = item.getString("name"),
                        url = item.getString("url"),
                        lastUpdated = item.optLong("lastUpdated", 0L),
                        nodeCount = item.optInt("nodeCount", 0),
                        enabled = item.optBoolean("enabled", true),
                        status = item.optString("status", "未更新")
                    )
                )
            }
        } catch (_: Exception) {
            subscriptions.clear()
        }
    }

    // =========================
    // 保存手动节点
    // =========================

    private fun saveManualNodes() {
        val array = JSONArray()

        manualNodes.forEach { node ->
            array.put(JSONObject().apply {
                put("id", node.id)
                put("name", node.name)
                put("country", node.country)
                put("protocol", node.protocol)
                put("server", node.server)
                put("port", node.port)
                put("password", node.password)
                put("uuid", node.uuid)
                put("remark", node.remark)
            })
        }

        preferences.edit()
            .putString("manual_nodes", array.toString())
            .apply()
    }

    // =========================
    // 读取手动节点
    // =========================

    private fun loadManualNodes() {
        manualNodes.clear()

        val saved = preferences.getString("manual_nodes", null)
            ?: return
        try {
            val array = JSONArray(saved)

            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)

                manualNodes.add(
                    ManualVpnNode(
                        id = item.getString("id"),
                        name = item.getString("name"),
                        country = item.getString("country"),
                        protocol = item.getString("protocol"),
                        server = item.getString("server"),
                        port = item.getInt("port"),
                        password = item.optString("password", ""),
                        uuid = item.optString("uuid", ""),
                        remark = item.optString("remark", "")
                    )
                )
            }
        } catch (_: Exception) {
            manualNodes.clear()
        }
    }
}