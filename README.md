# ECCO Text Assistant

A lightweight Android app that **automatically replies to incoming messages** by using the
inline **Reply** button that messaging apps show in their notifications. Choose the reply text,
choose which apps get it, flip one ON/OFF button.

No server, no account, no internet permission. Everything stays on the phone.

## Features

| | |
|---|---|
| **Customizable replies** | Create, edit, delete and switch between saved reply messages. |
| **App selection** | Pick any installed app. Known messengers (WhatsApp, Messenger, Telegram, Signal, SMS apps, ...) are listed first. |
| **Instant auto-reply** | A `NotificationListenerService` detects the notification and fires its reply action right away. |
| **ON / OFF button** | One big button on the home screen. Takes effect immediately. |
| **Loop & spam protection** | At most one reply per chat within a cooldown (1 min to 6 hours). Optional "skip group chats". |
| **Modern UI** | Jetpack Compose, Material 3, dynamic colors on Android 12+, dark mode. |

## How it works

```
Incoming message
      |
      v
Notification posted --> EccoNotificationListener.onNotificationPosted()
      |
      |  ON?  app selected?  not a group summary?  not a group chat (if enabled)?
      |  has a free-text Reply action?  cooldown passed for this chat?
      v
RemoteInput.addResultsToIntent(...)  +  PendingIntent.send()
      |
      v
Messaging app sends your reply as if you typed it in the notification
```

## Requirements

- Android 8.0 (API 26) or newer
- Notification access granted to the app (the app guides you)

## Build and run

1. Install **Android Studio** (current stable) and open this folder.
2. Let Gradle sync, then press **Run** on a device or emulator.

From the command line (JDK 17 + Android SDK installed):

```bash
./gradlew testDebugUnitTest      # unit tests
./gradlew assembleDebug          # APK at app/build/outputs/apk/debug/
```

## First-time setup on the phone

1. Open the app and tap **Grant access**. Enable *ECCO Text Assistant* under Notification access.
2. **If the switch is greyed out** (common for APKs installed outside the Play Store on
   Android 13+): open **App info**, tap the **⋮** menu, choose **Allow restricted settings**,
   then enable the notification access again.
3. **Replies** tab: write or pick your message.
4. **Apps** tab: switch on the apps that should be answered.
5. **Home** tab: press the button to **ON**.
6. Optional: **Settings** tab, set the battery mode to *Unrestricted* so the system doesn't stop the service.

## Limitations (please read)

- Works **only** when the app's notification has an inline **Reply** button. WhatsApp, Telegram,
  Signal and most SMS apps do. Messenger offers it in many versions but not all; this depends on the app.
- If you swipe a notification away or the app groups it without a Reply action, nothing can be sent.
- Messaging apps can change their notification format at any time and break auto-reply.
- Automated replies may go against the terms of some services. Use it for personal use and at your own responsibility.

## Project structure

```
app/src/main/java/com/ecco/textassistant/
  EccoApp.kt                       Application class, holds the settings repository
  MainActivity.kt                  Entry point, permission state, settings shortcuts
  data/
    Models.kt                      Reply, AssistantSettings
    SettingsRepository.kt          SharedPreferences storage + StateFlow
  service/
    EccoNotificationListener.kt    Detects notifications and sends the reply
    ReplyThrottle.kt               Per-chat cooldown (unit-tested)
  ui/
    Theme.kt  EccoRoot.kt  MainViewModel.kt
    HomeScreen.kt  RepliesScreen.kt  AppsScreen.kt  SettingsScreen.kt
app/src/test/                      Unit tests
.github/workflows/android.yml      CI: tests + debug APK on every push / PR
```

## Build without Android Studio (GitHub only)

1. Create a new repository on github.com.
2. Unzip the project, then **Add file > Upload files** and drag in *everything inside* the folder
   (make sure `.github/workflows/android.yml` is included; if your file manager hides dot-folders,
   create it via **Add file > Create new file** and paste the contents).
3. Commit to `main`. Open the **Actions** tab; the *Android CI* run builds the app (about 5-8 minutes).
4. Open the finished run, download the **ecco-text-assistant-debug** artifact, unzip it and install the APK.

## Publishing to GitHub

```bash
git init -b main
git add .
git commit -m "Initial commit: ECCO Text Assistant"
git remote add origin https://github.com/<your-username>/ecco-text-assistant.git
git push -u origin main
```

CI then builds the app on every push; download the debug APK from the run's **Artifacts**.

## Ideas for later

- Per-app or per-contact reply messages
- Schedule (only reply between certain hours)
- Export / import replies
- Signed release builds via GitHub Releases

## License

MIT, see [LICENSE](LICENSE). Contributions welcome, see [CONTRIBUTING.md](CONTRIBUTING.md).
