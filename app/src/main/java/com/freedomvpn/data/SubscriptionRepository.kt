package com.freedomvpn.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * FreedomVPN 本地订阅管理
 * 使用 SharedPreferences 保存订阅数据
 */
class SubscriptionRepository(context: Context) {

    private val preferences = context.applicationContext
        .getSharedPreferences("freedom_vpn_subscriptions", Context.MODE_PRIVATE)

    private val subscriptions = mutableListOf<VpnSubscription>()

    init {
        load()
    }

    @Synchronized
    fun getAll(): List<VpnSubscription> {
        return subscriptions.toList()
    }

    @Synchronized
    fun add(subscription: VpnSubscription): Boolean {
        if (subscription.url.isBlank()) return false
        if (subscriptions.any { it.url == subscription.url }) return false

        subscriptions.add(subscription)
        save()
        return true
    }

    @Synchronized
    fun delete(id: String): Boolean {
        val removed = subscriptions.removeAll { it.id == id }
        if (removed) save()
        return removed
    }

    @Synchronized
    fun findById(id: String): VpnSubscription? {
        return subscriptions.find { it.id == id }
    }

    @Synchronized
    fun update(subscription: VpnSubscription): Boolean {
        val index = subscriptions.indexOfFirst {
            it.id == subscription.id
        }

        if (index == -1) return false

        subscriptions[index] = subscription
        save()
        return true
    }

    @Synchronized
    fun clear() {
        subscriptions.clear()
        save()
    }

    private fun save() {
        val jsonArray = JSONArray()

        subscriptions.forEach { item ->
            val json = JSONObject().apply {
                put("id", item.id)
                put("name", item.name)
                put("url", item.url)
                put("lastUpdated", item.lastUpdated)
                put("nodeCount", item.nodeCount)
                put("enabled", item.enabled)
                put("status", item.status)
            }
            jsonArray.put(json)
        }

        preferences.edit()
            .putString("subscriptions", jsonArray.toString())
            .apply()
    }

    private fun load() {
        subscriptions.clear()

        val savedData = preferences.getString("subscriptions", null)
            ?: return

        try {
            val jsonArray = JSONArray(savedData)

            for (i in 0 until jsonArray.length()) {
                val json = jsonArray.getJSONObject(i)

                subscriptions.add(
                    VpnSubscription(
                        id = json.getString("id"),
                        name = json.getString("name"),
                        url = json.getString("url"),
                        lastUpdated = json.optLong("lastUpdated", 0L),
                        nodeCount = json.optInt("nodeCount", 0),
                        enabled = json.optBoolean("enabled", true),
                        status = json.optString("status", "未更新")
                    )
                )
            }
        } catch (_: Exception) {
            subscriptions.clear()
        }
    }
}