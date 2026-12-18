package com.abhays11.aiconnectbridge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val billing = BillingManager(applicationContext)
        setContent {
            MaterialTheme {
                var status by remember { mutableStateOf("Loading AI Connect…") }
                var proUnlocked by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    billing.start { unlocked -> proUnlocked = unlocked }
                }
                Scaffold(
                    topBar = { TopAppBar(title = { Text("AI Connect Android Bridge") }) }
                ) { padding ->
                    Column(Modifier.padding(padding).fillMaxSize()) {
                        Text(status, Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
                        AiConnectWebView(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            onBridgeMessage = { msg ->
                                status = when (msg) {
                                    is BridgeMessage.Ready -> "AI Connect ready — ask a question below."
                                    is BridgeMessage.Error -> "AI Connect error: ${msg.message}"
                                    is BridgeMessage.OpenExternal -> "Opening link in Custom Tab…"
                                }
                            }
                        )
                        Button(
                            onClick = { billing.launchPurchase(this@MainActivity) },
                            enabled = !proUnlocked,
                            modifier = Modifier.padding(16.dp).fillMaxWidth()
                        ) {
                            Text(if (proUnlocked) "Pro unlocked ✓" else "Unlock Pro (Play Billing demo)")
                        }
                    }
                }
            }
        }
    }
}
