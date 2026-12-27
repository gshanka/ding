# Ding

Ding is an Android MVP for a unified messaging inbox. It currently provides a read-only local SMS inbox through a connector-based architecture.

## Features

- Compose-based unified inbox with messages sorted newest first.
- `MessageConnector` interface for adding messaging services.
- Local SMS connector using Android's SMS provider.
- SMS permission and default-SMS-app role requests.
- On-device only message loading; no backend or network sync in the MVP.

## Requirements

- Android 10 or newer.
- JDK 17.
- Android SDK 34.

## Build and test

```bash
./gradlew testDebugUnitTest assembleDebug lintDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## SMS access

Ding requests the `READ_SMS` permission and can request the default SMS app role. Android and Google Play may restrict SMS access depending on the app's role and distribution. The MVP handles denied access and provider errors without sending messages anywhere.

## Current limitations

RCS and third-party messaging services such as WhatsApp, Instagram, and Telegram require their own official APIs, partner integrations, or bridges. They are not implemented in this MVP. The connector interface is the extension point for those integrations.
