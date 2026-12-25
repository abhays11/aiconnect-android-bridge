# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [0.1.0] - 2026-12-25

First open-source release. The project started as a demo for an Android
Engineer role application and is now maintained as a reusable reference
implementation.

### Added

- Hardened WebView hosting for web-based AI chat (AI Connect), with
  WebViewAssetLoader, file/content access disabled, and mixed content blocked.
- Typed JavaScript bridge (`BridgeMessage`) with Kotlin-side validation of
  every message, mirrored by a TypeScript contract in `docs/bridge-contract.ts`.
- External links open in Custom Tabs; `intent://` and unknown schemes are
  rejected.
- Google Play Billing (Library 7) flow: connect, query products, launch
  purchase, acknowledge, with a graceful billing-unavailable state.
- Android Keystore-backed vault (AES-256-GCM, key never leaves the Keystore).
- Jetpack Compose + Material 3 demo UI with loading/error states.
- Unit tests for bridge message parsing/validation.
- MIT licence, contributing guide, and project roadmap.
