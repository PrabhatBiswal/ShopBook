# ShopBook

Log shop visits offline and review today's visits by sync status. A visit is saved when Room commits it. The demo API simulates upload acknowledgements. **Synced does not mean there is a remote backup.**

## Screenshots

ShopBook follows the system theme. These device screenshots use sample visits. Select an image to view it at full size.

### Today’s visits

| Light | Dark |
| :---: | :---: |
| <a href="docs/screenshots/today-light.png"><img src="docs/screenshots/today-light.png" width="280" alt="Today’s visits in light mode"></a> | <a href="docs/screenshots/today-dark.png"><img src="docs/screenshots/today-dark.png" width="280" alt="Today’s visits in dark mode"></a> |

### Log visit

| Light | Dark |
| :---: | :---: |
| <a href="docs/screenshots/log-light.png"><img src="docs/screenshots/log-light.png" width="280" alt="Log visit in light mode"></a> | <a href="docs/screenshots/log-dark.png"><img src="docs/screenshots/log-dark.png" width="280" alt="Log visit in dark mode"></a> |

## Run locally

Install Android SDK 37 and configure its location in Android Studio or set `ANDROID_HOME`. Use JDK 25 for Gradle, as specified in `gradle/gradle-daemon-jvm.properties`. For command-line builds, point `JAVA_HOME` to JDK 25. The first build needs internet access to download dependencies.

The app supports Android 7.0 (API 24) and later. Tested with Gradle 9.6.0, JetBrains Runtime 25.0.4 and a physical OnePlus CPH2613 running Android 16 (API 36).

- Run `./gradlew installDebug` with the device connected, then open ShopBook.
- Run `./gradlew assembleDebug` to build without a device.
- Run `./gradlew testDebugUnitTest` for JVM tests covering sync, retry, partial failure, duplicate avoidance, empty queues and cancellation.

## Sync status

| Status | Meaning | What happens next |
| --- | --- | --- |
| Pending | Saved on this device and waiting for acknowledgement | WorkManager schedules uploads when connected. |
| Failed | The last upload attempt failed | ShopBook retries automatically. Tap Retry to restart the unsynced queue. |
| Synced | The demo API acknowledged the visit | Future passes skip this visit. |

## Try the offline flow

1. Turn on airplane mode and disable Wi-Fi. Log two visits. Each should show Pending.
2. Close and reopen ShopBook offline. Both visits should remain visible.
3. Enable **Simulate upload failures** and reconnect. Watch the visits change to Failed. Leave the switch on to allow automatic retries.
4. Disable the switch to request another sync. Retry on a failed card also restarts the entire unsynced queue. Wait for Synced.
5. Save another visit offline and reconnect with simulation off. Verify automatic sync without tapping Retry.

## Design

```mermaid
flowchart LR
    UI[Compose screens] --> VM[VisitsViewModel]
    VM --> Repo[VisitRepository]
    Repo -->|Save first| DB[(Room)]
    DB -->|Daily visits| VM
    Repo -->|Schedule| WM[WorkManager]
    WM --> Worker[SyncWorker]
    Worker --> Sync[SyncManager]
    Sync -->|Upload by UUID| API[FakeVisitApi]
    Sync -->|Update status| DB
```

A single activity hosts two Compose screens. A ViewModel observes a Room query bounded by local midnights. The list refreshes when collection restarts and at midnight. Older visits stay in the database and remain eligible for upload.

The application wires dependencies manually. After insertion the repository schedules unique connected WorkManager work. Saves append work so visits added mid-pass get another pass. Each time the activity starts, including a return from the background, a lightweight query checks for unfinished rows. Recovery keeps existing work and its backoff. A scheduling failure leaves the saved row intact and offers Retry in a snackbar. Manual retries replace queued work to bypass backoff and may interrupt an active upload.

SyncManager uploads sequentially, reusing each UUID. An upload error increments the attempt count without blocking later rows. WorkManager retries with exponential backoff starting at 10 seconds. Android controls actual timing. The demo switch persists across restarts, while the fake API remembers acknowledgements only within the current process.

## Tests

`./gradlew testDebugUnitTest` exercises sync success, repeated failures, recovery, partial failure, skipped rows, cancellation and empty queues with an in-memory fake store.

`./gradlew connectedDebugAndroidTest` requires a connected device or emulator. It uses a separate Room database to verify persistence after reopening, invalid input rejection and recovery after a scheduling failure.

## Limitations

There is no history screen, editing, deletion, authentication or photo capture. The JVM tests use an in-memory store and do not exercise Android scheduling or persistence. The next step is a real service that durably deduplicates UUIDs, acknowledges committed uploads and distinguishes permanent errors from retryable failures.
