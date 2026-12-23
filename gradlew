#!/bin/sh
set -eu
APP_HOME="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
VERSION=8.11.1
GRADLE_HOME="${GRADLE_USER_HOME:-$HOME/.gradle}/wardrobe-gradle/gradle-$VERSION"
if [ ! -x "$GRADLE_HOME/bin/gradle" ]; then
 mkdir -p "$(dirname "$GRADLE_HOME")"
 ARCHIVE="$(dirname "$GRADLE_HOME")/gradle-$VERSION-bin.zip"
 if [ ! -f "$ARCHIVE" ]; then
  command -v curl >/dev/null 2>&1 || { echo "curl is required to download Gradle." >&2; exit 1; }
  echo "Downloading Gradle $VERSION..."
  curl -fL "https://services.gradle.org/distributions/gradle-$VERSION-bin.zip" -o "$ARCHIVE"
 fi
 command -v unzip >/dev/null 2>&1 || { echo "unzip is required." >&2; exit 1; }
 unzip -q -o "$ARCHIVE" -d "$(dirname "$GRADLE_HOME")"
fi
exec "$GRADLE_HOME/bin/gradle" -p "$APP_HOME" "$@"
