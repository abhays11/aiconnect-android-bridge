package com.abhays11.aiconnectbridge

import org.json.JSONObject

/** Kotlin mirror of docs/bridge-contract.ts — keep both sides in sync. */
sealed interface BridgeMessage {
    data object Ready : BridgeMessage
    data class Error(val code: String, val message: String) : BridgeMessage
    data class OpenExternal(val url: String) : BridgeMessage

    companion object {
        fun parse(json: String): BridgeMessage? = runCatching {
            val obj = JSONObject(json)
            when (obj.getString("type")) {
                "ready" -> Ready
                "error" -> Error(
                    code = obj.optString("code", "unknown"),
                    message = obj.optString("message", "Unknown error").take(300)
                )
                "openExternal" -> obj.optString("url")
                    .takeIf { it.startsWith("https://") }
                    ?.let { OpenExternal(it) }
                else -> null
            }
        }.getOrNull()
    }
}
