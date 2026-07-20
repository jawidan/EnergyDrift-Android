# Branch: android/firebase-bom-32.0.0

- **Library under test:** Firebase Analytics
- **Versions:** Firebase BOM `32.0.0`, artifact `firebase-analytics-ktx` (the idiomatic artifact for this BOM; the KTX extensions were not yet merged into the base `firebase-analytics` artifact at this version).
- **Category:** `analytics`

## Scenarios

- `idle_baseline` (all branches)
- `event_batch` — log 100 `ed_event` events with a small fixed parameter bundle (`index`, `source`)
- `rich_events` — log 50 `ed_event` events with 10 parameters each (deterministic values)
- `user_properties` — set 20 user properties, then log 50 `ed_event` events
- `background_sync` — log 100 `ed_event` events, then `delay(60_000)` inside the timed window (intentional — captures the deferred-upload window)

`bytesTransferred` is `0` for all analytics scenarios (not applicable — Firebase Analytics does not expose per-call payload sizes through its public API); `itemsProcessed` counts events (+ user properties for `user_properties`).

## Workarounds

- Added the `com.google.gms.google-services` Gradle plugin (root + app modules) and a placeholder `app/google-services.json` — real project values are marked `TODO` and must be replaced with the developer's actual Firebase project file before running against a live Firebase backend; this does not affect the on-device timing measurements, which only exercise the `FirebaseAnalytics` client-side logging API.
- Explicit `FirebaseApp.initializeApp(applicationContext)` call added in `MainActivity.onCreate` for clarity, in addition to the automatic initialization the `google-services` plugin wires up via manifest merging.
- Accessed through the KTX `Firebase.analytics` accessor (`com.google.firebase.analytics.ktx` / `com.google.firebase.ktx`), the idiomatic API for this BOM version.
