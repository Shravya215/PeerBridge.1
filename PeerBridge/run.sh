#!/bin/sh
# Builds PeerBridge and installs it on the connected phone / running emulator (macOS & Linux).
set -e
cd "$(dirname "$0")"

SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
[ -z "$SDK" ] && [ -d "$HOME/Library/Android/sdk" ] && SDK="$HOME/Library/Android/sdk"
[ -z "$SDK" ] && [ -d "$HOME/Android/Sdk" ] && SDK="$HOME/Android/Sdk"
if [ -z "$SDK" ]; then
  echo "Android SDK not found. Open the project once in Android Studio, or set ANDROID_HOME." >&2
  exit 1
fi
echo "sdk.dir=$SDK" > local.properties

if [ -z "$JAVA_HOME" ]; then
  for j in "/Applications/Android Studio.app/Contents/jbr/Contents/Home" \
           "$HOME/android-studio/jbr" "/opt/android-studio/jbr" "/snap/android-studio/current/jbr"; do
    if [ -d "$j" ]; then export JAVA_HOME="$j"; break; fi
  done
fi

chmod +x gradlew
./gradlew installDebug
"$SDK/platform-tools/adb" shell am start -n com.peerbridge.app/.ui.WelcomeActivity
