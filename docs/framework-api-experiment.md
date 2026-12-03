# Framework wallpaper API experiment

This branch preserves the legacy default. `--diagnose` lists crop-related runtime Framework and Binder signatures without setting wallpaper. It does not yet invoke getBitmapCrops. `--full-crop` submits the entire composed landscape rectangle instead of the legacy shorter hint. This is an experiment, not a verified fix.

## Device checks

1. Run `desktop-wallpaper PHONE DESKTOP --auto-phone-size --auto-desktop-size --diagnose` and capture output. Compare wallpaper ID before and after using `adb shell dumpsys wallpaper`.
2. Apply the same geometric calibration image with legacy and `--full-crop` modes. Capture screenshots and dumpsys for both. Measure circle aspect ratio, grid spacing, and clipping. Check phone wallpaper as well.
3. Use actual runtime signatures to implement crop prediction and evaluate Framework setters. Do not assume the AOSP HEAD signatures match Pixel firmware.
4. Verify reconnect, reboot and stock wallpaper picker behavior before merging.

The installer replaces the installed CLI and DEX; reinstall main to restore the stable version. No Shizuku integration in this branch yet.
