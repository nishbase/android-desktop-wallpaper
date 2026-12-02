#!/data/data/com.termux/files/usr/bin/bash
# SPDX-License-Identifier: Apache-2.0
set -euo pipefail
cd -- "$(dirname -- "$0")"
export JAVA_HOME="$PREFIX/lib/jvm/java-25-openjdk"
export PATH="$JAVA_HOME/bin:$PATH"
for cmd in javac d8 adb magick; do
    command -v "$cmd" >/dev/null || { echo "Missing dependency: $cmd" >&2; exit 1; }
done
WORK=$(mktemp -d)
trap 'rm -rf -- "$WORK"' EXIT
javac --release 8 -d "$WORK" src/WallpaperSet.java
d8 --output "$WORK" "$WORK/WallpaperSet.class"
install -Dm644 "$WORK/classes.dex" "$HOME/.local/share/android-desktop-wallpaper/classes.dex"
install -Dm755 bin/desktop-wallpaper "$PREFIX/bin/desktop-wallpaper"
echo "Installed desktop-wallpaper"
