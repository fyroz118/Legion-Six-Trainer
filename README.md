# Legion Six

Offline Android trainer + log. Blocks 1–3, weeks 1–38. Voice-guided runner,
interval beeps, foreground-service timer, RPE log, gates, target map, medical card.

No network permission. All data stays on the device.

## Build without Android Studio

1. Create a GitHub repo. Upload every file, keeping paths.
2. Actions tab → the `Build APK` workflow runs automatically.
3. Green tick → run → Artifacts → download `legion-six-debug`.
4. Unzip, install the APK on the phone (allow unknown sources).

## Build locally

    ./gradlew :app:assembleDebug

Requires JDK 17 and Android SDK 35.
