#!/usr/bin/env bash
# Smoke-test Mise on a running PICO Emulator.
# It installs the APK, launches the app, drives the real controls through
# PICO CLI's semantic interaction API, and saves a screenshot.
#
# Required in the calling environment (or PATH):
#   adb, pico-cli, python3, a booted PICO Emulator
#   JAVA_HOME / ANDROID_HOME / PICO_HOME as documented in README.md
#
# Usage: scripts/emulator_smoke.sh [apk] [output-dir]

set -euo pipefail

PACKAGE="com.dawnclerk.mise"
ACTIVITY="$PACKAGE/.platform.LaunchActivity"
PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
APK="${1:-$PROJECT_ROOT/app/build/outputs/apk/debug/app-debug.apk}"
OUT_DIR="${2:-$PROJECT_ROOT/docs/verification}"
PICO_CLI_BIN="${PICO_CLI:-pico-cli}"
ADB_BIN="${ADB:-adb}"
CONTROLS="$OUT_DIR/emulator_controls_current.json"

mkdir -p "$OUT_DIR"

if [[ ! -f "$APK" ]]; then
  echo "APK not found: $APK" >&2
  exit 1
fi

step() { printf '\n== %s\n' "$*"; }

query_controls() {
  "$PICO_CLI_BIN" interact query --package "$PACKAGE" --format json > "$CONTROLS"
}

expect_control() {
  query_controls
  python3 - "$CONTROLS" "$1" <<'PY'
import json, sys
name = sys.argv[2]
data = json.load(open(sys.argv[1]))
if data.get("tool_status") != "SUCCESS":
    raise SystemExit("interact query failed: " + str(data.get("errors")))
names = {c.get("name") for c in data["data"]["controls"]}
if name not in names:
    raise SystemExit("Missing control after step: " + name)
print("found:", name)
PY
}

node_in_window_containing() {
  # args: target-control-name anchor-control-name
  query_controls
  python3 - "$CONTROLS" "$1" "$2" <<'PY'
import json, sys
target, anchor = sys.argv[2], sys.argv[3]
data = json.load(open(sys.argv[1]))["data"]["controls"]
window = next((c.get("window") for c in data if c.get("name") == anchor), None)
if window is None:
    raise SystemExit("Anchor control not found: " + anchor)
match = next((c for c in data if c.get("name") == target and c.get("window") == window), None)
if match is None:
    raise SystemExit(f"Control {target!r} not found in window {window}")
print(match["node"])
PY
}

click_node() {
  local node="$1"
  "$PICO_CLI_BIN" interact perform --package "$PACKAGE" --node "$node" --action-id 16 --format json > "$OUT_DIR/emulator_last_action.json"
  python3 - "$OUT_DIR/emulator_last_action.json" <<'PY'
import json, sys
data = json.load(open(sys.argv[1]))
if data.get("tool_status") != "SUCCESS" or not data.get("data", {}).get("performed"):
    raise SystemExit("Action failed: " + str(data))
PY
}

step "Waiting for emulator and installing $APK"
"$ADB_BIN" wait-for-device
"$ADB_BIN" install -r "$APK" > "$OUT_DIR/emulator_install.txt"
cat "$OUT_DIR/emulator_install.txt"

step "Cold-launching $PACKAGE"
"$ADB_BIN" shell am force-stop "$PACKAGE"
"$ADB_BIN" shell am start -n "$ACTIVITY" > /dev/null
sleep 15

step "Checking the Library window"
expect_control "Cook mode"
expect_control "Start cooking"
expect_control "Timer totem"

step "Opening Cook mode from the Library"
COOK_MODE_NODE=$(node_in_window_containing "Cook mode" "Cook mode")
click_node "$COOK_MODE_NODE"
sleep 5
expect_control "Start 0:30 timer"
expect_control "Next step"

step "Opening the volumetric Timer totem from Cook mode"
TIMER_OPEN_NODE=$(node_in_window_containing "Timer totem" "Start 0:30 timer")
click_node "$TIMER_OPEN_NODE"
sleep 5
expect_control "5 min"
expect_control "10 min"

step "Starting a five-minute quick timer inside the Timer totem"
MIN5_NODE=$(node_in_window_containing "5 min" "5 min")
click_node "$MIN5_NODE"
sleep 2
expect_control "Pause"
expect_control "Restart"
expect_control "Clear"

step "Closing the Timer totem from its own panel"
TIMER_CLOSE_NODE=$(node_in_window_containing "Close" "5 min")
click_node "$TIMER_CLOSE_NODE"
sleep 3
query_controls
python3 - "$CONTROLS" <<'PY'
import json, sys
names = {c.get("name") for c in json.load(open(sys.argv[1]))["data"]["controls"]}
if "5 min" in names:
    raise SystemExit("Timer totem did not close")
print("Timer totem closed")
PY

step "Starting the real 30-second step timer in Cook mode"
STEP_TIMER_NODE=$(node_in_window_containing "Start 0:30 timer" "Start 0:30 timer")
click_node "$STEP_TIMER_NODE"
sleep 2
expect_control "Restart timer"
expect_control "Pause"

step "Capturing a real emulator screenshot"
"$ADB_BIN" exec-out screencap -p > "$OUT_DIR/emulator_smoke.png"

step "Closing Cook mode"
COOK_CLOSE_NODE=$(node_in_window_containing "Close" "Next step")
click_node "$COOK_CLOSE_NODE"
sleep 2
expect_control "Start cooking"

printf '\nSMOKE TEST PASSED: library, cook mode, volumetric timer totem, quick timer, step timer and close paths verified.\n'
