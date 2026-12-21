# Missing Pixel Tiles

<img src="app/src/main/ic_launcher-playstore.png" alt="Missing Pixel Tiles app icon" width="96" height="96">

Missing Pixel Tiles adds sound and NFC shortcuts to NFC-capable phones running Android 16 or later. It runs without root.

- **NFC Quick Settings tile** shows whether NFC is on and can toggle it after you grant permission.
- **Sound Quick Settings tile** opens Android’s volume panel.
- **Sound controls widget** is a compact 3×1 row of icons for Silent with Do Not Disturb, Vibrate, Normal, and the volume panel.

Edit Quick Settings to add **NFC** and **Sound**. To add the widget, long-press an empty space on your home screen, open **Widgets**, and select **Sound controls** under **Missing Pixel Tiles**.

## Build and install

Install a JDK and Android SDK Platform 36, Build Tools 36.0.0, and Platform Tools. The project has been built with JDK 25. Set `ANDROID_HOME` to your SDK directory and add its `platform-tools` directory to your `PATH`. [Android SDK setup](https://developer.android.com/about/versions/16/setup-sdk)

Enable USB debugging on your phone, connect it, and accept the debugging prompt. From the project directory, run the commands below. [ADB setup](https://developer.android.com/tools/adb#Enabling)

```sh
./gradlew :app:assembleDebug
adb devices
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Set up permissions

### NFC toggle

Grant `WRITE_SECURE_SETTINGS` after installing the app to enable direct NFC switching. The tile opens Android’s NFC settings when this permission is absent. [ADB permission commands](https://developer.android.com/tools/adb#pm)

```sh
adb shell pm grant com.gesaracino.missingpixeltiles android.permission.WRITE_SECURE_SETTINGS
```

### Silent with Do Not Disturb

Tap the widget’s **Silent** button. If Android opens the **Do Not Disturb access** screen, allow access for **Missing Pixel Tiles**, then tap **Silent** again. [Android notification policy access](https://developer.android.com/reference/android/app/NotificationManager#isNotificationPolicyAccessGranted())

You can also grant this access through ADB on devices that support `allow_dnd`. [Android notification shell commands](https://android.googlesource.com/platform/frameworks/base/+/android16-qpr2-release/services/core/java/com/android/server/notification/NotificationShellCmd.java)

```sh
adb shell cmd notification allow_dnd com.gesaracino.missingpixeltiles
```
