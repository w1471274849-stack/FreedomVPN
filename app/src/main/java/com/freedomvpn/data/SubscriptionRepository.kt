
package com.freedomvpn.app.data

/**
 * FreedomVPN 订阅管理仓库
 *
 * 当前版本使用内存保存。
 * 后续升级为 DataStore 本地持久化。
 */
class SubscriptionRepository {

    private val subscriptions = mutableListOf<VpnSubscription>()

    /**
     * 获取全部订阅
     */
    fun getAll(): List<VpnSubscription> {
        return subscriptions.toList()
    }

    /**
     * 添加订阅
     */
    fun add(subscription: VpnSubscription): Boolean {
        if (subscription.url.isBlank()) return false

        if (subscriptions.any { it.url == subscription.url }) {
            return false
        }

        subscriptions.add(subscription)
        return true
    }

    /**
     * 删除订阅
     */
    fun delete(id: String): Boolean {
        return subscriptions.removeAll { it.id == id }
    }

    /**
     * 根据 ID 查询订阅
     */
    fun findById(id: String): VpnSubscription? {
        return subscriptions.find { it.id == id }
    }

    /**
     * 更新订阅
     */
    fun update(subscription: VpnSubscription): Boolean {
        val index = subscriptions.indexOfFirst {
            it.id == subscription.id
        }

        if (index == -1) return false

        subscriptions[index] = subscription
        return true
    }

    /**
     * 清空全部订阅
     */
    fun clear() {
        subscriptions.clear()
    }
}
