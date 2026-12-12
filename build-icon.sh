#!/bin/bash
# Compiles Ghidra.icon into the app bundle's Assets.car. Requires Xcode 26+.

set -e

cd "$(dirname "$0")"

export DEVELOPER_DIR="${DEVELOPER_DIR:-/Applications/Xcode.app/Contents/Developer}"

OUT="$(mktemp -d)"

xcrun actool Ghidra.icon --compile "$OUT" --app-icon Ghidra --platform macosx \
  --minimum-deployment-target 11.0 --output-partial-info-plist "$OUT/partial.plist"

cp "$OUT/Assets.car" Ghidra.app/Contents/Resources/
