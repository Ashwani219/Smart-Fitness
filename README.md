# Smart Fitness App

An Android portfolio prototype written in Java. It includes a fitness dashboard, a profile, and experimental wellness screens. The **Breathing Demo** displays fixed fictional readings only. It accepts no measurements, gives no diagnosis, and does not save a result or use one in the stress score. The other wellness screens are also prototypes, not validated clinical tools. Use fictional data when exploring them.

## Build and run

1. Install an [Android Studio version compatible with AGP 8.6](https://developer.android.com/build/releases/agp-8-6-0-release-notes), JDK 17, Android SDK Platform 35, and the SDK Build Tools requested by Gradle.
2. Open the repository as a project and select JDK 17 as the Gradle JDK. Sync using the included Gradle 8.7 wrapper (Android Gradle Plugin 8.6.1).
3. Start an Android 8.0 (API 26) or newer emulator or connect a test device. Run the `app` configuration, then tap **Breathing Demo** on the home screen. The example readings do not depend on an account, sensor, or network.

From a terminal at the repository root, run `./gradlew assembleDebug` and `./gradlew testDebugUnitTest` (on Windows, use `gradlew.bat`). Set up the SDK path in Android Studio or with `ANDROID_HOME` first. If the Unix script was checked out without execute permission, run `sh gradlew assembleDebug`.

## Legacy Google Fit integration

The dashboard reads fitness history through Google Play services and the Google Fit History API, not directly from the phone's sensors. Live queries require an existing eligible Google Fit project and Android OAuth configuration for application ID `com.example.e_wellness` and the test build's signing SHA-1, plus a test account that grants the requested Fit permissions on a Google Play services-enabled device. Building the app does not validate this integration. Google [no longer enrolls new developers in the Fit APIs](https://developers.google.com/fit/overview); use the demo without live data if you do not have access. Migration to a supported API is not included.
