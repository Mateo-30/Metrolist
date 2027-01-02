#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
OUT_DIR="${1:-$REPO_ROOT/androidApp/build/blood_core}"

export PATH="$HOME/.blood/bin:$PATH"
if ! command -v blood >/dev/null 2>&1; then
  echo "error: blood compiler not found on PATH (install from https://blood-lang.org)" >&2
  exit 1
fi

if [ -z "${ANDROID_NDK_HOME:-}" ]; then
  SDK_ROOT="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/opt/android-sdk}}"
  if [ -d "$SDK_ROOT/ndk" ]; then
    ANDROID_NDK_HOME="$(find "$SDK_ROOT/ndk" -mindepth 1 -maxdepth 1 -type d | sort -V | tail -n 1)"
  fi
fi

if [ -n "${ANDROID_NDK_HOME:-}" ] && [ -d "$ANDROID_NDK_HOME/toolchains/llvm/prebuilt" ]; then
  CLANG_BIN="$(echo "$ANDROID_NDK_HOME"/toolchains/llvm/prebuilt/*/bin/clang)"
  if [ -x "$CLANG_BIN" ]; then
    export BLOOD_CC="${BLOOD_CC:-$CLANG_BIN}"
  fi
fi

mkdir -p "$OUT_DIR"

echo "==> Checking & testing blood_core with $(blood --version)"
(
  cd "$SCRIPT_DIR"
  blood build --release --emit staticlib --emit-header "$OUT_DIR/blood_core.h" \
    --target android-arm64 --rt-prefix bloodlist_rt -o "$OUT_DIR/libblood_core.a"
)

echo "==> Built:"
ls -lh "$OUT_DIR/libblood_core.a" "$OUT_DIR/blood_core.h"
