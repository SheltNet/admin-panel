#!/usr/bin/env bash

set -euo pipefail

: "${APP_NAME:?APP_NAME is required}"
: "${APP_ID:?APP_ID is required}"
: "${APP_VERSION:?APP_VERSION is required}"
: "${APP_MODULE_DIR:?APP_MODULE_DIR is required}"
: "${APP_ICON:?APP_ICON is required}"

COMPOSE_DIR="$APP_MODULE_DIR/build/compose/binaries/main/app"
DIST_DIR="$COMPOSE_DIR/$APP_NAME"

BUILD_DIR="$APP_MODULE_DIR/build/appimage"
APPDIR="$BUILD_DIR/AppDir"

TOOLS_DIR="$BUILD_DIR/tools"
APPIMAGETOOL="$TOOLS_DIR/appimagetool-x86_64.AppImage"

OUTPUT_DIR="$APP_MODULE_DIR/build/compose/binaries/main/appimage"
OUTPUT="$OUTPUT_DIR/${APP_NAME}-${APP_VERSION}-x86_64.AppImage"

echo "Compose distribution:"
echo "  $DIST_DIR"

if [[ ! -d "$DIST_DIR" ]]; then
    echo "Compose distribution not found:"
    echo "  $DIST_DIR"
    exit 1
fi

if [[ ! -f "$APP_ICON" ]]; then
    echo "Icon not found:"
    echo "  $APP_ICON"
    exit 1
fi

rm -rf "$APPDIR"

mkdir -p \
    "$APPDIR/usr/lib/$APP_ID" \
    "$APPDIR/usr/share/applications" \
    "$APPDIR/usr/share/icons/hicolor/256x256/apps" \
    "$TOOLS_DIR" \
    "$OUTPUT_DIR"

#
# Copy the complete jpackage/Compose application image.
#
cp -a "$DIST_DIR/." "$APPDIR/usr/lib/$APP_ID/"

#
# AppRun
#
cat > "$APPDIR/AppRun" <<EOF
#!/bin/sh

APPDIR="\${APPDIR:-\$(dirname "\$(readlink -f "\$0")")}"

exec "\$APPDIR/usr/lib/$APP_ID/bin/$APP_NAME" "\$@"
EOF

chmod +x "$APPDIR/AppRun"

#
# Desktop entry
#
cat > "$APPDIR/$APP_ID.desktop" <<EOF
[Desktop Entry]
Type=Application
Name=$APP_NAME
Exec=$APP_ID
Icon=$APP_ID
Terminal=false
Categories=Utility;
EOF

cp "$APPDIR/$APP_ID.desktop" \
   "$APPDIR/usr/share/applications/$APP_ID.desktop"

#
# Icon
#
cp "$APP_ICON" "$APPDIR/$APP_ID.png"

cp "$APP_ICON" \
   "$APPDIR/usr/share/icons/hicolor/256x256/apps/$APP_ID.png"

ln -sf "$APP_ID.png" "$APPDIR/.DirIcon"

#
# Exec= entry from .desktop
#
ln -sf AppRun "$APPDIR/$APP_ID"

#
# appimagetool
#
if [[ ! -f "$APPIMAGETOOL" ]]; then
    echo "Downloading appimagetool..."

    curl -L \
        "https://github.com/AppImage/appimagetool/releases/download/continuous/appimagetool-x86_64.AppImage" \
        -o "$APPIMAGETOOL"

    chmod +x "$APPIMAGETOOL"
fi

rm -f "$OUTPUT"

echo
echo "Building AppImage..."

ARCH=x86_64 \
APPIMAGE_EXTRACT_AND_RUN=1 \
"$APPIMAGETOOL" "$APPDIR" "$OUTPUT"

chmod +x "$OUTPUT"

echo
echo "Done:"
echo "  $OUTPUT"
