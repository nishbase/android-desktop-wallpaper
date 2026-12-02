# Device acceptance tests

Target: Pixel 11 Pro, Android 17, XREAL R1. Keep original wallpaper images.

1. Install the development branch and run `desktop-wallpaper --help`.
2. Apply the previously verified day/night JPEG pair with no options. Confirm both displays match v0.2.0-alpha.
3. Repeat with explicit `--phone-size 1080x2410 --desktop-size 1920x1080`.
4. Run `adb shell wm size`, then repeat with `--auto-phone-size`. Compare the printed size and both wallpapers.
5. Test JPEGs with EXIF orientation 1–8 and a PNG with transparency. Confirm upright images, correct mirroring and black background.
6. Test a large image and a corrupt image. The corrupt image must fail without changing the wallpaper.
7. Disconnect/reconnect the external display, then reboot. Confirm persistence.
8. Run `bash uninstall.sh`; confirm the wallpaper remains and the CLI is removed. Reinstall if desired.

For future external display detection, collect only display-related fields from `adb shell dumpsys display` while connected and disconnected. Redact identifiers and network information before sharing. Do not assume that physical panel dimensions equal wallpaper crop keys.

Record Android build, display configuration, commands and observed results. Do not mark untested cases as passed.

## Observed results (2026-12-02)

Commit `f817ae9`: installation and combined automatic detection succeeded (1080x2410 phone, 1920x1080 external). Swapped Shibuya JPEGs applied successfully; both screens visually confirmed. EXIF filename constructor failed due to missing Context; InputStream constructor resolved the observed failure. All eight EXIF orientations, large/corrupt inputs, uninstall and persistence on this revision remain untested.

## Synthetic fixtures

Generate with Python and Pillow 10.1 or newer: `python tests/generate-fixtures.py ~/wallpaper-fixtures`. All eight EXIF JPEGs should appear identical and upright after correction. The large JPEG is 9000x6000; the corrupt JPEG must fail. Fixtures contain no third-party photographs.

## EXIF acceptance (2026-12-03)

All eight EXIF fixture invocations completed successfully on Pixel 11 Pro with XREAL R1. Submitted screenshots consistently show red/green/blue/orange quadrants in the expected positions and an upward arrow. Screenshots are not individually labeled by orientation; the sequential execution log confirms all eight invocations. No screenshots or device identifiers are published.

## Large image, transparency and invalid input acceptance (2026-12-03)

On Pixel 11 Pro with XREAL R1, large.jpg and transparent.png were applied successfully with automatic dimensions. Screenshots show the expected purple phone and dark red desktop. corrupt.jpg was rejected during composition with IOException and exit status 1, before the wallpaper API was invoked. Post-error wallpaper retention was not independently visually confirmed. No screenshots or device identifiers are published.

## Persistence and reinstall (2026-12-03)

User reported successful external display reconnection and phone reboot with wallpaper persistence. Reinstallation, help output and subsequent wallpaper application succeeded. Uninstall printed success, but command -v still returned the previous path; shell command caching is suspected. Direct file absence remains to be verified.

## Uninstall acceptance (2026-12-03)

After reboot, uninstall succeeded and direct file absence checks printed CLI Removal OK and DEX Removal OK. Reinstallation succeeded. The earlier command lookup discrepancy is consistent with shell caching.

## Pending: Android stock wallpaper picker interoperability

Starting with separate phone and desktop wallpapers configured, disconnect the external display. Change only the home-screen wallpaper using Android's stock Wallpaper & style UI, without running the CLI or using ADB. Verify the phone wallpaper, reconnect the external display, and inspect whether the previous desktop wallpaper persists, is replaced by the new phone image, or otherwise changes. Record the observed result before restoring the original pair. This test is pending; reboot persistence does not establish interoperability with the stock wallpaper picker.
