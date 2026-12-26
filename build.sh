#!/bin/sh

set -e
cd "$(dirname "$0")"
export ANDROID_HOME="$HOME/android-sdk"
T="$HOME/android-tools"; mkdir -p "$T" "$ANDROID_HOME/cmdline-tools"
SM="$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager"
if [ ! -x "$SM" ]; then
  wget -O "$T/cmd.zip" https://dl.google.com/android/repository/commandlinetools-linux-13114758_latest.zip
  unzip -q "$T/cmd.zip" -d "$T"
  mv "$T/cmdline-tools" "$ANDROID_HOME/cmdline-tools/latest"
fi
"$SM" --licenses
"$SM" "platforms;android-36" "build-tools;35.0.0"
if [ ! -d "$T/gradle-8.13" ]; then
  wget -O "$T/gradle.zip" https://services.gradle.org/distributions/gradle-8.13-bin.zip
  unzip -q "$T/gradle.zip" -d "$T"
fi
wget -O "$T/ublock.xpi" https://addons.mozilla.org/firefox/downloads/latest/ublock-origin/latest.xpi
rm -rf app/src/main/assets/ublock; mkdir -p app/src/main/assets/ublock
unzip -q "$T/ublock.xpi" -d app/src/main/assets/ublock
"$T/gradle-8.13/bin/gradle" assembleDebug
echo "APK: $PWD/app/build/outputs/apk/debug/app-debug.apk"
