# Team A Android app project

This is an Android Studio project wrapping the Team A calendar in a native Android app.

## Build an APK
The project targets Android API 36. Build a debug APK with `gradle assembleDebug`; it is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Alarm behaviour
- Alarms are saved in the Team A calendar.
- The native Android scheduler schedules the next occurrence only on a WORKING DAY from the calendar's 28-day pattern.
- After each alarm fires, it schedules the next working-day occurrence.
- Android may ask you to allow exact alarms and notifications. Allow both for reliable alerts.
- These are native Team A alarms/notifications, not entries silently inserted into Google Clock. Android does not expose a supported API for silently creating arbitrary dated alarms in the Clock app. The app therefore provides its own background alarm scheduler.
- OPPO battery optimisation can still restrict background execution. Set Team A battery usage to allow background activity / don't optimise.

## Compiled APK
A signed installable APK is included at `app/build/outputs/apk/debug/app-debug.apk`.
