# AI Connect Android Bridge

A small Android demo by **Abhay Shirbhate** (abhays11), built for the
TensorPass Android Engineer role. It shows how a native Kotlin app can host
[AI Connect](https://github.com/tensorpass/aiconnect) — TensorPass's open-source
SDK that runs a site's AI chat on each visitor's own AI account — inside an
Android WebView, with the native pieces a production app needs around it.

## How it maps to the role

| TensorPass requirement | Where it is in this project |
|---|---|
| Shipped Kotlin apps, Jetpack Compose | `MainActivity.kt` — Compose UI, state hoisting, Material 3 |
| WebView / Custom Tabs | `AiConnectWebView.kt` — hardened WebView + Custom Tabs fallback for external links |
| Google Play Billing | `BillingManager.kt` — Billing Library 7 flow: connect, query products, launch purchase, acknowledge |
| Reading TypeScript | `docs/bridge-contract.ts` — the JS bridge contract typed in TypeScript, mirrored in Kotlin |
| Android Keystore / encrypted vault | `Vault.kt` — AES-256-GCM, key never leaves the Keystore |
| Owning a feature end to end | Loading/error states, unit tests, full Gradle project |

## Architecture

```
Compose UI (MainActivity)
  └─ AiConnectWebView (AndroidView)
       ├─ loads assets/aiconnect.html  →  <aiconnect-chat> web component
       ├─ JsBridge (@JavascriptInterface) → native events: ready / error / openExternal
       └─ WebViewClient → external links open in Custom Tabs, never trapped
  └─ BillingManager (Play Billing) → "Pro" unlock for the demo
```

The web page uses the AI Connect elements script; answers run on the visitor's
own AI account through AI Wallet / the TensorPass app, so the Android app holds
no provider API key.

## Security choices in the WebView

- JavaScript enabled only because AI Connect needs it; file access and content
  access disabled, mixed content blocked.
- Bridge exposed under one name with a minimal, typed surface; every message is
  validated in Kotlin before acting (`BridgeMessage.parse`).
- External navigation leaves the WebView via Custom Tabs; `intent://` and
  unknown schemes are rejected, not executed.

## Run it

Open in Android Studio and run the `app` module (minSdk 26). For Billing, use a
Play Console test track with a product id `aiconnect_pro_monthly`; without it,
the paywall shows a graceful "billing unavailable" state.

## Tests

`BridgeMessageTest` covers parsing/validation of bridge messages — the part
most likely to break when the TypeScript SDK changes its events.

## Honest limitations

- This is a demo, not a shipped wallet: Billing needs a Play Console
  subscription product (`aiconnect_pro_monthly`) before a real purchase
  sheet appears; without it the app says so instead of failing silently.
- The Keystore vault is exercised from the UI ("Test Keystore vault"
  encrypts and decrypts a sample), but blobs are not persisted yet —
  production would store them in DataStore.
- No Gradle wrapper is committed yet; open the project in Android Studio
  once and it will generate `gradlew` for command-line builds and tests.
