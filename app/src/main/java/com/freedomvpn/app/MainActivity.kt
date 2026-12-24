package com.freedomvpn.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freedomvpn.app.data.ManualVpnNode
import com.freedomvpn.app.data.SubscriptionRepository
import com.freedomvpn.app.ui.ManualNodeScreen
import com.freedomvpn.app.ui.SubscriptionScreen

private val Navy = Color(0xFF081426)
private val CardBlue = Color(0xFF142944)
private val AccentBlue = Color(0xFF36A8FF)
private val MutedText = Color(0xFF91A8C3)

data class VpnNode(
    val name: String,
    val flag: String,
    val location: String,
    val protocol: String = ""
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FreedomVPNApp()
        }
    }
}

@Composable
fun FreedomVPNApp() {
    var connected by remember { mutableStateOf(false) }
    var lightTheme by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showManualNodeScreen by remember {
        mutableStateOf(false)
    }

    val context = LocalContext.current

    val subscriptionRepository = remember {
        SubscriptionRepository(context)
    }

    var nodes by remember {
        mutableStateOf(
            listOf(
                VpnNode("美国", "🇺🇸", "United States"),
                VpnNode("日本", "🇯🇵", "Japan"),
                VpnNode("香港", "🇭🇰", "Hong Kong"),
                VpnNode("新加坡", "🇸🇬", "Singapore")
            ) + subscriptionRepository.getAllManualNodes().map { manualNode ->
                VpnNode(
                    name = manualNode.name,
                    flag = when (manualNode.country) {
                        "美国" -> "🇺🇸"
                        "日本" -> "🇯🇵"
                        "香港" -> "🇭🇰"
                        "新加坡" -> "🇸🇬"
                        else -> "🌐"
                    },
                    location = manualNode.country,
                    protocol = manualNode.protocol
                )
            }
        )
    }

    var selectedNode by remember {
        mutableStateOf(nodes[0])
    }

    val bg = if (lightTheme) Color(0xFFF2F6FC) else Navy
    val card = if (lightTheme) Color.White else CardBlue
    val fg = if (lightTheme) Color(0xFF14243A) else Color.White
    val secondary = if (lightTheme) Color(0xFF63758B) else MutedText

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bg)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "FreedomVPN",
                        color = fg,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "自由连接 · 安全上网",
                        color = secondary,
                        fontSize = 12.sp
                    )
                }

                TextButton(
                    onClick = {
                        lightTheme = !lightTheme
                    }
                ) {
                    Text(
                        if (lightTheme) "☀ 浅色" else "☾ 深色",
                        color = AccentBlue
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (showManualNodeScreen) {
                    ManualNodeScreen(
                        repository = subscriptionRepository,
                        onNodeAdded = { manualNode ->
                            val newNode = VpnNode(
                                name = manualNode.name,
                                flag = when (manualNode.country) {
                                    "美国" -> "🇺🇸"
                                    "日本" -> "🇯🇵"
                                    "香港" -> "🇭🇰"
                                    "新加坡" -> "🇸🇬"
                                    else -> "🌐"
                                },
                                location = manualNode.country,
                                protocol = manualNode.protocol
                            )

                            nodes = (nodes + newNode)
                                .distinctBy { it.name + it.protocol }

                            selectedNode = newNode
                            showManualNodeScreen = false
                        },
                        onBack = {
                            showManualNodeScreen = false
                        }
                    )
                } else {
                    when (selectedTab) {
                        0 -> HomePage(
                            connected,
                            { connected = !connected },
                            selectedNode,
                            card,
                            fg,
                            secondary
                        )

                        1 -> NodePage(
                            nodes,
                            selectedNode,
                            { selectedNode = it },
                            card,
                            fg,
                            secondary,
                            onAddManual = {
                                showManualNodeScreen = true
                            }
                        )

                        2 -> MonitorPage(
                            card,
                            fg,
                            secondary
                        )

                        3 -> SubscriptionScreen(
                            repository = subscriptionRepository,
                            onNodesImported = { importedNodes ->
                                val newNodes = importedNodes.map { node ->
                                    VpnNode(
                                        name = node.name,
                                        flag = "🌐",
                                        location = node.protocol,
                                        protocol = node.protocol
                                    )
                                }

                                nodes = (nodes + newNodes)
                                    .distinctBy { it.name + it.protocol }
                            }
                        )

                        4 -> ProfilePage(
                            card,
                            fg,
                            secondary,
                            lightTheme
                        )
                    }
                }
            }

            if (!showManualNodeScreen) {
                NavigationBar(
                    containerColor = card
                ) {
                    val tabs = listOf("首页", "节点", "监控", "订阅", "我的")
                    val icons = listOf("⌂", "◎", "▥", "⇧", "●")

                    tabs.forEachIndexed { index, title ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = {
                                Text(icons[index], fontSize = 20.sp)
                            },
                            label = {
                                Text(title)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AccentBlue,
                                selectedTextColor = AccentBlue,
                                unselectedIconColor = secondary,
                                unselectedTextColor = secondary,
                                indicatorColor = if (lightTheme) {
                                    Color(0xFFDCEEFF)
                                } else {
                                    Color(0xFF203D5D)
                                }
                            )
                        )
                    }
                }
            }
        }
    }
}

