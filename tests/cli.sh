#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
T=$(mktemp -d)
trap 'rm -rf "$T"' EXIT
export HOME="$T/home" PATH="$T/bin:$PATH" MOCK_LOG="$T/log"
mkdir -p "$T/bin" "$HOME/.local/share/android-desktop-wallpaper"
touch "$HOME/.local/share/android-desktop-wallpaper/classes.dex" "$T/phone.jpg" "$T/desktop.jpg"
cat > "$T/bin/adb" <<'EOF'
#!/usr/bin/env bash
echo "$*" >> "$MOCK_LOG"
case "$*" in
  get-state) echo device ;;
  'shell dumpsys display') printf '%s\n' 'mBaseDisplayInfo=DisplayInfo{"Internal", displayId 0, real 1080 x 2410, type INTERNAL, app 1080 x 2410}' 'mBaseDisplayInfo=DisplayInfo{"R1", displayId 6, real 1920 x 1080, type EXTERNAL, app 1920 x 1080}' ;;
  'shell wm size') printf 'Physical size: 1440x3200\nOverride size: 1080x2400\n' ;;
  'shell mktemp -d /data/local/tmp/dual-wallpaper.XXXXXX') echo /data/local/tmp/dual-wallpaper.ABC123 ;;
esac
EOF
chmod +x "$T/bin/adb"
bash bin/desktop-wallpaper --help
if bash bin/desktop-wallpaper "$T/phone.jpg" "$T/desktop.jpg" --phone-size 'bad'; then exit 1; fi
bash bin/desktop-wallpaper "$T/phone.jpg" "$T/desktop.jpg"
grep -F "1080 2410 1920 1080" "$MOCK_LOG"
bash bin/desktop-wallpaper "$T/phone.jpg" "$T/desktop.jpg" --auto-phone-size --desktop-size 2560x1440
grep -F "1080 2400 2560 1440" "$MOCK_LOG"
bash bin/desktop-wallpaper "$T/phone.jpg" "$T/desktop.jpg" --auto-phone-size --auto-desktop-size
grep -F "1080 2400 1920 1080" "$MOCK_LOG"
grep -F "rmdir" "$MOCK_LOG"
echo "CLI mock tests passed"
