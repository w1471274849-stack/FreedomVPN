
package com.freedomvpn.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
    var selectedServer by remember { mutableStateOf("美国 · 自动选择") }

    val background = if (lightTheme) Color(0xFFF2F6FC) else Navy
    val card = if (lightTheme) Color.White else CardBlue
    val textColor = if (lightTheme) Color(0xFF14243A) else Color.White
    val secondary = if (lightTheme) Color(0xFF63758B) else MutedText

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(background)
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "FreedomVPN",
                        color = textColor,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "自由连接 · 安全上网",
                        color = secondary,
                        fontSize = 13.sp
                    )
                }
                TextButton(onClick = { lightTheme = !lightTheme }) {
                    Text(
                        if (lightTheme) "☀ 浅色" else "☾ 深色",
                        color = AccentBlue
                    )
                }
            }

            Spacer(Modifier.height(30.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = card),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("当前连接状态", color = secondary, fontSize = 14.sp)
                    Spacer(Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .size(150.dp)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        AccentBlue,
                                        Color(0xFF6558E8)
                                    )
                                ),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Button(
                            onClick = { connected = !connected },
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
                    Spacer(Modifier.height(16.dp))
                    Text(
                        if (connected) "界面状态：已连接" else "尚未连接 VPN",
                        color = if (connected) Color(0xFF35D49A) else secondary,
                        fontSize = 16.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                             "点击中央按钮切换演示状态",
                        color = secondary,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            Text("当前节点", color = textColor, fontSize = 18.sp,
                fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = card),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(selectedServer, color = textColor, fontSize = 17.sp)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("🇺🇸 美国", "🇯🇵 日本", "🇭🇰 香港", "🇸🇬 新加坡")
                            .forEach { server ->
                                TextButton(onClick = {
                                    selectedServer = server
                                }) {
                                    Text(server, fontSize = 11.sp, color = AccentBlue)
                                }
                            }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Text("网络状态", color = textColor, fontSize = 18.sp,
                fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatusCard("下载速度", "— MB/s", card, textColor, secondary,
                    Modifier.weight(1f))
                StatusCard("上传速度", "— MB/s", card, textColor, secondary,
                    Modifier.weight(1f))
            }

            Spacer(Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                listOf("首页", "节点", "监控", "我的").forEachIndexed { index, title ->
                    TextButton(onClick = { selectedTab = index }) {
                        Text(
                            title,
                            color = if (selectedTab == index) AccentBlue else secondary,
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
        Column(Modifier.padding(14.dp)) {
            Text(title, color = secondary, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Text(value, color = textColor, fontSize = 15.sp,
                fontWeight = FontWeight.Bold)
        }
    }
}