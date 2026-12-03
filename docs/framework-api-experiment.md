# Framework wallpaper API experiment

This branch preserves the legacy default. `--diagnose` lists crop-related runtime Framework and Binder signatures without setting wallpaper. It does not yet invoke getBitmapCrops. `--full-crop` submits the entire composed landscape rectangle instead of the legacy shorter hint. This is an experiment, not a verified fix.

## Device checks

1. Run `desktop-wallpaper PHONE DESKTOP --auto-phone-size --auto-desktop-size --diagnose` and capture output. Compare wallpaper ID before and after using `adb shell dumpsys wallpaper`.
2. Apply the same geometric calibration image with legacy and `--full-crop` modes. Capture screenshots and dumpsys for both. Measure circle aspect ratio, grid spacing, and clipping. Check phone wallpaper as well.
3. Use actual runtime signatures to implement crop prediction and evaluate Framework setters. Do not assume the AOSP HEAD signatures match Pixel firmware.
4. Verify reconnect, reboot and stock wallpaper picker behavior before merging.

The installer replaces the installed CLI and DEX; reinstall main to restore the stable version. No Shizuku integration in this branch yet.

## Pixel 11 Pro observation (2026-12-03)

Runtime Binder prediction succeeded: legacy landscape Rect(1081, 0 - 3490, 1355); full-crop Rect(468, 0 - 3490, 1700). Keep legacy hints: full-crop overlaps the portrait image. Do not apply full-crop for this layout. Diagnostics now query current crop bundle and platform scale resources; these additions await device verification. AOSP WallpaperController applies independent wallpaper scaling; actual external display scale still needs measurement.
