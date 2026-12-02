# android-desktop-wallpaper

English | [日本語](README.ja.md)

Customize Android desktop mode wallpapers independently of your phone's wallpaper. No root required.

**Experimental alpha.** The original prototype worked on a Pixel 11 Pro running Android 17 with XREAL R1. Wallpapers persisted after reboot and reconnection. The native-image-processing CLI was tested on Android 17 build `CP4A.261105.040.D1` using two JPEG photographs; independent wallpapers and persistence after reboot and reconnection were reported successful.

## Tested environment

| Component | Verified configuration |
| --- | --- |
| Phone | Google Pixel 11 Pro |
| OS | Android 17 (`CP4A.261105.040.D1`) |
| External display | XREAL R1 |
| Crop keys | 1080 × 2410 portrait / 1920 × 1080 landscape |
| Release | v0.3.0-alpha |

JPEG wallpaper separation and persistence after reboot and reconnection were verified on this configuration. Other phones and displays have not been tested.

## Installation (Termux)

```sh
pkg install git android-tools openjdk-25 d8
git clone https://github.com/nishbase/android-desktop-wallpaper.git
cd android-desktop-wallpaper
bash install.sh
```

Enable Developer options and Wireless debugging. Pair and connect ADB to your own device using the addresses and pairing code displayed in Settings. The pairing and connection ports may differ. Confirm that adb devices shows one authorized device. Do not share pairing codes or ADB keys.

## Usage

See the [step-by-step usage guide](HOWTO.md) for ADB setup, image saving, AR cockpit wallpapers and troubleshooting.

```sh
desktop-wallpaper /sdcard/Pictures/phone.png /sdcard/Pictures/desktop.png
```

This replaces the system/home wallpaper. Keep copies of your original images. ADB is required when applying the wallpaper, not for continuous operation.

### Advanced options

```sh
desktop-wallpaper phone.jpg desktop.jpg --auto-phone-size --auto-desktop-size
desktop-wallpaper phone.jpg desktop.jpg --phone-size 1080x2410 --desktop-size 1920x1080
bash uninstall.sh
```

Phone detection uses the effective size reported by `adb shell wm size`. External display auto-detection was verified with XREAL R1. Explicit dimensions are also supported. All eight EXIF orientations, a 9000 × 6000 JPEG, transparent PNG and corrupt-image rejection passed device tests. CLI and DEX removal and reinstallation were verified. Wallpaper persistence after reboot and reconnection was also reported successful on the development revision. See [device test results](docs/device-test.md).

## How it works

Android BitmapFactory, Canvas and Bitmap compose a bitmap (3490 × 2410 with default dimensions) containing portrait and landscape images. A Java helper running through ADB shell's app_process uses reflection to call Android's wallpaper service with orientation-specific crop hints. This is not a per-display-ID wallpaper API.

## Limitations

- Automatic detection has been tested only on the configuration above.

- Default geometry:  1080 × 2410 portrait and 1920 × 1080 landscape crop key; other configurations are untested.
- Uses non-SDK Android interfaces that may change or be restricted on other devices or OS updates.
- Targets the system wallpaper, not a separately configured lock-screen wallpaper.
- No root, persistent service, or bundled third-party binaries.
- Disable wireless debugging when no longer needed.

## Historical issue: ImageMagick (v0.1.0-alpha)

On build `CP4A.261105.040.D1`, Termux ImageMagick 7.1.2.25 with libjxl 0.11.2-1 fails to start: `libdng_sdk.so` cannot resolve `JxlResizableParallelRunner`. Android requires `LIBJXL_PLATFORM`, whereas Termux exports the function from `libjxl_threads.so` with version `JXL_0`. The dependency listing resolves `libjxl.so` to Termux. Preloading the threads library and clearing library-path environment variables did not resolve the failure. An OS update during reboot is the suspected trigger (previous build `CD1A.260905.001.B1`); the exact trigger is not independently verified. The current implementation removes ImageMagick entirely.

## License

Apache-2.0; see [LICENSE](LICENSE). Android, Termux, OpenJDK, D8 and ADB are external dependencies subject to their own licenses. Developed with AI assistance.
