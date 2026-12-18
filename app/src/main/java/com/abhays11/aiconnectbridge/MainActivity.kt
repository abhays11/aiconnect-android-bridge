package com.abhays11.aiconnectbridge

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val billing = BillingManager(applicationContext)
        setContent {
            MaterialTheme {
                var status by remember { mutableStateOf("Loading AI Connect…") }
                var vaultStatus by remember { mutableStateOf<String?>(null) }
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
                                when (msg) {
                                    is BridgeMessage.Ready ->
                                        status = "AI Connect ready — ask a question below."
                                    is BridgeMessage.Error ->
                                        status = "AI Connect error: ${msg.message}"
                                    is BridgeMessage.OpenExternal -> {
                                        // BridgeMessage.parse only allows https URLs.
                                        CustomTabsIntent.Builder()
                                            .setShowTitle(true)
                                            .build()
                                            .launchUrl(this@MainActivity, Uri.parse(msg.url))
                                        status = "Opened link in a Custom Tab."
                                    }
                                }
                            }
                        )
                        vaultStatus?.let {
                            Text(it, Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.bodySmall)
                        }
                        OutlinedButton(
                            onClick = {
                                vaultStatus = runCatching {
                                    val sample = "wallet-secret-demo"
                                    val blob = Vault.encrypt(sample)
                                    check(Vault.decrypt(blob) == sample)
                                    "Keystore vault round-trip OK — AES-256-GCM blob: ${blob.take(24)}…"
                                }.getOrElse { "Keystore vault failed: ${it.message}" }
                            },
                            modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth()
                        ) {
                            Text("Test Keystore vault")
                        }
                        Button(
                            onClick = {
                                if (!billing.launchPurchase(this@MainActivity)) {
                                    status = "Play Billing unavailable here — " +
                                        "add product ${BillingManager.PRODUCT_ID} in Play Console to test the sheet."
                                }
                            },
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
