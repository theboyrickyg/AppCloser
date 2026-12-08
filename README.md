# App Closer

A simple, reliable app closer for **Android phones and Google TV**, by Endurance Arts.

## How it works

- **Finding apps:** the launched apps list shows apps that can be opened from the home screen and that Android hasn't marked as stopped. No permissions are needed.
- **Closing apps:** App Closer's Accessibility service opens each app's Settings page and presses **Force stop**, with the ram overlay showing while it works.
- **Clearing cache:** also done through the app's Settings page (tap an app → Clear its cache).
- **TV without the Accessibility switch:** guided mode opens each app's page and you press Force stop.

## The screen

1. **Header:** ? help, the APP CLOSER title, and a red ✕.
2. **RAM panel:** dials, GB used out of total, available memory, launched apps count.
3. **CLOSE ALL:** shows "N free cleans left", or with Pro "Force stop every launched app".
4. **Switches:** Your apps (on by default) and Built-in apps (Chrome, YouTube…, off by default).
5. **Launched apps list:** ✕ closes one app. Tap a row for Never close it, Clear its cache or App info.
6. **Never close panel:** each protected app with a Remove button.

Setup is one Accessibility step, asked for the first time you close an app (like KillApps). On Android 13+, copies installed from a download also need "Allow restricted settings"; Play Store installs skip that.

## Free and Pro

- Free: 5 Close All cleans and 5 Clear Cache cleans in total, then apps are closed one at a time with ✕.
- Pro (`app_closer_pro`, one-off): unlimited Close All, plus extras to come.
- GitHub test builds come fully unlocked. Tap the title 7 times to lock or unlock and try the paywall. Build with `-PplayStore=true` for the Play Store.

## Builds

GitHub Actions builds an APK on every push to `main` and publishes it as a release. Latest test APK:
https://github.com/theboyrickyg/AppCloser/releases/latest/download/AppCloser.apk
