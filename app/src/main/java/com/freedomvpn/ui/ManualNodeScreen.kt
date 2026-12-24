package com.freedomvpn.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.freedomvpn.app.data.ManualVpnNode
import com.freedomvpn.app.data.SubscriptionRepository
import java.util.UUID

@Composable
fun ManualNodeScreen(
    repository: SubscriptionRepository,
    onNodeAdded: (ManualVpnNode) -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("美国") }
    var protocol by remember { mutableStateOf("VLESS") }
    var server by remember { mutableStateOf("") }
    var port by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var uuid by remember { mutableStateOf("") }
    var remark by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    val countries = listOf("美国", "日本", "香港", "新加坡")
    val protocols = listOf("VLESS", "VMess", "Trojan", "Shadowsocks")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "手动添加节点",
                style = MaterialTheme.typography.headlineSmall
            )
            TextButton(onClick = onBack) {
                Text("返回")
            }
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("节点名称") },
            placeholder = { Text("例如：美国高速节点") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Text("选择地区")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            countries.forEach { item ->
                FilterChip(
                    selected = country == item,
                    onClick = { country = item },
                    label = { Text(item) }
                )
            }
        }

        Text("选择协议")
        Column {
            protocols.forEach { item ->
                Row(
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = protocol == item,
                        onClick = { protocol = item }
                    )
                    Text(item)
                }
            }
        }

        OutlinedTextField(
            value = server,
            onValueChange = { server = it },
            label = { Text("服务器地址") },
            placeholder = { Text("例如：server.example.com") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = port,
            onValueChange = { port = it.filter(Char::isDigit).take(5) },
            label = { Text("服务器端口") },
            placeholder = { Text("例如：443") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("密码（部分协议需要）") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = uuid,
            onValueChange = { uuid = it },
            label = { Text("UUID（VLESS / VMess 使用）") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = remark,
            onValueChange = { remark = it },
            label = { Text("备注（可选）") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )

        Button(
            onClick = {
                val portNumber = port.toIntOrNull()

                if (name.isBlank()) {
                    message = "请输入节点名称"
                } else if (server.isBlank()) {
                    message = "请输入服务器地址"
                } else if (portNumber == null || portNumber !in 1..65535) {
                    message = "请输入有效端口（1～65535）"
                } else if (
                    protocol in listOf("VLESS", "VMess") &&
                    uuid.isBlank()
                ) {
                    message = "请输入 UUID"
                } else if (
                    protocol in listOf("Trojan", "Shadowsocks") &&
                    password.isBlank()
                ) {
                    message = "请输入密码"
                } else {
                    val node = ManualVpnNode(
                        id = UUID.randomUUID().toString(),
                        name = name.trim(),
                        country = country,
                        protocol = protocol,
                        server = server.trim(),
                        port = portNumber,
                        password = password,
                        uuid = uuid,
                        remark = remark.trim()
                    )

                    if (repository.addManualNode(node)) {
                        onNodeAdded(node)
                        message = "节点保存成功"
                    } else {
                        message = "节点已存在或保存失败"
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("保存节点")
        }

        if (message.isNotBlank()) {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}