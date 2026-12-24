package com.freedomvpn.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF081426)
private val CardBlue = Color(0xFF142944)
private val AccentBlue = Color(0xFF36A8FF)
private val MutedText = Color(0xFF91A8C3)

data class VpnNode(
    val name: String,
    val flag: String,
    val location: String,
    val description: String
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

    val nodes = remember {
        listOf(
            VpnNode("美国", "🇺🇸", "United States", "美国地区示例节点"),
            VpnNode("日本", "🇯🇵", "Japan", "日本地区示例节点"),
            VpnNode("香港", "🇭🇰", "Hong Kong", "香港地区示例节点"),
            VpnNode("新加坡", "🇸🇬", "Singapore", "新加坡地区示例节点")
        )
    }

    var selectedNode by remember { mutableStateOf(nodes[0]) }

    val background = if (lightTheme) Color(0xFFF2F6FC) else Navy
    val card = if (lightTheme) Color.White else CardBlue
    val textColor = if (lightTheme) Color(0xFF14243A) else Color.White
    val secondary = if (lightTheme) Color(0xFF63758B) else MutedText

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(background)
                .padding(horizontal = 18.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "FreedomVPN",
                        color = textColor,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "自由连接 · 安全上网",
                        color = secondary,
                        fontSize = 12.sp
                    )
                }

                TextButton(onClick = {
                    lightTheme = !lightTheme
                }) {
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
                when (selectedTab) {
                    0 -> HomeScreen(
                        connected,
                        { connected = !connected },
                        selectedNode,
                        card,
                        textColor,
                        secondary
                    )

                    1 -> NodeScreen(
                        nodes,
                        selectedNode,
                        { selectedNode = it },
                        card,
                        textColor,
                        secondary
                    )

                    2 -> MonitorScreen(
                        card,
                        textColor,
                        secondary
                    )

                    else -> ProfileScreen(
                        card,
                        textColor,
                        secondary,
                        lightTheme
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                listOf("首页", "节点", "监控", "我的")
                    .forEachIndexed { index, title ->
                        TextButton(
                            onClick = { selectedTab = index }
                        ) {
                            Text(
                                title,
                                color = if (selectedTab == index)
                                    AccentBlue else secondary,
                                fontWeight = if (selectedTab == index)
                                    FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
            }
        }
    }
}

@Composable
fun HomeScreen(
    connected: Boolean,
    onConnect: () -> Unit,
    selectedNode: VpnNode,
    card: Color,
    textColor: Color,
    secondary: Color
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = card),
            shape = RoundedCornerShape(24.dp)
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
                            color = Color.White,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                Text(
                    if (connected) "演示状态：已连接"
                    else "尚未连接 VPN",
                    color = if (connected)
                        Color(0xFF35D49A) else secondary,
                    fontSize = 16.sp
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    "当前版本为界面演示",
                    color = secondary,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "当前节点",
            color = textColor,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = card),
            shape = RoundedCornerShape(18.dp)
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(selectedNode.flag, fontSize = 30.sp)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        selectedNode.name,
                        color = textColor,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        selectedNode.location,
                        color = secondary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            "网络状态",
            color = textColor,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatusCard(
                "下载速度", "— MB/s", card, textColor, secondary,
                Modifier.weight(1f)
            )
            StatusCard(
                "上传速度", "— MB/s", card, textColor, secondary,
                Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun NodeScreen(
    nodes: List<VpnNode>,
    selectedNode: VpnNode,
    onSelect: (VpnNode) -> Unit,
    card: Color,
    textColor: Color,
    secondary: Color
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Spacer(Modifier.height(12.dp))

        Text(
            "选择节点",
            color = textColor,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(6.dp))

        Text(
            "选择你想使用的地区",
            color = secondary,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(18.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(nodes) { node ->
                val selected = selectedNode.name == node.name

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = card
                    ),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(node) }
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
                                color = textColor,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                node.description,
                                color = secondary,
                                fontSize = 12.sp
                            )

                            Text(
                                "延迟：待检测",
                                color = secondary,
                                fontSize = 11.sp
                            )
                        }

                        Text(
                            if (selected) "已选择" else "选择",
                            color = if (selected)
                                Color(0xFF35D49A) else AccentBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Text(
            "提示：当前为地区示例列表，尚未配置真实服务器。",
            color = secondary,
            fontSize = 11.sp
        )
    }
}

@Composable
fun MonitorScreen(
    card: Color,
    textColor: Color,
    secondary: Color
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(Modifier.height(18.dp))

        Text(
            "网络监控",
            color = textColor,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(18.dp))

        StatusCard(
            "实时下载速度",
            "— MB/s",
            card,
            textColor,
            secondary,
            Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        StatusCard(
            "实时上传速度",
            "— MB/s",
            card,
            textColor,
            secondary,
            Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        StatusCard(
            "累计流量",
            "等待真实连接",
            card,
            textColor,
            secondary,
            Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun ProfileScreen(
    card: Color,
    textColor: Color,
    secondary: Color,
    lightTheme: Boolean
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Spacer(Modifier.height(18.dp))

        Text(
            "我的",
            color = textColor,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(18.dp))

        listOf(
            "应用名称" to "FreedomVPN",
            "应用版本" to "1.0",
            "主题模式" to if (lightTheme) "浅色模式" else "深色模式",
            "服务器管理" to "即将开放",
            "关于我们" to "FreedomVPN"
        ).forEach { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = card
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(item.first, color = textColor)
                    Text(item.second, color = secondary)
                }
            }
        }
    }
}

@Composable
fun StatusCard(
    title: String,
    value: String,
    card: Color,
    textColor: Color,
    secondary: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = card),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = secondary, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                value,
                color = textColor,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}