# Colis

A native Android parcel tracking app — Material 3 Expressive, offline-first, and self-hostable nothing: it talks directly to carriers.

Track your parcels from 40+ carriers (Colissimo, Chronopost, DHL, Mondial Relay, UPS, FedEx, Vinted Go, Cainiao…), see them on a Material You map that follows your theme, and keep your pickup codes and QR codes handy.

<p align="center"><img src="https://img.shields.io/badge/platform-Android-3ddc84" /> <img src="https://img.shields.io/badge/kotlin-2.2-7f52ff" /> <img src="https://img.shields.io/badge/material%203-expressive-00796b" /> <img src="https://img.shields.io/badge/license-MIT-black" /></p>

## Features

- **Live tracking** — status, timeline, estimated delivery date, background refresh with notifications
- **Material You map** — OpenFreeMap vector tiles rendered by MapLibre, themed to your color scheme (light and dark), simplified to the essentials: water, roads, your route
- **Expressive step cards** — tap a point on the map to open its step card; navigate with ‹ › arrows and a smooth camera traveling animation
- **Pickup codes** — store the PIN / QR code from your SMS or email, show it fullscreen at the locker with max brightness
- **Barcode scanning** — add parcels by scanning shipping labels (ML Kit, on-device)
- **Widgets** — Glance home screen widgets for parcels in progress
- **Offline-first** — everything cached in Room; the app works without network and refreshes when it comes back
- **No accounts, no tracking** — your data stays on your phone

## Tracking providers

The app tries the carrier's own API first, then falls back to [Ship24](https://www.ship24.com) (universal, 1500+ carriers):

| Provider | Carriers | API key |
|---|---|---|
| [La Poste Suivi v2](https://developer.laposte.fr) | Colissimo, Chronopost, Lettre suivie | `X-Okapi-Key` — free |
| [DHL Unified Tracking](https://developer.dhl.com) | DHL Express, DHL Paket | `DHL-API-Key` — free |
| [Ship24](https://www.ship24.com) | everything else (Mondial Relay, DPD, GLS, UPS, FedEx, Vinted Go, Cainiao, YunExpress…) | Bearer token — free tier |

Add your keys in **Settings**. Without any key, the app tells you which one to add; with just a Ship24 token, all 40+ carriers work.

## Install

**Obtainium** (recommended): add the app with source "GitHub releases" and URL `blavingadtheplushie/parcels` — updates are detected automatically.

Or grab the latest `parcels-<version>.apk` from [releases](https://github.com/blavingadtheplushie/parcels/releases).

## Build

```bash
git clone https://github.com/blavingadtheplushie/parcels
cd parcels
./gradlew :app:assembleRelease
```

The release build expects a keystore at the repo root (`release.keystore`, password in `KS_PASS`). For a debug build, just `./gradlew :app:assembleDebug`.

## CI

Every push to `main` builds, signs (keystore from GitHub secrets) and publishes a release with the APK — which is what Obtainium tracks.

## Project structure

```
app/src/main/java/ink/blavingad/colis/
├── ColisApp.kt          # Application, DI container
├── MainActivity.kt      # Single activity, Compose navigation
├── data/                # Room entities/DAOs, carriers, settings (DataStore)
├── tracking/            # Provider cascade: La Poste → DHL → Ship24
├── geo/                 # Nominatim geocoding (cached in Room)
├── work/                # WorkManager refresh + notifications
├── widget/              # Glance widgets
└── ui/                  # Compose screens (home, detail, map, settings…)
```

## Stack

Kotlin · Jetpack Compose · Material 3 Expressive · Room · WorkManager · DataStore · MapLibre · Glance · ML Kit · kotlinx.serialization

## License

MIT — see [LICENSE](LICENSE).
