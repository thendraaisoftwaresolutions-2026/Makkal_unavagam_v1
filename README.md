# Canteen POS: Android APK

Native Android wrapper around the Canteen POS web app (`app/src/main/assets/index.html`).

## Build the APK
1. Install Android Studio (Ladybug or newer, includes JDK 17 and the Android SDK).
2. File > Open > select this `CanteenPOS-android` folder. Let Gradle sync.
3. Build > Build Bundle(s) / APK(s) > Build APK(s).
4. The APK is at `app/build/outputs/apk/debug/app-debug.apk`. Copy it to a phone and install it (allow "install unknown apps").

Command line alternative: `gradle wrapper` once, then `./gradlew assembleDebug`.

## Notes
- Data is stored on the device (WebView localStorage). It is not shared between phones. Uninstalling the app erases it.
- For several devices sharing one menu and sales history, a backend is required (e.g. Firebase or your own server). Ask for this as the next step.
- For Play Store release, create a signed build (Build > Generate Signed Bundle/APK) and change the app icon in `AndroidManifest.xml`.

## Paytm payments (Paytm POS devices only)
- The "Pay with Paytm" button shows on the bill only when the app runs on a Paytm POS device with the Paytm EDC app installed.
- `MainActivity.kt` contains placeholder extra keys (`TODO_*`) and status keys in `index.html` (`onPaytmResult`). Replace them with the exact names from Paytm's App Invoke spec and sample app, which Paytm provides to onboarded merchants.
- Test with Paytm's debug EDC package (`com.paytm.pos.debug`) before going live.

## Build with GitHub Actions (no local install)
1. Create a free GitHub repository and upload the contents of this folder (the `.github` folder must be included).
2. Open the repository's **Actions** tab, choose **Build APK**, and wait for the run to finish (a few minutes). You can also press **Run workflow**.
3. Open the finished run and download **CanteenPOS-APK** from the Artifacts section. It contains `app-debug.apk`.
4. Install only that `.apk` file. The zip itself cannot be installed.
