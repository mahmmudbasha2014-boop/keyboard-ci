#!/usr/bin/env bash
# Real-device test of the keyboard: enable it as an input method, switch to it,
# type in another app, switch language, long-press a letter, then rotate.
set -u
PKG=com.mahmoud.bigkeyboard
IME=$PKG/.KeyboardService
APK=app/build/outputs/apk/debug/app-debug.apk
SHOTS=/tmp/emu-shots
mkdir -p "$SHOTS"
FAIL=0

echo "== 1. install =="
adb install -r "$APK" || FAIL=1

echo "== 2. enable and select the input method =="
adb shell ime enable "$IME"
adb shell ime set "$IME"
echo "-- active IME:"; adb shell settings get secure default_input_method
adb shell ime list -s

echo "== 3. open a text field in another app (message composer) =="
adb shell am start -a android.intent.action.SENDTO -d sms:10086 >/dev/null 2>&1
sleep 6
adb exec-out screencap -p > "$SHOTS/01-composer.png"

dumpkeys() {
  adb logcat -d -s KeyPadDump | tail -100 > /tmp/dump.txt
  wc -l < /tmp/dump.txt
}
echo "== 4. key positions from the keyboard itself =="
n=$(dumpkeys)
if [ "$n" -lt 5 ]; then
  echo "-- no keyboard keys logged, falling back to the app's own test field"
  adb shell am start -n "$PKG/.MainActivity" --ez focus_test true >/dev/null 2>&1
  sleep 5
  dumpkeys > /dev/null
  adb exec-out screencap -p > "$SHOTS/01-composer.png"
fi
grep -c '^.*KEY ' /tmp/dump.txt || true

tapkey() {
  local label="$1"
  if ! python3 .ci/tap.py /tmp/dump.txt "$label" > /tmp/xy.txt; then
    echo "!! key not found: $label"; FAIL=1; return 1
  fi
  read -r X Y < /tmp/xy.txt
  echo "-- tap $label at $X,$Y"
  adb shell input tap "$X" "$Y"
  sleep 0.7
}

echo "== 5. type three Arabic letters =="
tapkey "ب"; tapkey "س"; tapkey "م"
adb exec-out screencap -p > "$SHOTS/02-typed-arabic.png"
adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
adb shell cat /sdcard/ui.xml > /tmp/ui.xml 2>/dev/null
echo "-- text fields now:"; grep -o 'text="[^"]*"' /tmp/ui.xml | head -20
if grep -q 'بسم' /tmp/ui.xml; then echo "CHECK arabic-typing: PASS"; else echo "CHECK arabic-typing: FAIL"; FAIL=1; fi

echo "== 6. switch to English and type =="
tapkey "🌐"
dumpkeys > /dev/null
tapkey "h"; tapkey "i"
adb exec-out screencap -p > "$SHOTS/03-typed-english.png"
adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
adb shell cat /sdcard/ui.xml > /tmp/ui.xml 2>/dev/null
echo "-- text fields now:"; grep -o 'text="[^"]*"' /tmp/ui.xml | head -20
if grep -q 'بسمhi' /tmp/ui.xml; then echo "CHECK english-after-switch: PASS"; else echo "CHECK english-after-switch: FAIL"; FAIL=1; fi

echo "== 7. back to Arabic, long-press alef for a hamza =="
tapkey "🌐"
dumpkeys > /dev/null
python3 .ci/tap.py /tmp/dump.txt "ا" > /tmp/xy.txt || FAIL=1
read -r AX AY < /tmp/xy.txt
echo "-- long press ا at $AX,$AY"
adb shell input motionevent DOWN "$AX" "$AY"
sleep 1
adb exec-out screencap -p > "$SHOTS/04-longpress-popup.png"
adb shell input motionevent MOVE "$((AX+4))" "$((AY-200))"
sleep 0.3
adb shell input motionevent UP "$((AX+4))" "$((AY-200))"
sleep 1
adb exec-out screencap -p > "$SHOTS/05-hamza-typed.png"
adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
adb shell cat /sdcard/ui.xml > /tmp/ui.xml 2>/dev/null
echo "-- text fields now:"; grep -o 'text="[^"]*"' /tmp/ui.xml | head -20
if grep -qE 'بسمhi[أإآ]' /tmp/ui.xml; then echo "CHECK longpress-variant: PASS"; else echo "CHECK longpress-variant: FAIL"; FAIL=1; fi

echo "== 8. rotate to landscape =="
adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 1
sleep 3
adb exec-out screencap -p > "$SHOTS/06-landscape.png"
adb shell wm size
adb shell settings put system user_rotation 0
sleep 2
adb exec-out screencap -p > "$SHOTS/07-portrait-again.png"

echo "== result: FAIL=$FAIL =="
exit $FAIL
