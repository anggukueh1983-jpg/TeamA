# Team A Android app project

This is an Android Studio project wrapping the Team A calendar in a native Android app.

## Build an APK
1. Install Android Studio on a computer.
2. Open this `TeamA_Android_Project` folder in Android Studio.
3. Allow Gradle sync and install any requested Android SDK platform (API 35).
4. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. Android Studio will create the APK under `app/build/outputs/apk/debug/app-debug.apk`.
6. Transfer the APK to your OPPO phone and install it. If Android asks, allow installation from that source.

## Alarm behaviour
- Alarms are saved in the Team A calendar.
- The native Android scheduler schedules the next occurrence only on a WORKING DAY from the calendar's 28-day pattern.
- After each alarm fires, it schedules the next working-day occurrence.
- Android may ask you to allow exact alarms and notifications. Allow both for reliable alerts.
- These are native Team A alarms/notifications, not entries silently inserted into Google Clock. Android does not expose a supported API for silently creating arbitrary dated alarms in the Clock app. The app therefore provides its own background alarm scheduler.
- OPPO battery optimisation can still restrict background execution. Set Team A battery usage to allow background activity / don't optimise.

## Note
This project is supplied as source code. A compiled APK is not included because this environment does not have the Android SDK/Gradle build toolchain installed.
