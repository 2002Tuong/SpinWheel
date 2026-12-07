#!/usr/bin/env bash
# Drives the app on a running emulator with adb and saves screenshots to $OUT.
# Elements are found by their visible text through `uiautomator dump`, so no coordinates are hard-coded.
set -u
OUT=${OUT:-screenshots}
PKG=com.example.spinwheel
mkdir -p "$OUT"

log() { echo "[shots] $*"; }

shot() {
  sleep "${2:-1.5}"
  adb exec-out screencap -p > "$OUT/$1.png"
  log "saved $1"
}

dump_ui() {
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
  adb pull /sdcard/ui.xml /tmp/ui.xml >/dev/null 2>&1
}

# Prints "x y" of the center of the Nth (default 1st) node whose text or content-desc equals $1.
find_text() {
  python3 - "$1" "${2:-1}" <<'PY'
import re, sys, xml.etree.ElementTree as ET
target, nth = sys.argv[1], int(sys.argv[2])
try:
    root = ET.parse('/tmp/ui.xml').getroot()
except Exception:
    sys.exit(1)
hits = []
for n in root.iter('node'):
    if n.get('text') == target or n.get('content-desc') == target:
        x1, y1, x2, y2 = map(int, re.findall(r'\d+', n.get('bounds')))
        hits.append(((x1 + x2) // 2, (y1 + y2) // 2))
if len(hits) < nth:
    sys.exit(1)
print(*hits[nth - 1])
PY
}

# Taps an element by text, scrolling down a few times if it is not visible yet.
tap_text() {
  local text=$1 nth=${2:-1}
  for attempt in 1 2 3 4 5; do
    dump_ui
    if pos=$(find_text "$text" "$nth"); then
      adb shell input tap $pos
      log "tapped '$text' at $pos"
      return 0
    fi
    local size; size=$(adb shell wm size | grep -oE '[0-9]+x[0-9]+' | tail -1)
    local w=${size%x*} h=${size#*x}
    adb shell input swipe $((w / 2)) $((h * 3 / 4)) $((w / 2)) $((h / 3)) 300
    sleep 1
  done
  echo "::warning::[$DEVICE] could not find '$text'"
  cp /tmp/ui.xml "$OUT/missing_$(echo "$text" | tr -c 'A-Za-z0-9' '_').xml" 2>/dev/null
  return 1
}

back() { adb shell input keyevent 4; sleep 1.2; }

restart_app() {
  adb shell am force-stop $PKG
  adb shell am start -n $PKG/.MainActivity >/dev/null
  sleep 6
}

portrait() {
  adb shell settings put system accelerometer_rotation 0
  adb shell settings put system user_rotation 0
  sleep 2
}

landscape() {
  adb shell settings put system accelerometer_rotation 0
  adb shell settings put system user_rotation 1
  sleep 3
}

report_crash() {
  adb logcat -d -b crash > "$OUT/crash_log.txt" 2>/dev/null
  adb logcat -d -v brief '*:E' | tail -300 > "$OUT/errors_log.txt" 2>/dev/null
  if [ -s "$OUT/crash_log.txt" ]; then
    grep -E "FATAL|Exception|Error|Caused by|at com\.example" "$OUT/crash_log.txt" | head -25 | while IFS= read -r l; do
      echo "::error::[$DEVICE] $l"
    done
  fi
}
trap report_crash EXIT

# Skip the one-time "Viewing full screen" hint shown for immersive apps.
adb shell settings put secure immersive_mode_confirmations confirmed
adb logcat -c

# ---------------------------------------------------------------- portrait run
portrait
adb shell am start -n $PKG/.MainActivity >/dev/null
sleep 12   # splash + first-launch seed data
shot 01_home 0.5
dump_ui
if ! grep -q "$PKG" /tmp/ui.xml; then
  echo "::error::[$DEVICE] app is not in the foreground after launch"
fi

# Roulette list -> spin
tap_text "Roulette" && shot 02_roulette_list
tap_text "What are you eating" && shot 03_spin_screen
tap_text "SPIN!" && shot 04_spin_result 8

# Edit screen
restart_app
tap_text "Roulette"
tap_text "Edit" && shot 05_edit_roulette 2

# Truth or Dare
restart_app
tap_text "Truth or Dare" && shot 06_truth_or_dare_empty
tap_text "Dare" && shot 07_truth_or_dare_card 1.5

# Team Split
restart_app
if tap_text "Team Split"; then
  for name in Anna Ben Chloe David Emma Felix; do
    tap_text "Player name" >/dev/null || true
    adb shell input text "$name"
    adb shell input keyevent 66   # Enter = IME Done, adds the player
    sleep 0.6
  done
  adb shell input keyevent 111  # hide keyboard
  shot 08_team_split_setup
  tap_text "Split teams!" && shot 09_team_split_result
fi

# Dice & Coin
restart_app
if tap_text "Dice & Coin"; then
  tap_text "ROLL!" && shot 10_dice 2
  tap_text "Coin" && tap_text "FLIP!" && shot 11_coin 2.5
fi

# Touch game (instructions screen)
restart_app
tap_text "Ranking" && shot 12_ranking_touch

# ---------------------------------------------------------------- landscape run
restart_app
landscape
shot 20_home_landscape 3
tap_text "Roulette"
tap_text "What are you eating" && shot 21_spin_landscape 2
restart_app
landscape
tap_text "Dice & Coin" && tap_text "ROLL!" && shot 22_dice_landscape 2
restart_app
landscape
tap_text "Truth or Dare" && tap_text "Truth" && shot 23_truth_or_dare_landscape 1.5

portrait
log "done"
ls -la "$OUT"
