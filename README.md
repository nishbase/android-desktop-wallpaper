# android-desktop-wallpaper

Customize Android desktop mode wallpapers independently of your phone's wallpaper. No root required.

**Experimental source preview.** The original prototype worked on a Pixel 11 Pro running Android 17 with XREAL R1, including after reboot and reconnection. The repository's installation has not yet been tested on-device.

## Installation (Termux)

```sh
pkg install git android-tools imagemagick openjdk-25 d8
git clone https://github.com/nishbase/android-desktop-wallpaper.git
cd android-desktop-wallpaper
bash install.sh
```

Enable Developer options and Wireless debugging. Pair and connect ADB to your own device using the addresses and pairing code displayed in Settings. The pairing and connection ports may differ. Confirm that adb devices shows one authorized device. Do not share pairing codes or ADB keys.

## Usage

```sh
desktop-wallpaper /sdcard/Pictures/phone.png /sdcard/Pictures/desktop.png
```

This replaces the system/home wallpaper. Keep copies of your original images. ADB is required when applying the wallpaper, not for continuous operation.

## How it works

ImageMagick composes a 3490 × 2410 bitmap containing portrait and landscape images. A Java helper running through ADB shell's app_process uses reflection to call Android's wallpaper service with orientation-specific crop hints. This is not a per-display-ID wallpaper API.

## Limitations

- Fixed geometry: 1080 × 2410 portrait and 1920 × 1080 landscape crop key; other configurations are untested.
- Uses non-SDK Android interfaces that may change or be restricted on other devices or OS updates.
- Targets the system wallpaper, not a separately configured lock-screen wallpaper.
- No root, persistent service, or bundled third-party binaries.
- Disable wireless debugging when no longer needed.

## License

Apache-2.0; see [LICENSE](LICENSE). Android, Termux, OpenJDK, D8, ADB and ImageMagick are external dependencies subject to their own licenses. Developed with AI assistance.
