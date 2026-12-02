# How to use android-desktop-wallpaper

English | [日本語](HOWTO.ja.md)

This guide assumes [installation](README.md#installation-termux) is complete. Examples use Termux on the phone itself.

## 1. Connect ADB

Enable Developer options and Wireless debugging in Android Settings. Connect the external display.

For first-time pairing, select Pair device with pairing code and run:

```sh
adb pair IP:PAIRING_PORT
```

Replace the placeholders with the values shown on your phone and enter the pairing code when prompted. Then use the address and connection port on the main Wireless debugging screen (not the pairing port):

```sh
adb connect IP:CONNECTION_PORT
adb devices
```

Exactly one authorized device with status `device` is required. After reboot or a network change, check the current connection port and reconnect. Do not publish addresses, pairing codes or ADB keys. Disable wireless debugging when finished.

## 2. Prepare images

```sh
mkdir -p ~/Wallpapers
termux-setup-storage
```

Grant storage access if prompted. Save your chosen photos or AI-generated images to Android shared storage. ChatGPT image saving was observed to use Pictures on the tested device; other apps or versions may use Download.

Find recently saved images:

```sh
find ~/storage/shared/Pictures ~/storage/shared/Download ~/storage/shared/DCIM -type f -mmin -60 2>/dev/null
```

Copy the exact file you selected (replace the example names):

```sh
cp ~/storage/shared/Pictures/phone.png ~/Wallpapers/phone.png
cp ~/storage/shared/Pictures/desktop.png ~/Wallpapers/desktop.png
```

JPEG and PNG have been tested. Keep the original images. The tool center-crops images to fit; matching the target aspect ratio avoids unwanted cropping.

## 3. Apply wallpapers

```sh
desktop-wallpaper ~/Wallpapers/phone.png ~/Wallpapers/desktop.png --auto-phone-size --auto-desktop-size
```

The first image is for the phone, the second for desktop mode. Look for `Wallpaper data submitted successfully.` and visually check both screens.

If automatic detection fails, specify dimensions manually (example for Pixel 11 Pro and XREAL R1):

```sh
desktop-wallpaper ~/Wallpapers/phone.png ~/Wallpapers/desktop.png --phone-size 1080x2410 --desktop-size 1920x1080
```

## 4. Example: an outdoor AR cockpit wallpaper

Generate or prepare a widescreen image with a mostly pure-black central area and dark side panels containing sparse sci-fi HUD graphics. Example image-generation prompt:

> 16:9 first-person sci-fi cockpit wallpaper, roughly 5:6:5 horizontal layout, mostly pure-black central viewing area with subtle circular HUD and crosshair, near-black side displays with sparse cyan and amber instruments, no scenery, no bright filled areas.

Save the image and copy it as `~/Wallpapers/cockpit.png`. Keep a normal desktop wallpaper as `~/Wallpapers/desktop.png`.

```sh
desktop-wallpaper ~/Wallpapers/phone.png ~/Wallpapers/cockpit.png --auto-phone-size --auto-desktop-size
```

To restore the normal desktop wallpaper, rerun the command in section 3. Both commands reuse the same phone image. On optical see-through displays, black minimizes emitted light; actual visibility depends on the hardware and surroundings. The HUD is decorative, not live telemetry. Do not rely on it for navigation or use it when it obstructs safe vision.

## 5. Troubleshooting

- **Connect exactly one authorized ADB device:** run `adb devices`, reconnect using the current address and port, and disconnect unwanted ADB connections.
- **Cannot read image:** check the exact filename and storage permissions. Use `ls -lt ~/storage/shared/Pictures/` or `ls -lt ~/storage/downloads/` (trailing slash lists the directory contents).
- **Invalid image:** open the source image to verify it is valid; try a known-good JPEG or PNG.
- **Cannot detect external display:** connect the display or specify its landscape dimensions manually.
- **classes.dex not found:** rerun `bash install.sh` from the repository directory.

Wallpapers persisted after reboot and reconnection in the tested configuration. ADB is only needed when changing them.

## 6. Update or uninstall

```sh
cd ~/android-desktop-wallpaper
git pull --ff-only
bash install.sh
```

```sh
cd ~/android-desktop-wallpaper
bash uninstall.sh
hash -r
```

Uninstall removes the CLI and DEX, not your source images or the configured wallpaper.

See [device tests](docs/device-test.md) and [limitations](README.md#limitations). Other device configurations are not yet validated.
