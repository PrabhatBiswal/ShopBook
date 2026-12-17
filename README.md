# ShopBook

Log shop visits offline and review today's visits by sync status. A visit is saved when Room commits it. The demo API only simulates acknowledgements. **Synced provides no remote backup.**

## Screenshots

ShopBook follows your device’s light or dark theme. Select a screenshot to see it at full size.

### Today’s visits

| Light | Dark |
| :---: | :---: |
| <a href="docs/screenshots/today-light.png"><img src="docs/screenshots/today-light.png" width="280" alt="Today’s visits in light mode"></a> | <a href="docs/screenshots/today-dark.png"><img src="docs/screenshots/today-dark.png" width="280" alt="Today’s visits in dark mode"></a> |

### Log visit

| Light | Dark |
| :---: | :---: |
| <a href="docs/screenshots/log-light.png"><img src="docs/screenshots/log-light.png" width="280" alt="Log visit in light mode"></a> | <a href="docs/screenshots/log-dark.png"><img src="docs/screenshots/log-dark.png" width="280" alt="Log visit in dark mode"></a> |

## Run locally

Use Android Studio with its bundled JDK 21, Android SDK 37, and an Android 7.0 (API 24) or newer device or emulator. Configure the SDK in Android Studio or set ANDROID_HOME. The first build requires internet access for dependencies.

- Run `./gradlew installDebug` with the device connected, then open ShopBook.
- Run `./gradlew assembleDebug` to build without a device.
- Run `./gradlew testDebugUnitTest` for JVM tests covering sync, retry, partial failure, duplicate avoidance, empty queues and cancellation.

## Try the offline flow

1. Turn on airplane mode and disable Wi-Fi. Log two visits. Each should show Pending.
2. Close and reopen ShopBook offline. Both visits should remain visible.
3. Enable **Simulate upload failures** and reconnect. Watch the visits change to Failed. Leave the switch on to allow automatic retries.
4. Disable the switch to request another sync. Retry on a failed card also restarts the entire unsynced queue. Wait for Synced.
5. Save another visit offline and reconnect with simulation off. Verify automatic sync without tapping Retry.

## Design

A single activity hosts two Compose screens. A ViewModel observes a Room query bounded by local midnights. The list refreshes when collection restarts and at midnight. Older visits stay in the database and remain eligible for upload.

The application wires dependencies manually. After insertion the repository schedules unique connected WorkManager work. Saves append work so visits added mid-pass get another pass. Startup checks for unfinished rows in case the process stopped between commit and scheduling. Manual retries replace queued work to bypass backoff and may interrupt an active upload.

SyncManager uploads sequentially, reusing each UUID. An upload error increments the attempt count without blocking later rows. WorkManager retries with exponential backoff starting at 10 seconds. Android controls actual timing. The demo switch persists across restarts, while the fake API remembers acknowledgements only within the current process.

## Limitations

There is no history screen, editing, deletion, authentication or photo capture. The JVM tests use an in-memory store and do not exercise Android scheduling or persistence. The next step is a real service that durably deduplicates UUIDs, acknowledges committed uploads and distinguishes permanent errors from retryable failures.
