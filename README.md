# StayOn

Keep your screen awake. A small Android utility, handy when you test apps on a real phone.

<p align="center">
  <img src="docs/home-light.png" width="24%" alt="Home, light theme">
  <img src="docs/home-dark.png" width="24%" alt="Home, dark theme">
  <img src="docs/settings.png" width="24%" alt="Settings">
  <img src="docs/usb.png" width="24%" alt="USB behavior">
</p>

## Features

- One tap to keep the screen on, from the app or a Quick Settings tile
- Restore the normal screen timeout when the cable is unplugged (optional)
- Permanent or temporary mode (15 min, 30 min, 1 h, 2 h)
- Light, dark or system theme

The interface is in French.

## Install

1. Download the APK from the [latest release](https://github.com/dimitrimabom/stayon/releases/latest). Requires Android 14 or newer.
2. Open it and allow installation from this source.
3. Launch StayOn and grant **Modify system settings**, the permission used to change the screen timeout.

## How it works

StayOn sets Android's `screen_off_timeout` to its maximum value, and restores your previous value when you turn it off. While a cable or timer condition is being watched, a foreground service runs.

## Build

No Gradle. You need a JDK 17+, the Android SDK (platform 36, build-tools 36.0.0) and a debug keystore at `~/.android/debug.keystore`. From Git Bash on Windows:

```sh
./build.sh
```

The APK is written to `build/ecran-allume.apk`.

---

Developed by [altplus](https://altplus.dev)
