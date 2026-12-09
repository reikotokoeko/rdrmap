#!/usr/bin/env bash
set +e
APK=$(ls app/build/outputs/apk/release/*.apk | head -1)
mkdir -p ci-out
adb install -r "$APK" > ci-out/install.txt 2>&1
adb shell pm grant ru.rdrmap android.permission.ACCESS_FINE_LOCATION
adb logcat -c
shoot() { # name lat lon zoom
  adb shell am force-stop ru.rdrmap
  adb shell am start -n ru.rdrmap/.MainActivity --es lat $2 --es lon $3 --es zoom $4 >> ci-out/am.txt 2>&1
  sleep 28
  adb exec-out screencap -p > ci-out/$1.png
}
shoot z17 56.0153 92.8932 17.0
shoot z15 56.0153 92.8932 15.0
shoot z12 56.0153 92.8932 12.0
adb logcat -d > ci-out/logcat.txt
adb shell pidof ru.rdrmap > ci-out/pid.txt
exit 0
