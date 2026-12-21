<p align="center">
  <img src="app/src/main/ic_launcher-playstore.png" alt="Missing Pixel Tiles app icon" width="96" height="96">
</p>

<h1 align="center">Missing Pixel Tiles</h1>

Missing Pixel Tiles adds sound and NFC shortcuts to Android. It runs without root.

- **NFC Quick Settings tile** shows whether NFC is on and can toggle it after you grant permission.
- **Sound Quick Settings tile** opens Android’s volume panel.
- **Sound controls widgets** offer a 3×1 row or a 1×3 column of icons for Silent with Do Not Disturb, Vibrate, Normal, and the volume panel.

Edit Quick Settings to add **NFC** and **Sound**. To add a widget, long-press an empty space on your home screen, open **Widgets**, and select **Sound controls** or **Sound controls (vertical)** under **Missing Pixel Tiles**.

## Requirements

- **Phone** with NFC hardware and Android 16 (API 36) or later.
- **JDK 17** or newer supported by Gradle 9.6.0. The debug build was verified with JDK 25. [Android Gradle Plugin requirements](https://developer.android.com/build/releases/agp-9-5-0-release-notes#compatibility) · [Gradle Java compatibility](https://docs.gradle.org/current/userguide/compatibility.html#java)
- **Android SDK Platform 36**, **Build Tools 36.0.0**, and **Platform Tools** for `adb`. [Android SDK setup](https://developer.android.com/about/versions/16/setup-sdk)

Install the SDK packages through Android Studio’s SDK Manager or use `sdkmanager` from the Android SDK Command-Line Tools. [SDK Manager commands](https://developer.android.com/tools/sdkmanager#install_packages)

```sh
sdkmanager "platforms;android-36" "build-tools;36.0.0" "platform-tools"
```

## Build from source

Clone the repository and enter the project directory.

```sh
git clone https://github.com/gesaracino/missing-pixel-tiles.git
cd missing-pixel-tiles
```

Set `JAVA_HOME` to your JDK directory and `ANDROID_HOME` to your Android SDK directory. Add `platform-tools` to your `PATH` to use `adb`. The following example uses JDK 25 and the default SDK location on macOS.

```sh
export JAVA_HOME="$(/usr/libexec/java_home -F -v 25)"
export ANDROID_HOME="$HOME/Library/Android/sdk"
export PATH="$ANDROID_HOME/platform-tools:$PATH"
```

Use the included Gradle wrapper to build the debug APK.

```sh
./gradlew :app:assembleDebug
```

On Windows, run `.\gradlew.bat :app:assembleDebug` from the project directory. The build writes a signed debug APK to `app/build/outputs/apk/debug/app-debug.apk`.

## Install on your phone

Enable USB debugging, connect your phone, and accept the debugging prompt. Then run the following from the project directory. [ADB setup](https://developer.android.com/tools/adb#Enabling)

```sh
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
