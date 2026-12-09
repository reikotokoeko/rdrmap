#!/usr/bin/env bash
set +e
APK=$(ls app/build/outputs/apk/release/*.apk | head -1)
mkdir -p ci-out
adb install -r "$APK" > ci-out/install.txt 2>&1
adb logcat -c
shoot() { # name lat lon zoom
  adb shell am force-stop ru.rdrmap
  adb shell am start -n ru.rdrmap/.MainActivity --es lat $2 --es lon $3 --es zoom $4 >> ci-out/am.txt 2>&1
  sleep 28
  adb exec-out screencap -p > ci-out/$1.png
}
shoot z17 56.0117 92.8520 17.2
shoot z16 56.0117 92.8520 16.3
shoot z14 56.0102 92.8520 14.0
adb shell pm grant ru.rdrmap android.permission.ACCESS_FINE_LOCATION
adb emu geo fix 92.8520 56.0117
shoot me 56.0117 92.8520 17.5
adb logcat -d > ci-out/logcat.txt
adb shell pidof ru.rdrmap > ci-out/pid.txt
exit 0