// 首页
@Composable
fun HomePage(
    connected: Boolean,
    onConnect: () -> Unit,
    node: VpnNode,
    card: Color,
    fg: Color,
    secondary: Color
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = card)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("当前连接状态", color = secondary)
                Spacer(Modifier.height(20.dp))

                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .background(
                            Brush.linearGradient(
                                listOf(AccentBlue, Color(0xFF6558E8))
                            ),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = onConnect,
                        modifier = Modifier.size(125.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF10223B)
                        )
                    ) {
                        Text(
                            if (connected) "断开" else "连接",
                            fontSize = 23.sp,
                            color = Color.White
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    if (connected) "已连接（演示状态）" else "尚未连接",
                    color = if (connected) Color(0xFF35D49A) else secondary
                )

                Spacer(Modifier.height(24.dp))

                Text("当前节点", color = secondary)
                Spacer(Modifier.height(8.dp))

                Text(
                    "${node.flag}  ${node.name}",
                    color = fg,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    node.location,
                    color = secondary,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            "连接信息",
            color = fg,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        StatusCard(
            "连接协议",
            if (node.protocol.isBlank()) "尚未配置" else node.protocol,
            card,
            fg,
            secondary,
            Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        StatusCard(
            "网络状态",
            "等待真实 VPN 引擎接入",
            card,
            fg,
            secondary,
            Modifier.fillMaxWidth()
        )
    }
}

// 节点页面
@Composable
fun NodePage(
    nodes: List<VpnNode>,
    selected: VpnNode,
    onSelect: (VpnNode) -> Unit,
    card: Color,
    fg: Color,
    secondary: Color,
    onAddManual: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Text(
            "选择节点",
            color = fg,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(6.dp))

        Text("选择你想使用的地区", color = secondary)

        Spacer(Modifier.height(18.dp))

        Button(
            onClick = onAddManual,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("＋ 手动添加节点")
        }

        Spacer(Modifier.height(18.dp))

        nodes.forEach { node ->
            val isSelected = selected == node

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clickable {
                        onSelect(node)
                    },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = card
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(node.flag, fontSize = 34.sp)

                    Spacer(Modifier.width(14.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            node.name,
                            color = fg,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            node.location,
                            color = secondary,
                            fontSize = 12.sp
                        )

                        Text(
                            if (node.protocol.isBlank()) {
                                "协议：待配置"
                            } else {
                                "协议：${node.protocol}"
                            },
                            color = secondary,
                            fontSize = 11.sp
                        )

                        Text(
                            "延迟：待检测",
                            color = secondary,
                            fontSize = 11.sp
                        )
                    }

                    Text(
                        if (isSelected) "已选择" else "选择",
                        color = if (isSelected) {
                            Color(0xFF35D49A)
                        } else {
                            AccentBlue
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Text(
            "注意：示例节点尚未配置真实服务器，手动添加节点也需要后续接入 VPN 引擎。",
            color = secondary,
            fontSize = 11.sp
        )
    }
}

// 监控页面
@Composable
fun MonitorPage(
    card: Color,
    fg: Color,
    secondary: Color
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Text(
            "网络监控",
            color = fg,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(18.dp))

        StatusCard(
            "实时下载速度",
            "— MB/s",
            card,
            fg,
            secondary,
            Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        StatusCard(
            "实时上传速度",
            "— MB/s",
            card,
            fg,
            secondary,
            Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        StatusCard(
            "累计流量",
            "等待真实连接",
            card,
            fg,
            secondary,
            Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = card)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text("网络状态", color = fg, fontSize = 19.sp)
                Spacer(Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatusCard(
                        "下载速度",
                        "— MB/s",
                        card,
                        fg,
                        secondary,
                        Modifier.weight(1f)
                    )

                    StatusCard(
                        "上传速度",
                        "— MB/s",
                        card,
                        fg,
                        secondary,
                        Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

// 我的页面
@Composable
fun ProfilePage(
    card: Color,
    fg: Color,
    secondary: Color,
    lightTheme: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Text(
            "我的",
            color = fg,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(18.dp))

        listOf(
            "应用名称" to "FreedomVPN",
            "应用版本" to "1.0",
            "主题模式" to if (lightTheme) "浅色模式" else "深色模式",
            "订阅管理" to "请使用底部订阅页面",
            "服务器管理" to "手动添加节点",
            "关于我们" to "FreedomVPN"
        ).forEach { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = card),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(item.first, color = fg)
                    Text(item.second, color = secondary)
                }
            }
        }
    }
}

// 通用状态卡片
@Composable
fun StatusCard(
    title: String,
    value: String,
    card: Color,
    fg: Color,
    secondary: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = card),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                title,
                color = secondary,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(8.dp))

            Text(
                value,
                color = fg,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}