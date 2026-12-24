
package com.freedomvpn.app.vpn

import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.util.Base64

/**
 * 解析后的 VPN 节点链接
 */
data class ParsedServerLink(
    val name: String,
    val protocol: String,
    val uri: String
)

/**
 * 订阅解析结果
 */
data class SubscriptionParseResult(
    val nodes: List<ParsedServerLink>,
    val unsupportedLines: List<String>,
    val error: String? = null
)

/**
 * FreedomVPN 订阅解析器
 *
 * 当前支持识别：
 * VLESS、VMess、Trojan、Shadowsocks
 *
 * 注意：这里只识别和提取节点链接，
 * 尚未解析完整协议参数，也不会建立 VPN 连接。
 */
object SubscriptionParser {

    private val supportedSchemes = listOf(
        "vless://",
        "vmess://",
        "trojan://",
        "ss://"
    )

    fun parse(content: String): SubscriptionParseResult {
        if (content.isBlank()) {
            return SubscriptionParseResult(
                nodes = emptyList(),
                unsupportedLines = emptyList(),
                error = "订阅内容为空"
            )
        }

        val decodedContent = decodeContent(content)
            .removePrefix("\uFEFF")

        val nodes = mutableListOf<ParsedServerLink>()
        val unsupported = mutableListOf<String>()

        decodedContent
            .lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .forEach { line ->

                val scheme = supportedSchemes.firstOrNull {
                    line.startsWith(it, ignoreCase = true)
                }

                if (scheme == null) {
                    unsupported.add(line)
                } else {
                    nodes.add(
                        ParsedServerLink(
                            name = extractName(line, nodes.size + 1),
                            protocol = scheme.removeSuffix("://")
                                .uppercase(),
                            uri = line
                        )
                    )
                }
            }

        return SubscriptionParseResult(
            nodes = nodes,
            unsupportedLines = unsupported,
            error = if (nodes.isEmpty()) {
                "没有识别到支持的节点链接"
            } else {
                null
            }
        )
    }

    /**
     * 尝试解码 Base64 订阅内容。
     * 如果原内容已经是普通文本，则保留原内容。
     */
    private fun decodeContent(content: String): String {
        val trimmed = content.trim()

        if (supportedSchemes.any {
                trimmed.startsWith(it, ignoreCase = true)
            }) {
            return trimmed
        }

        val compact = trimmed.filterNot { it.isWhitespace() }

        return try {
            String(
                Base64.getDecoder().decode(compact),
                StandardCharsets.UTF_8
            )
        } catch (_: IllegalArgumentException) {
            try {
                String(
                    Base64.getUrlDecoder().decode(compact),
                    StandardCharsets.UTF_8
                )
            } catch (_: IllegalArgumentException) {
                content
            }
        }
    }

    /**
     * 从链接末尾提取节点名称。
     */
    private fun extractName(
        uri: String,
        index: Int
    ): String {
        val fragment = uri.substringAfter("#", "")

        if (fragment.isBlank()) {
            return "服务器节点 $index"
        }

        return try {
            URLDecoder.decode(
                fragment,
                StandardCharsets.UTF_8.name()
            )
        } catch (_: Exception) {
            fragment
        }
    }
}
