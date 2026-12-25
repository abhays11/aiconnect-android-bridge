# AI Connect Android Bridge

A reusable, security-conscious Android bridge for hosting web-based AI chat
(such as [AI Connect](https://github.com/tensorpass/aiconnect)) inside a native
Kotlin app — hardened WebView, typed JavaScript bridge, Custom Tabs for
external links, Google Play Billing, and an Android Keystore-backed vault.

Maintained by **Abhay Shirbhate** ([@abhays11](https://github.com/abhays11)),
Android engineer.

> **Honest origin:** this project started in December 2026 as a demo built for
> an Android Engineer role application. It is now maintained as a small
> open-source reference implementation. It is early (v0.1.0), has no claimed
> production adoption yet, and contributions/issues are welcome.

## Why this exists

Embedding a web AI chat in Android is easy to do insecurely: unrestricted
WebView, unvalidated JavaScript bridge messages, external links trapped
in-app, API keys shipped in the APK. This project shows the native pieces a
production app needs around that WebView, in a codebase small enough to read
end to end (~300 lines of Kotlin).

## What's inside

| Piece | File | What it does |
|---|---|---|
| Compose UI | `MainActivity.kt` | Jetpack Compose + Material 3, state hoisting, loading/error states |
| Hardened WebView | `AiConnectWebView.kt` | WebViewAssetLoader, file/content access disabled, mixed content blocked, external links → Custom Tabs, unknown schemes rejected |
| Typed JS bridge | `BridgeMessage.kt` + `docs/bridge-contract.ts` | Minimal `@JavascriptInterface` surface; every message validated in Kotlin before acting; contract typed in TypeScript and mirrored in Kotlin |
| Play Billing | `BillingManager.kt` | Billing Library 7: connect, query products, launch purchase, acknowledge, graceful unavailable state |
| Secure vault | `Vault.kt` | AES-256-GCM with a key that never leaves the Android Keystore |
| Tests | `BridgeMessageTest.kt` | Parsing/validation of bridge messages — the part most likely to break when the web SDK changes its events |

## Architecture

```
Compose UI (MainActivity)
  └─ AiConnectWebView (AndroidView)
       ├─ loads assets/aiconnect.html  →  <aiconnect-chat> web component
       ├─ JsBridge (@JavascriptInterface) → native events: ready / error / openExternal
       └─ WebViewClient → external links open in Custom Tabs, never trapped
  └─ BillingManager (Play Billing) → "Pro" unlock
  └─ Vault (Android Keystore) → encrypted local secrets
```

The web page uses the AI Connect elements script; answers run on the
visitor's own AI account, so the Android app holds no provider API key.

## Security choices

- JavaScript enabled only because the web chat needs it; file access and
  content access disabled, mixed content blocked.
- Bridge exposed under one name with a minimal, typed surface; every message
  is validated in Kotlin before acting (`BridgeMessage.parse`).
- External navigation leaves the WebView via Custom Tabs; `intent://` and
  unknown schemes are rejected, not executed.
- Secrets encrypted with AES-256-GCM; the key never leaves the Keystore.

## Run it

Open in Android Studio and run the `app` module (minSdk 26, targetSdk 35).
For Billing, use a Play Console test track with a product id
`aiconnect_pro_monthly`; without it, the paywall shows a graceful
"billing unavailable" state.

## Tests

```bash
./gradlew test
```

`BridgeMessageTest` covers parsing/validation of bridge messages.

## Honest limitations

- This is a reference implementation, not a shipped wallet: Billing needs a
  Play Console subscription product (`aiconnect_pro_monthly`) before a real
  purchase sheet appears; without it the app says so instead of failing
  silently.
- The Keystore vault is exercised from the UI, but blobs are not persisted
  yet — production would store them in DataStore.
- No Gradle wrapper is committed yet; open the project in Android Studio
  once and it will generate `gradlew` for command-line builds and tests.

## Roadmap

- [ ] Extract `:bridge` library module so apps can depend on it without the demo UI
- [ ] Gradle wrapper + CI (build + unit tests on every PR)
- [ ] Sample: swapping AI Connect for a generic web-chat URL
- [ ] Instrumented WebView tests (bridge round-trip, external-link handling)
- [ ] Publish to Maven Central / JitPack once the API stabilises

See [Issues](https://github.com/abhays11/aiconnect-android-bridge/issues)
for the tracked roadmap items.

## Contributing

Issues and pull requests are welcome — see [CONTRIBUTING.md](CONTRIBUTING.md).

## Licence

[MIT](LICENSE) © 2026 Abhay Shirbhate
