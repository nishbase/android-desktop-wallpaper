#!/data/data/com.termux/files/usr/bin/bash
# SPDX-License-Identifier: Apache-2.0
set -euo pipefail
: "${PREFIX:?Run in Termux}"
rm -f -- "$PREFIX/bin/desktop-wallpaper" "$HOME/.local/share/android-desktop-wallpaper/classes.dex"
rmdir "$HOME/.local/share/android-desktop-wallpaper" 2>/dev/null || true
echo "Uninstalled desktop-wallpaper. Current wallpaper and source images are unchanged."
