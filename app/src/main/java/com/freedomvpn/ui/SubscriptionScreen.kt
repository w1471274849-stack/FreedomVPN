
package com.freedomvpn.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.freedomvpn.app.data.SubscriptionRepository
import com.freedomvpn.app.data.VpnSubscription
import com.freedomvpn.app.vpn.ParsedServerLink
import com.freedomvpn.app.vpn.SubscriptionParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

@Composable
fun SubscriptionScreen(
    repository: SubscriptionRepository,
    onNodesImported: (List<ParsedServerLink>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var importedNodes by remember {
        mutableStateOf<List<ParsedServerLink>>(emptyList())
    }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "订阅管理",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "添加订阅链接，自动获取支持的 VPN 节点。",
            style = MaterialTheme.typography.bodyMedium
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("订阅名称") },
            placeholder = { Text("例如：我的美国节点") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = url,
            onValueChange = { url = it },
            label = { Text("订阅链接") },
            placeholder = { Text("请粘贴 HTTPS 订阅链接") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )

        Button(
            onClick = {
                if (name.isBlank() || url.isBlank()) {
                    message = "请填写订阅名称和链接"
                    return@Button
                }

                val subscriptionUrl = url.trim()
                val parsedUrl = try {
                    URL(subscriptionUrl)
                } catch (_: Exception) {
                    message = "订阅链接格式不正确"
                    return@Button
                }

                if (parsedUrl.protocol != "https" ||
                    parsedUrl.host.isBlank()
                ) {
                    message = "为了安全，目前只支持 HTTPS 订阅链接"
                    return@Button
                }

                scope.launch {
                    loading = true
                    message = "正在获取订阅内容……"

                    try {
                        val content = withContext(Dispatchers.IO) {
                            downloadSubscription(subscriptionUrl)
                        }

                        val result = SubscriptionParser.parse(content)

                        if (result.nodes.isEmpty()) {
                            message = result.error ?: "没有找到可用节点"
                        } else {
                            val subscription = VpnSubscription(
                                id = UUID.randomUUID().toString(),
                                name = name.trim(),
                                url = subscriptionUrl,
                                lastUpdated = System.currentTimeMillis(),
                                nodeCount = result.nodes.size,
                                enabled = true,
                                status = "导入成功"
                            )

                            if (repository.add(subscription)) {
                                importedNodes = result.nodes
                                onNodesImported(result.nodes)
                                message = "导入成功，共识别 ${result.nodes.size} 个节点"
                            } else {
                                message = "该订阅已存在或无法添加"
                            }
                        }
                    } catch (e: Exception) {
                        message = "导入失败：${e.message ?: "网络错误"}"
                    } finally {
                        loading = false
                    }
                }
            },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
                Spacer(Modifier.width(8.dp))
                Text("正在导入")
            } else {
                Text("导入订阅")
            }
        }

        if (message.isNotBlank()) {
            Text(
                text = message,
                color =
MaterialTheme.colorScheme.primary
            )
        }

        if (importedNodes.isNotEmpty()) {
            HorizontalDivider()

            Text(
                text = "识别到的节点",
                style = MaterialTheme.typography.titleLarge
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(importedNodes) { node ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Text(
                                text = node.name,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = node.protocol,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 通过 HTTPS 下载订阅内容。
 */
private fun downloadSubscription(url: String): String {
    val connection = URL(url).openConnection() as HttpURLConnection

    try {
        connection.requestMethod = "GET"
        connection.connectTimeout = 15000
        connection.readTimeout = 15000
        connection.instanceFollowRedirects = false
        connection.setRequestProperty(
            "User-Agent",
            "FreedomVPN/1.0"
        )

        val responseCode = connection.responseCode

        if (responseCode !in 200..299) {
            throw IllegalStateException("服务器返回状态码 $responseCode")
        }

        val input = connection.inputStream
        val output = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0

        input.use {
            while (true) {
                val count = it.read(buffer)
                if (count == -1) break

                total += count
                if (total > 2 * 1024 * 1024) {
                    throw IllegalStateException("订阅内容超过 2 MB")
                }

                output.write(buffer, 0, count)
            }
        }

        return output.toString("UTF-8")
    } finally {
        connection.disconnect()
    }
}
