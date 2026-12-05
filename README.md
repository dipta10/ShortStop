# ShortStop

ShortStop is a beta Android app with independent switches for **YouTube Shorts**, **Instagram Reels**, and **Facebook Reels**. Opening an enabled app's dedicated Shorts or Reels viewer shows a short message and presses Android **Back** to dismiss it. The Facebook blocker targets the standard Facebook app, not Facebook Lite or the browser. ShortStop does not force-stop apps or intentionally block inline feed videos.

**Close app after blocking** is off by default. Turn it on to go to the Android Home screen after ShortStop confirms that the Shorts or Reels viewer has closed. It applies to any enabled blocker and does not force-stop the app.

**Pause for 10 minutes** pauses all blockers without changing your switches. Blocking resumes automatically when the timer expires, or you can tap **Resume blocking** to end the pause early. If Accessibility access is off, the dashboard shows a warning that opens Android Settings.

**Blocked today** counts Shorts and Reels blocked since local midnight. Detection uses accessibility view IDs, labels, and layout, which can change with app updates. Settings, the pause deadline, and the daily count stay on your device.

## Build without Android Studio

Install JDK 21 and the [Android SDK command-line tools](https://developer.android.com/studio#command-tools). Set `JAVA_HOME` to your JDK and `ANDROID_HOME` to your SDK. Put `sdkmanager` and `adb` on your `PATH` (under `$ANDROID_HOME/cmdline-tools/latest/bin` and `$ANDROID_HOME/platform-tools`). From `ShortStop/`, run:

```sh
sdkmanager --licenses
sdkmanager 'platforms;android-36' 'build-tools;35.0.0' platform-tools
./gradlew assembleDebug
```

## Install and use

### Install over USB

1. Enable **USB debugging** in your phone’s **Developer options**.
2. Connect the phone to your PC with a USB data cable, unlock it, and approve the **Allow USB debugging?** prompt.
3. Run `adb devices` and check that your phone is listed as `device`. If it shows `unauthorized`, check the phone for the approval prompt.
4. From the directory containing `ShortStop/`, install the built APK and look for `Success`:

   ```sh
   adb install -r ShortStop/app/build/outputs/apk/debug/app-debug.apk
   ```

   Use the same command after each rebuild. The `-r` flag updates the app without clearing its settings.
5. On your phone, open ShortStop, turn on the blockers you want, and enable **ShortStop** in Android Accessibility settings if prompted. If Android blocks access, look for **Allow restricted settings** in ShortStop’s App info menu.

You can turn any blocker off without revoking Accessibility access. If you prefer not to use USB debugging, transfer the APK to your phone and open it there; Android may ask you to allow installs from that source.

## Quick check on your phone

1. Turn on only the YouTube switch. Open a Short and confirm ShortStop backs out of the viewer. Leave and reopen YouTube to confirm it doesn't bounce you out again. Regular YouTube videos and Instagram Reels should still play.
2. Turn on only the Instagram switch. Confirm ShortStop backs out of the Reels viewer when you open the Reels tab or a Reel from the feed. Regular Instagram browsing and YouTube Shorts should still work.
3. Turn on only the Facebook switch. Open a Reel from the Reels tab and from a feed post. Confirm ShortStop backs out of the viewer while the regular feed and inline videos stay available.
4. Turn on **Close app after blocking** and open a Short or Reel. Confirm you land on Android Home, then reopen the app and check that the viewer does not resume.
5. Pause blocking and confirm the viewers can open without increasing **Blocked today**. Resume manually or wait 10 minutes, then check that the enabled blockers work again and the count increases.
6. Disable ShortStop in Accessibility settings and confirm the dashboard warning appears. Re-enable access and check that the warning disappears and your switches keep their previous settings.
