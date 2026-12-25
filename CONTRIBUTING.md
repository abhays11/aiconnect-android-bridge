# Contributing

Thanks for your interest in AI Connect Android Bridge. This is a small,
early-stage project maintained by Abhay Shirbhate — issues and pull requests
are welcome.

## Ways to help

- **Report a bug** — include Android version, device/emulator, and steps to
  reproduce. WebView behaviour varies a lot by version, so details help.
- **Suggest a feature** — open an issue first for anything large, so we can
  agree on scope before you write code.
- **Improve docs** — README fixes and clearer comments are always welcome.
- **Pick up a roadmap item** — see the Roadmap section in the README and the
  open issues labelled `roadmap`.

## Development setup

1. Open the project in Android Studio (minSdk 26, targetSdk 35).
2. Run the `app` module on an emulator or device.
3. Play Billing needs a Play Console test track with product id
   `aiconnect_pro_monthly`; without it the paywall shows a graceful
   "billing unavailable" state, which is fine for most development.

## Before opening a pull request

- Keep changes focused — one concern per PR.
- Run the unit tests: `./gradlew test`
- If you change the JavaScript bridge surface, update both
  `BridgeMessage.kt` and `docs/bridge-contract.ts` so the Kotlin and
  TypeScript contracts stay in sync, and add/adjust tests in
  `BridgeMessageTest.kt`.
- Security-sensitive changes (WebView settings, bridge validation, vault)
  should explain the threat model in the PR description.

## Code style

- Kotlin official style, Jetpack Compose for UI.
- Prefer small, readable files over clever abstractions — this project aims
  to be a reference implementation people can read end to end.

## Licence

By contributing, you agree that your contributions will be licensed under
the [MIT License](LICENSE).
