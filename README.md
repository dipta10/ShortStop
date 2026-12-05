# ShortStop

ShortStop is a beta Android app with independent switches for **YouTube Shorts**, **Instagram Reels**, **Facebook Reels**, and **TikTok**. Opening a dedicated Shorts or Reels viewer in an enabled app presses Android **Back** to dismiss it. The TikTok switch blocks the entire standard app, including its messages and profile screens, by sending you to **Home**. ShortStop does not force-stop apps or intentionally block inline feed videos. Facebook Lite, TikTok Lite, and browser versions are not covered.

**ShortStop setup** explains what Android Accessibility access is used for and opens Android Settings to enable it. The optional **Test your blocker** step temporarily tests one supported app without changing your normal settings or daily count. Return to ShortStop to see the result. Setup is also available from the dashboard.

**Close app after blocking** is off by default. Turn it on to go to the Android Home screen after ShortStop confirms that a Shorts or Reels viewer has closed. TikTok always goes directly to Home when its blocker is active.

**Pause duration** lets you choose 5, 10, 15, or 30 minutes (default: 10). Pausing applies to all blockers without changing their switches, and the dashboard shows when the pause ends. Tap **Resume blocking** to end the pause early. Changing the preset does not change a pause already in progress.

**Blocking schedules** let you set one weekly window per app, on selected days in your device’s local time. The corresponding blocker switch must still be on. For example, a Monday 10 p.m.–7 a.m. schedule runs until Tuesday at 7 a.m. ShortStop checks the current schedule when it receives an event from a supported app. A pause takes priority over the schedule.

**Quick Settings:** Swipe down to expand Android Quick Settings, tap its edit button, and add **ShortStop**. The tile shows whether blockers are active, paused, outside their schedules, or off. Tap it to pause for the selected duration or resume early. The tile is unavailable if Accessibility is off or no blocker is enabled, unless there is an existing pause to resume.

**Blocked today** counts blocks since local midnight. Viewer detection uses accessibility view IDs, labels, and layout, which can change with app updates. Screen contents are not stored or transmitted. Settings, the pause deadline, and the daily count stay on your device.

## Dashboard

<img src="docs/screenshots/dashboard.png" alt="ShortStop dashboard showing blocker switches, schedules, and pause controls" width="320">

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
5. On your phone, open ShortStop and follow setup to enable **ShortStop** in Android Accessibility settings. If Android blocks access, look for **Allow restricted settings** in ShortStop’s App info menu. Continue to the dashboard and turn on the blockers you want.

You can turn any blocker off without revoking Accessibility access. If you prefer not to use USB debugging, transfer the APK to your phone and open it there; Android may ask you to allow installs from that source.

## Quick check on your phone

1. Turn on only the YouTube switch. Open a Short and confirm ShortStop backs out of the viewer. Leave and reopen YouTube to confirm it doesn't bounce you out again. Regular YouTube videos and Instagram Reels should still play.
2. Turn on only the Instagram switch. Confirm ShortStop backs out of the Reels viewer when you open the Reels tab or a Reel from the feed. Regular Instagram browsing and YouTube Shorts should still work.
3. Turn on only the Facebook switch. Open a Reel from the Reels tab and from a feed post. Confirm ShortStop backs out of the viewer while the regular feed and inline videos stay available.
4. Turn on **Close app after blocking** and open a Short or Reel. Confirm you land on Android Home, then reopen the app and check that the viewer does not resume.
5. On first launch, follow setup and test an installed app. Return to ShortStop and check the result. Verify that the test did not change the blocker switches or **Blocked today**.
6. Choose a 5-minute pause and confirm the dashboard shows its end time. While paused, verify that the viewers can open without increasing **Blocked today**. End the pause early, then try another pause and let it expire.
7. Configure a schedule that includes the current time for one app and excludes it for another. Verify that only the in-schedule app is blocked and that turning its switch off disables blocking even inside the schedule.
8. Add the Quick Settings tile and pause from it. Verify that the dashboard shows the same pause, then resume from the tile. Leave Quick Settings open through a pause deadline and check that the tile updates.
9. Turn on the TikTok switch and open TikTok. Verify that it returns you to Home, including when you reopen it from Recents. Pause ShortStop and verify TikTok stays open.
10. Disable ShortStop in Accessibility settings and confirm the dashboard warning appears. Re-enable access and check that the warning disappears and your switches keep their previous settings.
