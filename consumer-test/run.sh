#!/usr/bin/env bash
# Installs each given APK on the running emulator and launches it once per module.
# Usage: consumer-test/run.sh <apk>...
set -u
package=com.appdimens.consumertest
modules="scaled auto density diagonal fill fit fluid interpolated logarithmic percent perimeter power resize units custom"
failed=0
for apk in "$@"; do
  echo "== $apk"
  adb uninstall "$package" > /dev/null 2>&1
  adb install -r "$apk" || exit 1
  for module in $modules; do
    adb shell am force-stop "$package"
    adb logcat -c
    adb shell am start -W -n "$package/.MainActivity" --es module "$module" > /dev/null
    result=""
    for _ in $(seq 1 30); do
      log="$(adb logcat -d -s CONSUMERTEST:I AndroidRuntime:E)"
      result="$(grep -oE "DONE $module (PASS|FAIL)|FATAL EXCEPTION" <<< "$log" | head -1)"
      [ -n "$result" ] && break
      sleep 1
    done
    if [ "$result" = "DONE $module PASS" ]; then
      echo "PASS $module ($(grep -c "ok   $module" <<< "$log") checks)"
    else
      echo "FAIL $module: ${result:-no result in 30 s}"
      grep -E "FAIL|Error|Exception|Caused by" <<< "$log" | head -8
      failed=1
    fi
  done
done
exit $failed
